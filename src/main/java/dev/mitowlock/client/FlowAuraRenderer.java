package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowAppearance;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID, value = Dist.CLIENT)
public final class FlowAuraRenderer {
    private static final float MAX_DISTANCE_SQUARED = 36.0f * 36.0f;
    private static final FlowWorldPose WORLD_POSE = new FlowWorldPose();
    private static final FlowView VIEW = new FlowView();
    private static final FlowSpriteBatch GENIUS = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.MIST, FlowRenderTypes.LIGHT, AwakenedGeniusAura.LAST_COLOR_ROW);
    private static final FlowSpriteBatch IMPULSES = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.IMPULSES_SHADOW, FlowRenderTypes.IMPULSES_LIGHT, DestructiveImpulsesAura.LAST_COLOR_ROW);
    private static final CrowAura CROW = new CrowAura(VIEW);
    private static final FlowSpriteBatch BEE = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.BEE_SOOT, FlowRenderTypes.BEE_GOLD, BeeFreestyleEffect.SOOT);
    private static final FlowSpriteBatch LIGHTNING = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.LIGHTNING_SHADOW, FlowRenderTypes.LIGHTNING_EMISSION, LightningEffect.SHADOW);
    private static final FlowSpriteBatch EMPEROR = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.EMPEROR_PETALS, FlowRenderTypes.EMPEROR_LIGHT, EmperorEffect.ROSE);
    private static final FlowSpriteBatch DEMON_KING = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.DEMON_KING_SHADOW, FlowRenderTypes.DEMON_KING_LIGHT, DemonKingEffect.SHADOW);
    private static final FlowSpriteBatch DRIBBLER = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.DRIBBLER_COLOR, FlowRenderTypes.DRIBBLER_LIGHT, DribblerEffect.COLOR);
    private static final FlowSpriteBatch SNAKE = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.SNAKE_COLOR, FlowRenderTypes.SNAKE_LIGHT, SnakeEffect.LAST_COLOR_ROW);
    private static final SnakeWrap SNAKE_WRAP = new SnakeWrap(SNAKE);
    private static final FlowSpriteBatch CONTRARIAN = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.CONTRARIAN_COLOR, FlowRenderTypes.CONTRARIAN_LIGHT, ContrarianEffect.LAST_COLOR_ROW);
    private static final FlowSpriteBatch WINGS = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.WINGS_COLOR, FlowRenderTypes.WINGS_LIGHT, DemonWingsEffect.LAST_COLOR_ROW);
    private static final FlowSpriteBatch WINGS_FIRE = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.WINGS_BODY, FlowRenderTypes.WINGS_BODY_LIGHT, -1);
    private static final DemonWingsBody WINGS_BODY = new DemonWingsBody(WINGS_FIRE, WINGS);
    private static final FlowSpriteBatch WILD_CARD = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.WILD_CARD_COLOR, FlowRenderTypes.WILD_CARD_LIGHT, WildCardEffect.LAST_COLOR_ROW);
    private static final FlowSpriteBatch ACE_EATER = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.ACE_EATER_COLOR, FlowRenderTypes.ACE_EATER_LIGHT, 15, 16);
    private static final AceEaterEffect ACE_EFFECT = new AceEaterEffect(VIEW);
    private static final WeakHashMap<Object, DemonWingsBody.Limbs> BODY_POSES = new WeakHashMap<>();
    private static final FlowSpriteBatch SINGULARITY = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.SINGULARITY_COLOR, FlowRenderTypes.SINGULARITY_LIGHT, 6);
    private static final SingularityEffect SINGULARITY_EFFECT = new SingularityEffect(SINGULARITY, VIEW);
    private static final WeakHashMap<Object, SingularityEffect.Head> HEAD_POSES = new WeakHashMap<>();
    private static final FlowSpriteBatch PUZZLE = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.PUZZLE_COLOR, FlowRenderTypes.PUZZLE_LIGHT, PuzzleEffect.LAST_COLOR_ROW);
    private static final FlowSpriteBatch MONSTER = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.MONSTER_COLOR, FlowRenderTypes.MONSTER_LIGHT, MonsterEffect.LAST_COLOR_ROW);
    private static final MonsterEffect MONSTER_EFFECT = new MonsterEffect(MONSTER, VIEW);
    private static final WeakHashMap<Object, MonsterEffect.Pose> MONSTER_POSES = new WeakHashMap<>();
    private static final FlowSpriteBatch STEALTH = new FlowSpriteBatch(VIEW,
            FlowRenderTypes.STEALTH_COLOR, FlowRenderTypes.STEALTH_LIGHT,
            StealthEffect.LAST_COLOR_ROW, StealthEffect.COLUMNS);
    private static final FlowSpriteBatch ICE = new FlowSpriteBatch(VIEW, FlowRenderTypes.ICE_COLOR,
            FlowRenderTypes.ICE_LIGHT, IceEffect.LAST_COLOR_ROW, IceEffect.COLUMNS);
    private static final FlowSpriteBatch BASE_GENIUS = new FlowSpriteBatch(VIEW, FlowRenderTypes.GENIUS_COLOR,
            FlowRenderTypes.GENIUS_LIGHT, GeniusEffect.LAST_COLOR_ROW, GeniusEffect.COLUMNS);
    private static final FlowSpriteBatch MAGICIAN = new FlowSpriteBatch(VIEW, FlowRenderTypes.MAGICIAN_COLOR,
            FlowRenderTypes.MAGICIAN_LIGHT, MagicianEffect.LAST_COLOR_ROW, MagicianEffect.COLUMNS);
    private static final FlowSpriteBatch TRAP = new FlowSpriteBatch(VIEW, FlowRenderTypes.TRAP_COLOR,
            FlowRenderTypes.TRAP_LIGHT, TrapEffect.LAST_COLOR_ROW, TrapEffect.COLUMNS);
    private static final FlowSpriteBatch KING = new FlowSpriteBatch(VIEW, FlowRenderTypes.KING_COLOR,
            FlowRenderTypes.KING_LIGHT, KingsAuthorityEffect.LAST_COLOR_ROW, KingsAuthorityEffect.COLUMNS);
    private static final FlowSpriteBatch BUTTERFLY = new FlowSpriteBatch(VIEW, FlowRenderTypes.BUTTERFLY_COLOR,
            FlowRenderTypes.BUTTERFLY_LIGHT, ButterflyDancerEffect.LAST_COLOR_ROW, ButterflyDancerEffect.COLUMNS);
    private static final FlowSpriteBatch TRADES = new FlowSpriteBatch(VIEW, FlowRenderTypes.TRADES_COLOR,
            FlowRenderTypes.TRADES_LIGHT, MasterOfAllTradesEffect.LAST_COLOR_ROW, MasterOfAllTradesEffect.COLUMNS);
    private static final WeakHashMap<Object, GodspeedTrail> SPEED_TRAILS = new WeakHashMap<>();
    private static final FlowSpriteBatch CROWN = new FlowSpriteBatch(VIEW, FlowRenderTypes.CROWN_COLOR,
            FlowRenderTypes.CROWN_LIGHT, CrownMessengerEffect.LAST_COLOR_ROW, CrownMessengerEffect.COLUMNS);
    private static final FlowSpriteBatch SPEED = new FlowSpriteBatch(VIEW, FlowRenderTypes.SPEED_COLOR,
            FlowRenderTypes.SPEED_LIGHT, GodspeedEffect.LAST_COLOR_ROW, GodspeedEffect.COLUMNS);
    private static GuiGraphics inventoryGraphics;

    static float distanceFade(double distanceSquared) {
        return Mth.clamp((MAX_DISTANCE_SQUARED - (float) distanceSquared) / 520.0f, 0, 1);
    }

    static boolean isPortrait(PoseStack pose) {
        return inventoryGraphics != null && inventoryGraphics.pose() == pose;
    }

    private FlowAuraRenderer() {
    }

    @SubscribeEvent
    public static void renderLevel(RenderLevelStageEvent event) {
        PoseStack pose = WORLD_POSE.forComposite(event);
        if (pose == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            BbsFlows.clearFrame();
            dev.mitowlock.client.vfx.VfxBatch.clear();
            FlowOutline.endFrame();
            return;
        }

        VIEW.world(event.getCamera());
        boolean visible = false;
        try {
            for (AbstractClientPlayer player : minecraft.level.players()) {
                if (!BbsFlows.replaces(player)) visible |= renderWearer(event, pose, player);
            }
            for (BbsFlows.Actor actor : BbsFlows.actors()) {
                Vec3 offset = actor.pos.subtract(event.getCamera().getPosition());
                double distance = offset.lengthSqr();
                if (distance >= MAX_DISTANCE_SQUARED) continue;
                float fade = distanceFade(distance)*actor.opacity;
                pose.pushPose();
                try {
                    pose.translate(offset.x, offset.y, offset.z);
                    pose.scale(actor.scale, actor.scale, actor.scale);
                    VIEW.wearer(offset.scale(1.0/actor.scale), false);
                    float yaw = actor.yaw;
                    if (actor.bones != null) {
                        switch (actor.flow) {
                            case MONSTER -> MONSTER_POSES.put(actor.key, actor.bones.monster);
                            case SINGULARITY -> HEAD_POSES.put(actor.key, actor.bones.head);
                            case DEMON_WINGS -> BODY_POSES.put(actor.key, actor.bones.limbs);
                            default -> {}
                        }
                    }
                    draw(actor.flow, pose.last(), actor.key, actor.time, yaw, fade, distance < 225,
                            actor.id, actor.height, actor.crouch, actor.pos, actor.prev);
                    visible = true;
                } finally {
                    pose.popPose();
                }
            }
            if (visible) {
                FlowComposite.render(minecraft.getMainRenderTarget(), FlowAuraRenderer::finish);
            }
            dev.mitowlock.client.vfx.VfxBatch.world(pose.last().pose(),event.getCamera().getPosition());
        } finally {
            BbsFlows.clearFrame();
            FlowOutline.endFrame();
        }
    }

    private static boolean renderWearer(RenderLevelStageEvent event, PoseStack pose,
                                         Player wearer) {
        if (!(wearer.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof FlowChestplateItem flow)) {
            return false;
        }
        if (wearer.isSpectator() || wearer.isInvisibleTo(Minecraft.getInstance().player)) {
            return false;
        }
        Camera camera = event.getCamera();
        if (wearer == camera.getEntity() && !camera.isDetached()) return false;
        Vec3 cameraPosition = camera.getPosition();
        double distanceSquared = wearer.distanceToSqr(cameraPosition);
        double margin = switch (flow.appearance()) {
            case CROW, DEMON_KING, DEMON_WINGS, WILD_CARD, MAGICIAN, KINGS_AUTHORITY, MASTER_OF_ALL_TRADES, GODSPEED, CROWN_MESSENGER -> 2.45;
            default -> 1.65;
        };
        if (distanceSquared >= MAX_DISTANCE_SQUARED
                || !event.getFrustum().isVisible(wearer.getBoundingBox().inflate(margin))) {
            return false;
        }
        float partialTick = event.getPartialTick();
        Vec3 offset = wearer.getPosition(partialTick).subtract(cameraPosition);
        float yaw = Mth.rotLerp(partialTick, wearer.yBodyRotO, wearer.yBodyRot) * Mth.DEG_TO_RAD;
        pose.pushPose();
        try {
            pose.translate(offset.x, offset.y, offset.z);
            VIEW.wearer(offset, false);
            draw(flow.appearance(), pose.last(), wearer, wearer.tickCount + partialTick,
                    yaw, distanceFade(distanceSquared), distanceSquared < 15.0f * 15.0f);
            return true;
        } finally {
            pose.popPose();
        }
    }

    static void capturePose(Object wearer, FlowAppearance flow, HumanoidModel<?> model, boolean slim) {
        switch (flow) {
            case DEMON_WINGS -> BODY_POSES.computeIfAbsent(wearer, ignored -> new DemonWingsBody.Limbs())
                    .capture(model, slim);
            case SINGULARITY -> {
                var head = HEAD_POSES.computeIfAbsent(wearer, ignored -> new SingularityEffect.Head());
                head.capture(model.head);
            }
            case MONSTER -> {
                var pose = MONSTER_POSES.computeIfAbsent(wearer, ignored -> new MonsterEffect.Pose());
                pose.capture(model, slim);
            }
            default -> { }
        }
    }

    @SubscribeEvent
    public static void startInventory(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            inventoryGraphics = event.getGuiGraphics();
        } else {
            inventoryGraphics = null;
        }
    }

    @SubscribeEvent
    public static void endInventory(ScreenEvent.Render.Post event) {
        inventoryGraphics = null;
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void renderInventoryPlayer(RenderPlayerEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = event.getEntity();
        if (!(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof FlowChestplateItem flow)) return;
        if (!FlowOutline.capturedCpm(player)) capturePose(player, flow.appearance(), event.getRenderer().getModel(),
                player instanceof AbstractClientPlayer client && "slim".equals(client.getModelName()));
        GuiGraphics graphics = inventoryGraphics;
        PoseStack pose = event.getPoseStack();
        if (graphics == null || graphics.pose() != pose || player != minecraft.player || player.isSpectator()
                || !(event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource modelBuffers)) {
            return;
        }

        // Draw the player to the depth buffer before the surrounding sprites.
        modelBuffers.endBatch();
        boolean creative = minecraft.screen instanceof CreativeModeInventoryScreen;
        int center = Math.round(pose.last().pose().m30());
        int feet = Math.round(pose.last().pose().m31());
        int halfWidth = creative ? 21 : 25;
        graphics.enableScissor(center - halfWidth, feet - (creative ? 42 : 66),
                center + halfWidth, feet + 4);
        try {
            VIEW.inventory(pose.last());
            // Vanilla temporarily sets the body's yaw to follow the cursor in this portrait.
            float partialTick = minecraft.getFrameTime();
            float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
            draw(flow.appearance(), pose.last(), player, player.tickCount + partialTick, yaw, 1.0f, true);
            FlowComposite.render(minecraft.getMainRenderTarget(), FlowAuraRenderer::finish);
        } finally {
            graphics.disableScissor();
        }
    }

    private static void draw(FlowAppearance flow, PoseStack.Pose pose, Player wearer, float time,
                             float yaw, float fade, boolean nearby) {
        boolean trail = nearby && flow == FlowAppearance.GODSPEED && !VIEW.isInventory();
        draw(flow, pose, wearer, time, yaw, fade, nearby, wearer.getId(), wearer.getBbHeight(), wearer.isCrouching(),
                trail ? wearer.getPosition(time-wearer.tickCount) : null, trail ? wearer.getPosition(0) : null);
    }

    private static void draw(FlowAppearance flow, PoseStack.Pose pose, Object wearer, float time,
                             float yaw, float fade, boolean nearby, int id, float height, boolean crouched,
                             Vec3 current, Vec3 previous) {
        FlowOutline.include(wearer, VIEW.isInventory());
        switch (flow) {
            case AWAKENED_GENIUS -> {
                GENIUS.begin(pose);
                AwakenedGeniusAura.draw(GENIUS, time, id, VIEW.right.x, VIEW.right.z,
                        height, fade, nearby, VIEW.isFirstPerson());
            }
            case DESTRUCTIVE_IMPULSES -> {
                IMPULSES.begin(pose);
                DestructiveImpulsesAura.draw(IMPULSES, time, id, VIEW.right.x, VIEW.right.z,
                        height, fade, nearby, VIEW.isFirstPerson());
            }
            case CROW -> CROW.render(pose, time, id, yaw, height, fade, nearby);
            case BEE_FREESTYLE -> {
                BEE.begin(pose);
                BeeFreestyleEffect.draw(BEE, time, id, yaw, height, fade, nearby);
            }
            case LIGHTNING -> {
                LIGHTNING.begin(pose);
                LightningEffect.draw(LIGHTNING, time, id, yaw, height, fade, nearby);
            }
            case EMPEROR -> {
                EMPEROR.begin(pose);
                EmperorEffect.draw(EMPEROR, time, id, yaw, height, fade, nearby);
            }
            case DEMON_KING -> {
                DEMON_KING.begin(pose);
                DemonKingEffect.draw(DEMON_KING, time, id, yaw, height, fade, nearby);
            }
            case DRIBBLER -> {
                DRIBBLER.begin(pose);
                DribblerEffect.draw(DRIBBLER, time, id, VIEW.right.x, VIEW.right.z,
                        height, fade, nearby, VIEW.isFirstPerson());
            }
            case SNAKE -> {
                SNAKE.begin(pose);
                if (!VIEW.isFirstPerson()) {
                    SNAKE_WRAP.begin(yaw, height, VIEW.eyeX(), VIEW.eyeZ(), nearby);
                }
                SnakeEffect.draw(SNAKE, SNAKE_WRAP, time, id, VIEW.right.x, VIEW.right.z,
                        height, fade, nearby, VIEW.isFirstPerson());
            }
            case CONTRARIAN -> {
                CONTRARIAN.begin(pose);
                ContrarianEffect.draw(CONTRARIAN, time, id, VIEW.right.x, VIEW.right.z,
                        height, fade, nearby, VIEW.isFirstPerson());
            }
            case BUTTERFLY_DANCER -> {
                BUTTERFLY.begin(pose);
                ButterflyDancerEffect.draw(BUTTERFLY, VIEW, time, id, yaw, height, fade, nearby);
            }
            case MASTER_OF_ALL_TRADES -> {
                TRADES.begin(pose);
                MasterOfAllTradesEffect.draw(TRADES, VIEW, time, id, yaw, height, fade, nearby);
            }
            case CROWN_MESSENGER -> {
                CROWN.begin(pose);
                CrownMessengerEffect.draw(CROWN, VIEW, time, id, yaw, height, fade, nearby);
            }
            case GODSPEED -> {
                SPEED.begin(pose);
                if (nearby && !VIEW.isInventory() && !VIEW.isFirstPerson()) {
                    SPEED_TRAILS.computeIfAbsent(wearer, key -> new GodspeedTrail()).draw(
                            SPEED, VIEW, Mth.floor(time), current, previous, height, fade);
                }
                GodspeedEffect.draw(SPEED, VIEW, time, id, yaw, height, fade, nearby);
            }
            case KINGS_AUTHORITY -> {
                KING.begin(pose);
                KingsAuthorityEffect.draw(KING, VIEW, time, id, yaw, height, fade, nearby);
            }
            case TRAP -> {
                TRAP.begin(pose);
                TrapEffect.draw(TRAP, VIEW, time, id, yaw, height, fade, nearby);
            }
            case MAGICIAN -> {
                MAGICIAN.begin(pose);
                MagicianEffect.draw(MAGICIAN, VIEW, time, id, yaw, height, fade, nearby);
            }
            case GENIUS -> {
                BASE_GENIUS.begin(pose);
                GeniusEffect.draw(BASE_GENIUS, VIEW, time, id, yaw, height, fade, nearby);
            }
            case ICE -> {
                ICE.begin(pose);
                IceEffect.draw(ICE, VIEW, time, id, yaw, height, fade, nearby);
            }
            case STEALTH -> {
                STEALTH.begin(pose);
                StealthEffect.draw(STEALTH, VIEW, time, id, yaw, height, fade, nearby);
            }
            case MONSTER -> {
                MONSTER.begin(pose);
                MONSTER_EFFECT.draw(MONSTER_POSES.get(wearer), time, id, yaw, crouched, fade, nearby);
            }
            case PUZZLE -> {
                PUZZLE.begin(pose);
                PuzzleEffect.draw(PUZZLE, VIEW, time, id, yaw, height, fade, nearby);
            }
            case SINGULARITY -> {
                SINGULARITY.begin(pose);
                SINGULARITY_EFFECT.draw(HEAD_POSES.get(wearer), time, id, yaw, height,
                        crouched, fade, nearby);
            }
            case ACE_EATER -> {
                ACE_EATER.begin(pose);
                ACE_EFFECT.draw(ACE_EATER, time, id, yaw, height, fade, nearby);
            }
            case WILD_CARD -> {
                WILD_CARD.begin(pose);
                boolean ownView = wearer == Minecraft.getInstance().getCameraEntity()
                        && !VIEW.isInventory() && !VIEW.isFirstPerson();
                WildCardEffect.draw(WILD_CARD, VIEW, time, id, yaw, height, fade, nearby, ownView);
            }
            case DEMON_WINGS -> {
                WINGS.begin(pose);
                DemonWingsEffect.draw(WINGS, VIEW, time, id, yaw, height, fade, nearby);
                if (!VIEW.isFirstPerson()) {
                    WINGS_FIRE.begin(pose);
                    WINGS_BODY.draw(BODY_POSES.get(wearer), time, id, yaw, crouched, fade, nearby);
                }
            }
        }
    }

    private static void finish() {
        GENIUS.finish();
        IMPULSES.finish();
        CROW.finish();
        BEE.finish();
        LIGHTNING.finish();
        EMPEROR.finish();
        DEMON_KING.finish();
        DRIBBLER.finish();
        SNAKE.finish();
        CONTRARIAN.finish();
        WINGS.finish();
        WINGS_FIRE.finish();
        WILD_CARD.finish();
        ACE_EATER.finish();
        SINGULARITY.finish();
        PUZZLE.finish();
        MONSTER.finish();
        STEALTH.finish();
        ICE.finish();
        BASE_GENIUS.finish();
        MAGICIAN.finish();
        TRAP.finish();
        KING.finish();
        BUTTERFLY.finish();
        TRADES.finish();
        SPEED.finish();
        CROWN.finish();
    }
}
