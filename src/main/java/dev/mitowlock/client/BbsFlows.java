package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowAppearance;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/** Optional client bridge. No BBS, Connector or Fabric types in the mod's linkage. */
@Mod.EventBusSubscriber(modid=MitowLock.MOD_ID, value=Dist.CLIENT, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BbsFlows {
    private static final Logger LOG=LogUtils.getLogger();
    private static final Map<Object,Actor> frame=new IdentityHashMap<>();
    private static Actor active;
    private static int nesting;
    private static boolean enabled;
    private static Object nextActor;

    private BbsFlows() {}

    static final class Actor {
        final Object key;
        final FlowAppearance flow;
        final Object form, entity;
        Object replay, model;
        int id;
        float time, transition, yaw, height, opacity, scale=1;
        boolean crouch;
        Vec3 pos,prev;
        Bones bones;
        Matrix4f root;
        Actor(Object key,FlowAppearance flow,Object form,Object entity) {
            this.key=key; this.flow=flow; this.form=form; this.entity=entity;
        }
    }

    static void pose(Actor a,Matrix4f m,boolean model) {
        a.pos=new Vec3(m.m30(),m.m31(),m.m32());
        a.yaw=(float)Math.atan2(m.m02(),m.m00())+(model?Mth.PI:0);
        float scale=m.getScale(new Vector3f()).y;
        a.scale=Mth.clamp(scale/(model?.9375f:1f),.05f,32f);
    }

    static Actor current() {return nesting==1 ? active : null;}
    static Collection<Actor> actors() {return frame.values();}
    static boolean replaces(Player player) {return frame.containsKey(player);}
    static void clearFrame() {
        frame.clear();
        nextActor=null;
        active=null;
        nesting=0;
        BbsMask.reset();
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                type("api.client.events.FormRenderEvents");
            } catch (ClassNotFoundException | LinkageError absent) {
                return;
            }
            try {
                Api api=new Api();
                listen("FormRenderEvents","BEFORE","Render",args -> api.before(args[0],args[1]));
                listen("FormRenderEvents","AFTER","Render",args -> api.after(args[0]));
                listen("FormPoseEvents","ACTOR_BEFORE","ActorPrepare",args -> nextActor=args[0]);
                listen("FormPoseEvents","MODEL_POSE","ModelPose",api::model);
                listen("FilmEvents","RENDER_AFTER","Render",args -> api.sync(args[0]));
                enabled=true;
                GoalActors.setup();
                LOG.info("[Mitow Lock] BBS FS flow integration ready");
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LOG.error("[Mitow Lock] Incompatible BBS API, keeping vanilla player flows",ex);
            }
        });
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName("mchorse.bbs_mod."+name,false,BbsFlows.class.getClassLoader());
    }

    @FunctionalInterface
    interface Handler { void run(Object[] args) throws ReflectiveOperationException; }

    static void listen(String group,String event,String iface,Handler callback)
            throws ReflectiveOperationException {
        String path="api.client.events."+group;
        Class<?> listener=type(path+"$"+iface);
        Object hook=type(path).getField(event).get(null);
        Object proxy=Proxy.newProxyInstance(listener.getClassLoader(),new Class<?>[]{listener},(obj,m,args)->{
            if(m.getDeclaringClass()==Object.class) {
                return switch(m.getName()){
                    case "equals" -> obj==args[0];
                    case "hashCode" -> System.identityHashCode(obj);
                    default -> "Mitow Lock "+event;
                };
            }
            if(enabled) {
                try { callback.run(args); }
                catch(ReflectiveOperationException | RuntimeException | LinkageError ex) {
                    enabled=false;
                    clearFrame();
                    LOG.error("[Mitow Lock] Failed BBS callback {}",event,ex);
                }
            }
            return null;
        });
        Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register",Object.class).invoke(hook,proxy);
    }

    /** Resolve the FS 2.7 API once, after Connector has mapped its Minecraft descriptors. */
    private static final class Api {
        final Class<?> context=type("forms.renderers.FormRenderingContext");
        final Class<?> entity=type("forms.entities.IEntity");
        final Class<?> mcEntity=type("forms.entities.MCEntity");
        final Class<?> filmContext=type("film.FilmControllerContext");
        final Class<?> controller=type("film.BaseFilmController");
        final Class<?> replay=type("film.replays.Replay");
        final Class<?> cacheType=type("forms.renderers.utils.MatrixCache");
        final Class<?> modelForm=type("forms.forms.ModelForm");
        final Class<?> skinned=type("cubic.model.bobj.BOBJModel");
        final Method getModel=type("cubic.ModelInstance").getMethod("getModel"),
                rigBone=skinned.getMethod("getBone",String.class);
        final Field inverseBind=type("bobj.BOBJBone").getField("invBoneMat"),
                modelName=modelForm.getField("model");
        final Method readName=modelName.getType().getMethod("get");
        final Field source=context.getField("entity"), kind=context.getField("type"),
                world=context.getField("world"), ui=context.getField("ui"), color=context.getField("color"),
                transition=context.getField("transition"), stack=context.getField("stack"),
                owner=filmContext.getField("entity"), take=filmContext.getField("replay");
        final Method picking=context.getMethod("isPicking"), shadow=type("client.BBSRendering").getMethod("isIrisShadowPass"),
                unwrap=mcEntity.getMethod("getMcEntity"), chest=entity.getMethod("getEquipmentStack",EquipmentSlot.class),
                getAge=entity.getMethod("getAge"),getId=entity.getMethod("getId"),crouch=entity.getMethod("isSneaking"),
                px=entity.getMethod("getPrevX"),py=entity.getMethod("getPrevY"),pz=entity.getMethod("getPrevZ"),
                entities=controller.getMethod("getEntities"),tick=controller.getMethod("getTick"),
                replayId=replay.getMethod("getId"),localTick=replay.getMethod("getTick",int.class),
                capture=type("cubic.ModelInstance").getMethod("captureMatrices",cacheType),
                bone=cacheType.getMethod("get",String.class),
                matrix=type("forms.renderers.utils.MatrixCacheEntry").getMethod("matrix");
        Api() throws ReflectiveOperationException {}

        void before(Object form,Object ctx) throws ReflectiveOperationException {
            if(nesting++!=0)return;
            active=null;
            Object pending=nextActor;
            nextActor=null;
            if(ui.getBoolean(ctx)||!"ENTITY".equals(((Enum<?>)kind.get(ctx)).name())||
                    (boolean)picking.invoke(ctx)||(boolean)shadow.invoke(null))return;
            Object e=source.get(ctx);
            if(e==null)return;
            ItemStack item=(ItemStack)chest.invoke(e,EquipmentSlot.CHEST);
            if(item==null||!(item.getItem() instanceof FlowChestplateItem equipped))return;
            Object real=mcEntity.isInstance(e)?unwrap.invoke(e):null;
            Object film=pending!=null && owner.get(pending)==e?take.get(pending):null;
            Minecraft mc=Minecraft.getInstance();
            if(mc.level==null||mc.player==null)return;
            if(real instanceof Player p) {
                if(p.isSpectator()||p.isInvisibleTo(mc.player))return;
                if(FlowAuraRenderer.isPortrait((PoseStack)stack.get(ctx)))return;
                if(p==mc.getCameraEntity()&&!mc.gameRenderer.getMainCamera().isDetached())return;
            } else if(film==null)return;
            Object key=real instanceof Player ? real : e;
            Actor a=new Actor(key,equipped.appearance(),form,e);
            a.replay=film;
            a.transition=transition.getFloat(ctx);
            a.opacity=(color.getInt(ctx)>>>24)/255f;
            a.id=film==null ? (int)getId.invoke(e) : replayId.invoke(film).hashCode();
            a.time=(int)getAge.invoke(e)+a.transition;
            a.crouch=(boolean)crouch.invoke(e);
            a.height=real instanceof Player p?p.getBbHeight():(a.crouch?1.5f:1.8f);
            a.prev=new Vec3((double)px.invoke(e),(double)py.invoke(e),(double)pz.invoke(e));
            pose(a,((PoseStack)world.get(ctx)).last().pose(),false);
            if(a.opacity<=0||FlowAuraRenderer.distanceFade(a.pos.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()))<=0)return;
            active=a;
            if(CpmFlows.isForm(form)) a.root=new Matrix4f(((PoseStack)world.get(ctx)).last().pose());
            if(modelForm.isInstance(form)||a.root!=null) BbsMask.begin(a,(PoseStack)stack.get(ctx));
        }

        void model(Object[] args) {
            Actor a=current();
            if(a==null||a.form!=args[0]||a.entity!=args[1]||args[4]==null||!"RENDER".equals(args[5].toString()))return;
            a.model=args[2];
            pose(a,(Matrix4f)args[4],true);
        }

        void after(Object form) throws ReflectiveOperationException {
            if(nesting==0||--nesting!=0)return;
            Actor a=active;
            active=null;
            if(a==null||form!=a.form)return;
            if(a.root!=null){
                if(!CpmFlows.capture(a))return;
                BbsMask.end(a);
            } else if(modelForm.isInstance(form)){
                if(a.model==null)return;
                BbsMask.end(a);
                if(a.flow==FlowAppearance.SINGULARITY||a.flow==FlowAppearance.MONSTER||a.flow==FlowAppearance.DEMON_WINGS){
                    a.bones=new Bones();
                    Object cache=cacheType.getConstructor().newInstance();
                    capture.invoke(a.model,cache);
                    String name=(String)readName.invoke(modelName.get(a.form));
                    a.bones.read(this,cache,getModel.invoke(a.model),name!=null && name.contains("alex"),a.crouch);
                }
            }
            frame.put(a.key,a);
        }

        void sync(Object film) throws ReflectiveOperationException {
            GoalActors.created(film);
            if(frame.isEmpty())return;
            Map<?,?> map=(Map<?,?>)entities.invoke(film);
            int playhead=(int)tick.invoke(film);
            for(Actor a:frame.values()){
                if(a.replay!=null && map.get(replayId.invoke(a.replay))==a.entity){
                    a.time=(int)localTick.invoke(a.replay,playhead)+a.transition;
                }
            }
        }
    }

    static final class Bones {
        final MonsterEffect.Pose monster=new MonsterEffect.Pose();
        final SingularityEffect.Head head=new SingularityEffect.Head();
        final DemonWingsBody.Limbs limbs=new DemonWingsBody.Limbs();

        private Object rig;
        private float origin;

        void read(Api api,Object cache,Object model,boolean slim,boolean crouch) throws ReflectiveOperationException {
            rig=api.skinned.isInstance(model)?model:null;
            origin=24-(crouch ? .125f*16/.9375f : 0);
            limbs.slim=monster.slim=slim;
            copy(api,cache,head.local,"head","Head","head_main");
            monster.head.set(head.local);
            copy(api,cache,limbs.parts[0],"body","torso","chest","Body");
            copy(api,cache,limbs.parts[1],"right_arm","rightArm","right_arm_upper","upper_right_arm","RightArm");
            copy(api,cache,limbs.parts[2],"left_arm","leftArm","left_arm_upper","upper_left_arm","LeftArm");
            copy(api,cache,limbs.parts[3],"right_leg","rightLeg","upper_right_leg","RightLeg");
            copy(api,cache,limbs.parts[4],"left_leg","leftLeg","upper_left_leg","LeftLeg");
            monster.arm.set(limbs.parts[1]);
            monster.leg.set(limbs.parts[3]);
            rig=null;
        }

        private void copy(Api api,Object cache,Matrix4f dst,String... aliases) throws ReflectiveOperationException {
            for(String name:aliases){
                Matrix4f m=(Matrix4f)api.matrix.invoke(api.bone.invoke(cache,name));
                if(m==null)continue;
                // BOBJ bones have independent bind axes and the torso pivots at the hips.
                // Convert the animated skin transform to the same local pivots as PlayerModel.
                float x=dst.m30(), y=dst.m31();
                dst.translation(0,origin,0).scale(16,-16,-16).rotateY(Mth.PI).mul(m);
                if(rig!=null){
                    Object joint=api.rigBone.invoke(rig,name);
                    if(joint!=null)dst.mul((Matrix4f)api.inverseBind.get(joint))
                            .translate(x/16,(24-y)/16,0);
                }
                dst.scale(1/16f,-1/16f,-1/16f);
                if(rig==null && (dst==limbs.parts[1] || dst==limbs.parts[2])){
                    // The built-in cubic players pivot at the middle of the arm.
                    float center=x+(limbs.slim?.5f:1)*Math.signum(x);
                    if(Math.abs(dst.m30()-center)<.25f)dst.translate(x-center,0,0);
                }
                return;
            }
        }
    }
}
