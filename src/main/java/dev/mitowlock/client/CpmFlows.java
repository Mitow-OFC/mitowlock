package dev.mitowlock.client;

import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.mitowlock.item.FlowAppearance;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Optional hooks for native CPM models and the CPM form in BBS FS. */
final class CpmFlows {
    private static Redirect redirect;
    private static boolean redirectUnsupported;
    private static Addon addon;
    private static boolean unsupported;

    private CpmFlows() {}

    static boolean redirected(HumanoidModel<?> model) {
        return model.head.getClass().getName().startsWith("com.tom.cpm.");
    }

    // Oculus can defer the player draw until after Post. Collect the mask with
    // the posed model instead of forcing global game buffers to flush.
    static boolean mask(HumanoidModel<?> model, PoseStack pose, BufferBuilder mesh, int light) {
        if (redirectUnsupported) return false;
        try {
            if (redirect == null) redirect = new Redirect(model.head.getClass());
            redirect.draw(model, pose, mesh, light);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            redirectUnsupported = true;
            LogUtils.getLogger().warn("[Mitow Lock] CPM outline unavailable", error);
            return false;
        }
    }

    private static final class Redirect {
        private final Method holder, flush;
        private final Field source;

        Redirect(Class<?> part) throws ReflectiveOperationException {
            holder = part.getMethod("getHolder");
            source = holder.getReturnType().getField("addDt");
            flush = holder.getReturnType().getMethod("flushBatch");
        }

        void draw(HumanoidModel<?> model, PoseStack pose, BufferBuilder mesh, int light)
                throws ReflectiveOperationException {
            Object h = holder.invoke(model.head);
            Object original = source.get(h);
            // Finish queued player vertices before redirecting the custom layers.
            flush.invoke(h);
            try {
                source.set(h, (MultiBufferSource) type -> mesh);
                model.renderToBuffer(pose, mesh, light, 0, 1, 1, 1, 1);
                flush.invoke(h);
            } finally {
                source.set(h, original);
            }
        }
    }

    static boolean isForm(Object form) {
        return form.getClass().getName().equals("br.com.mitow.cpmbbs.CpmForm");
    }

    // The addon draws its own PlayerModel without dispatching a RenderPlayerEvent.
    static boolean capture(BbsFlows.Actor actor) {
        if (unsupported) return true;
        try {
            if (addon == null) addon = new Addon();
            return addon.capture(actor);
        } catch (Exception | LinkageError error) {
            unsupported = true;
            LogUtils.getLogger().warn("[Mitow Lock] CPM addon pose unavailable, using player pose", error);
            return true;
        }
    }

    private static final class Addon {
        private static Class<?> type(String path) throws ClassNotFoundException {
            return Class.forName(path, false, CpmFlows.class.getClassLoader());
        }

        private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }

        private final Class<?> renderer = type("br.com.mitow.cpmbbs.client.CpmFormRenderer");
        private final Class<?> cpmForm = type("br.com.mitow.cpmbbs.CpmForm");
        private final Class<?> part = type("com.tom.cpm.shared.model.PlayerModelParts");
        private final Class<?> root = type("com.tom.cpm.shared.model.RootModelElement");
        private final Class<?> vector = type("com.tom.cpl.math.Vec3f");
        private final Class<?> scope = type("br.com.mitow.cpmbbs.client.CpmPartPose");
        private final Field bound = field(renderer,"boundDefinition"), hierarchy = field(renderer,"partHierarchy"),
                model = field(renderer,"model"), slim = field(renderer,"slim"), pose = cpmForm.getField("pose"),
                x = vector.getField("x"), y = vector.getField("y"), z = vector.getField("z");
        private final Method getRenderer = type("mchorse.bbs_mod.forms.FormUtilsClient").getMethod("getRenderer",
                type("mchorse.bbs_mod.forms.forms.Form"));
        private final Method transform = renderer.getMethod("createEvaluatedTransform", float.class);
        private final Method matrix = transform.getReturnType().getMethod("createMatrix");
        private final Method getPose = pose.getType().getMethod("get");
        private final Method enter = scope.getMethod("enter",bound.getType(),hierarchy.getType(),
                type("mchorse.bbs_mod.utils.pose.Pose"));
        private final Method element = bound.getType().getMethod("getModelElementFor",
                type("com.tom.cpm.shared.model.render.VanillaModelPart"));
        private final Method main = element.getReturnType().getMethod("getMainRoot");
        private final Method position = root.getMethod("getPos"), rotation = root.getMethod("getRot");
        private final Method euler = rotation.getReturnType().getMethod("asVec3f",boolean.class);
        private final Method override = scope.getMethod("transform",type("com.tom.cpm.shared.model.RenderedCube"));
        private final Field scale = override.getReturnType().getField("scale");
        private final Object[] parts = {part.getField("HEAD").get(null),part.getField("BODY").get(null),
                part.getField("RIGHT_ARM").get(null),part.getField("LEFT_ARM").get(null),
                part.getField("RIGHT_LEG").get(null),part.getField("LEFT_LEG").get(null)};

        Addon() throws ReflectiveOperationException {}

        boolean capture(BbsFlows.Actor actor) throws Exception {
            Object r = getRenderer.invoke(null,actor.form);
            Object definition = bound.get(r);
            if (definition == null || !(model.get(r) instanceof HumanoidModel<?> humanoid)) return false;
            Matrix4f local = (Matrix4f) matrix.invoke(transform.invoke(r,actor.transition));
            BbsFlows.pose(actor,new Matrix4f(actor.root).mul(local),false);
            boolean narrow = slim.getBoolean(r);
            if (actor.flow != FlowAppearance.MONSTER && actor.flow != FlowAppearance.SINGULARITY
                    && actor.flow != FlowAppearance.DEMON_WINGS) return true;
            var bones = new BbsFlows.Bones();
            bones.limbs.capture(humanoid,narrow);
            bones.head.capture(humanoid.head);
            // Re-enter the same pose scope while sampling CPM roots. The renderer
            // already unbound the redirected parts by the time AFTER fires.
            try (AutoCloseable ignored = (AutoCloseable) enter.invoke(null,definition,hierarchy.get(r),
                    getPose.invoke(pose.get(actor.form)))) {
                for (int i=0; i<parts.length; i++) {
                    Object group = element.invoke(definition,parts[i]);
                    Object joint = group == null ? null : main.invoke(group);
                    if (joint == null) continue;
                    Object p = position.invoke(joint);
                    Object q = euler.invoke(rotation.invoke(joint),false);
                    Matrix4f dst = i==0 ? bones.head.local : bones.limbs.parts[i-1];
                    dst.translation(x.getFloat(p),y.getFloat(p),z.getFloat(p))
                            .rotateZYX(z.getFloat(q),y.getFloat(q),x.getFloat(q));
                    Object edit = override.invoke(null,joint);
                    if (edit != null) {
                        Object s = scale.get(edit);
                        dst.scale(x.getFloat(s),y.getFloat(s),z.getFloat(s));
                    }
                }
            }
            bones.monster.slim = narrow;
            bones.monster.head.set(bones.head.local);
            bones.monster.arm.set(bones.limbs.parts[1]);
            bones.monster.leg.set(bones.limbs.parts[3]);
            actor.bones = bones;
            return true;
        }
    }
}
