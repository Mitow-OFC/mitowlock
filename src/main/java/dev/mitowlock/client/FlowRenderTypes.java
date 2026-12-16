package dev.mitowlock.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.mitowlock.MitowLock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class FlowRenderTypes extends RenderType {
    private static final TextureStateShard ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/awakened_genius.png"), true, false);
    private static final TextureStateShard IMPULSES_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/destructive_impulses.png"), true, false);
    private static final TextureStateShard CROW_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/crow.png"), true, false);
    private static final TextureStateShard BEE_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/bee_freestyle.png"), true, false);
    private static final TextureStateShard LIGHTNING_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/lightning.png"), true, false);
    private static final TextureStateShard EMPEROR_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/emperor.png"), true, false);
    private static final TextureStateShard DEMON_KING_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/demon_king.png"), true, false);

    private static final TextureStateShard DRIBBLER_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/dribbler.png"), true, false);
    private static final TextureStateShard SNAKE_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/snake.png"), true, false);
    private static final TextureStateShard CONTRARIAN_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/contrarian.png"), true, false);
    private static final TextureStateShard WINGS_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/demon_wings.png"), true, false);
    private static final TextureStateShard WINGS_BODY_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/demon_wings_body.png"), true, false);
    private static final TextureStateShard WILD_CARD_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/wild_card.png"), true, false);
    private static final TextureStateShard ACE_EATER_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/ace_eater.png"), true, false);

    private static final TextureStateShard SINGULARITY_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/singularity.png"), true, false);

    private static final TextureStateShard BUTTERFLY_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/butterfly_dancer.png"), true, false);
    private static final TextureStateShard TRADES_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/master_of_all_trades.png"), true, false);
    private static final TextureStateShard SPEED_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/godspeed.png"), true, false);
    private static final TextureStateShard CROWN_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/crown_messenger.png"), true, false);
    private static final TextureStateShard KING_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/kings_authority.png"), true, false);
    private static final TextureStateShard TRAP_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/trap.png"), true, false);
    private static final TextureStateShard MAGICIAN_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/magician.png"), true, false);
    private static final TextureStateShard GENIUS_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/genius.png"), true, false);
    private static final TextureStateShard ICE_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/ice.png"), true, false);
    private static final TextureStateShard STEALTH_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/stealth.png"), true, false);
    private static final TextureStateShard MONSTER_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/monster.png"), true, false);
    private static final TextureStateShard PUZZLE_ATLAS = new TextureStateShard(
            ResourceLocation.tryBuild(MitowLock.MOD_ID, "textures/vfx/puzzle.png"), true, false);

    private static final ShaderStateShard BODY = new ShaderStateShard(FlowShaders::body);
    private static final ShaderStateShard SOFT_GLOW = new ShaderStateShard(FlowShaders::singularityGlow);
    private static final ShaderStateShard GLOW = new ShaderStateShard(FlowShaders::glow);

    // Add light only into the transparent aura layer. Track coverage independently
    // of RGB so even black smoke can occlude a bright sky in the final pass.
    private static TransparencyStateShard blend(boolean glow, boolean softGlow) {
        return new TransparencyStateShard(glow ? "mitowlock_light" : "mitowlock_color", () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                    glow ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    softGlow ? GlStateManager.SourceFactor.SRC_ALPHA : GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        });
    }

    static final RenderType MIST = effect("mitowlock_flow_mist", ATLAS, false);
    static final RenderType LIGHT = effect("mitowlock_flow_light", ATLAS, true);
    static final RenderType IMPULSES_SHADOW = effect("mitowlock_impulses_shadow", IMPULSES_ATLAS, false);
    static final RenderType IMPULSES_LIGHT = effect("mitowlock_impulses_light", IMPULSES_ATLAS, true);
    static final RenderType CROW_SHADOW = effect("mitowlock_crow_shadow", CROW_ATLAS, false);
    static final RenderType CROW_LIGHT = effect("mitowlock_crow_light", CROW_ATLAS, true);
    static final RenderType BEE_SOOT = effect("mitowlock_bee_soot", BEE_ATLAS, false);
    static final RenderType BEE_GOLD = effect("mitowlock_bee_gold", BEE_ATLAS, true);
    static final RenderType LIGHTNING_SHADOW = effect("mitowlock_lightning_shadow", LIGHTNING_ATLAS, false);
    static final RenderType LIGHTNING_EMISSION = effect("mitowlock_lightning_emission", LIGHTNING_ATLAS, true);
    static final RenderType EMPEROR_PETALS = effect("mitowlock_emperor_petals", EMPEROR_ATLAS, false);
    static final RenderType EMPEROR_LIGHT = effect("mitowlock_emperor_light", EMPEROR_ATLAS, true);
    static final RenderType DEMON_KING_SHADOW = effect("mitowlock_demon_king_shadow", DEMON_KING_ATLAS, false);
    static final RenderType DEMON_KING_LIGHT = effect("mitowlock_demon_king_light", DEMON_KING_ATLAS, true);
    static final RenderType DRIBBLER_COLOR = effect("mitowlock_dribbler_color", DRIBBLER_ATLAS, false);
    static final RenderType DRIBBLER_LIGHT = effect("mitowlock_dribbler_light", DRIBBLER_ATLAS, true);
    static final RenderType SNAKE_COLOR = effect("mitowlock_snake_color", SNAKE_ATLAS, false);
    static final RenderType SNAKE_LIGHT = effect("mitowlock_snake_light", SNAKE_ATLAS, true);
    static final RenderType CONTRARIAN_COLOR = effect("mitowlock_contrarian_color", CONTRARIAN_ATLAS, false);
    static final RenderType CONTRARIAN_LIGHT = effect("mitowlock_contrarian_light", CONTRARIAN_ATLAS, true);
    static final RenderType WINGS_COLOR = effect("mitowlock_wings_color", WINGS_ATLAS, false);
    static final RenderType WINGS_LIGHT = effect("mitowlock_wings_light", WINGS_ATLAS, true);
    static final RenderType WINGS_BODY = effect("mitowlock_wings_body", WINGS_BODY_ATLAS, false);
    static final RenderType WINGS_BODY_LIGHT = effect("mitowlock_wings_body_light", WINGS_BODY_ATLAS, true);
    static final RenderType WILD_CARD_COLOR = effect("mitowlock_wild_card_color", WILD_CARD_ATLAS, false);
    static final RenderType WILD_CARD_LIGHT = effect("mitowlock_wild_card_light", WILD_CARD_ATLAS, true);

    static final RenderType ACE_EATER_COLOR = effect("mitowlock_ace_eater_color", ACE_EATER_ATLAS, false);
    static final RenderType ACE_EATER_LIGHT = effect("mitowlock_ace_eater_light", ACE_EATER_ATLAS, true);

    static final RenderType SINGULARITY_COLOR = effect("mitowlock_singularity_color", SINGULARITY_ATLAS, false);
    static final RenderType SINGULARITY_LIGHT = effect("mitowlock_singularity_light", SINGULARITY_ATLAS, true);

    static final RenderType PUZZLE_COLOR = effect("mitowlock_puzzle_color", PUZZLE_ATLAS, false);
    static final RenderType PUZZLE_LIGHT = effect("mitowlock_puzzle_light", PUZZLE_ATLAS, true);

    static final RenderType MONSTER_COLOR = effect("mitowlock_monster_color", MONSTER_ATLAS, false);
    static final RenderType MONSTER_LIGHT = effect("mitowlock_monster_light", MONSTER_ATLAS, true);

    static final RenderType STEALTH_COLOR = effect("mitowlock_stealth_color", STEALTH_ATLAS, false);
    static final RenderType STEALTH_LIGHT = effect("mitowlock_stealth_light", STEALTH_ATLAS, true);

    static final RenderType BUTTERFLY_COLOR = effect("mitowlock_butterfly_color", BUTTERFLY_ATLAS, false);
    static final RenderType BUTTERFLY_LIGHT = effect("mitowlock_butterfly_light", BUTTERFLY_ATLAS, true);
    static final RenderType TRADES_COLOR = effect("mitowlock_trades_color", TRADES_ATLAS, false);
    static final RenderType SPEED_COLOR = effect("mitowlock_speed_color", SPEED_ATLAS, false);
    static final RenderType CROWN_COLOR = effect("mitowlock_crown_color", CROWN_ATLAS, false);
    static final RenderType TRADES_LIGHT = effect("mitowlock_trades_light", TRADES_ATLAS, true);
    static final RenderType SPEED_LIGHT = effect("mitowlock_speed_light", SPEED_ATLAS, true);
    static final RenderType CROWN_LIGHT = effect("mitowlock_crown_light", CROWN_ATLAS, true);
    static final RenderType KING_COLOR = effect("mitowlock_king_color", KING_ATLAS, false);
    static final RenderType KING_LIGHT = effect("mitowlock_king_light", KING_ATLAS, true);
    static final RenderType TRAP_COLOR = effect("mitowlock_trap_color", TRAP_ATLAS, false);
    static final RenderType TRAP_LIGHT = effect("mitowlock_trap_light", TRAP_ATLAS, true);
    static final RenderType MAGICIAN_COLOR = effect("mitowlock_magician_color", MAGICIAN_ATLAS, false);
    static final RenderType MAGICIAN_LIGHT = effect("mitowlock_magician_light", MAGICIAN_ATLAS, true);
    static final RenderType GENIUS_COLOR = effect("mitowlock_genius_color", GENIUS_ATLAS, false);
    static final RenderType GENIUS_LIGHT = effect("mitowlock_genius_light", GENIUS_ATLAS, true);
    static final RenderType ICE_COLOR = effect("mitowlock_ice_color", ICE_ATLAS, false);
    static final RenderType ICE_LIGHT = effect("mitowlock_ice_light", ICE_ATLAS, true);

    private FlowRenderTypes() {
        super("unused", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
    }

    private static RenderType effect(String name, TextureStateShard texture, boolean glow) {
        boolean softGlow = glow && (texture == SINGULARITY_ATLAS || texture == PUZZLE_ATLAS || texture == MONSTER_ATLAS
                || texture == STEALTH_ATLAS || texture == ICE_ATLAS || texture == GENIUS_ATLAS || texture == MAGICIAN_ATLAS
                || texture == TRAP_ATLAS || texture == KING_ATLAS || texture == BUTTERFLY_ATLAS || texture == TRADES_ATLAS || texture == SPEED_ATLAS
                || texture == CROWN_ATLAS);
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 4096, false, !glow,
                CompositeState.builder()
                        .setShaderState(softGlow ? SOFT_GLOW : glow ? GLOW : BODY)
                        .setTextureState(texture)
                        // Reduce coverage at soft light edges.
                        .setTransparencyState(blend(glow, softGlow))
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }
}
