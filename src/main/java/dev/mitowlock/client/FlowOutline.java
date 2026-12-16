package dev.mitowlock.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.WeakHashMap;

/** Capture the animated silhouette in the same transform as the vanilla model. */
@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FlowOutline<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private final LivingEntityRenderer<T, M> renderer;
    private static final WeakHashMap<Object, Skin> SKINS = new WeakHashMap<>();
    private static final ArrayList<Skin> VISIBLE = new ArrayList<>();

    private static final class Skin {
        final BufferBuilder mesh = new BufferBuilder(8192);
        ResourceLocation texture;
        boolean captured;
        boolean cpm;
        int color;
        float alpha;
        boolean inventory;
    }

    private FlowOutline(LivingEntityRenderer<T, M> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        for (String type : event.getSkins()) {
            if (event.getPlayerSkin(type) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new FlowOutline<>(renderer));
            }
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T wearer,
                       float swing, float amplitude, float partialTick, float age, float yaw, float pitch) {
        var actor = BbsFlows.current();
        FlowChestplateItem item = wearer.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof FlowChestplateItem equipped ? equipped : null;
        if (actor == null && item == null) return;
        Minecraft mc = Minecraft.getInstance();
        boolean inventory = FlowAuraRenderer.isPortrait(pose);
        if (wearer.isSpectator()) return;
        float fade = 1;
        if (!inventory && actor == null) {
            var camera = mc.gameRenderer.getMainCamera();
            if (camera.getEntity() == wearer && !camera.isDetached()) return;
            fade = FlowAuraRenderer.distanceFade(wearer.distanceToSqr(camera.getPosition()));
            if (fade <= 0) return;
        }
        if (wearer.isInvisibleTo(mc.player)) return;
        Object owner = actor == null ? wearer : actor.key;
        if (actor != null) {
            FlowAuraRenderer.capturePose(owner, actor.flow, getParentModel(), wearer instanceof net.minecraft.client.player.AbstractClientPlayer p && "slim".equals(p.getModelName()));
            fade = FlowAuraRenderer.distanceFade(actor.pos.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())) * actor.opacity;
        }
        boolean cpm = CpmFlows.redirected(getParentModel());
        if (cpm && actor == null) {
            FlowAuraRenderer.capturePose(owner, item.appearance(), getParentModel(),
                    wearer instanceof net.minecraft.client.player.AbstractClientPlayer p && "slim".equals(p.getModelName()));
        }
        Skin skin = SKINS.computeIfAbsent(owner, ignored -> new Skin());
        // A shader's shadow pass may already have visited this wearer.
        if (skin.mesh.building()) skin.mesh.end().release();
        skin.texture = renderer.getTextureLocation(wearer);
        skin.inventory = inventory;
        int color = (actor == null ? item.appearance() : actor.flow).outlineColor();
        skin.mesh.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        skin.cpm = cpm;
        skin.color = color;
        skin.alpha = fade;
        if (cpm) {
            skin.captured = CpmFlows.mask(getParentModel(), pose, skin.mesh, light);
            return;
        }
        getParentModel().renderToBuffer(pose, skin.mesh, light, 0,
                (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, fade);
        skin.captured = true;
    }

    static boolean capturedCpm(Object owner) {
        Skin skin = SKINS.get(owner);
        return skin != null && skin.cpm && skin.captured;
    }

    // Use the same visibility decision as the aura, including first person and GUI clipping.
    static void include(Object wearer, boolean inventory) {
        Skin skin = SKINS.get(wearer);
        if (skin != null && skin.captured && skin.inventory == inventory) {
            skin.captured = false;
            VISIBLE.add(skin);
        }
    }

    static void endFrame() {
        VISIBLE.clear();
        for (Skin skin : SKINS.values()) skin.captured = false;
    }

    static boolean pending() {
        return !VISIBLE.isEmpty() || BbsMask.pending();
    }

    static void mask() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(org.lwjgl.opengl.GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        try {
            BbsMask.draw();
            RenderSystem.setShader(FlowShaders::skinMask);
            for (Skin skin : VISIBLE) {
                var batch = skin.mesh.endOrDiscardIfEmpty();
                if (batch == null) continue;
                int rgb = skin.color;
                FlowShaders.skinMask().safeGetUniform("CpmTint").set((rgb >> 16 & 255)/255f,
                        (rgb >> 8 & 255)/255f, (rgb & 255)/255f, skin.cpm ? skin.alpha : 0f);
                RenderSystem.setShaderTexture(0, skin.texture);
                BufferUploader.drawWithShader(batch);
            }
        } finally {
            RenderSystem.enableCull();
            VISIBLE.clear();
        }
    }
}
