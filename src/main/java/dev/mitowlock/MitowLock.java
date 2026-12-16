package dev.mitowlock;

import dev.mitowlock.goal.GoalBlock;
import dev.mitowlock.goal.GoalEntity;
import dev.mitowlock.score.ScoreEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dev.mitowlock.item.FlowAppearance;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

@Mod(MitowLock.MOD_ID)
public final class MitowLock {
    public static final String MOD_ID = "mitowlock";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Item> AWAKENED_GENIUS_FLOW = flow(FlowAppearance.AWAKENED_GENIUS);
    public static final RegistryObject<Item> DESTRUCTIVE_IMPULSES_FLOW = flow(FlowAppearance.DESTRUCTIVE_IMPULSES);
    public static final RegistryObject<Item> CROW_FLOW = flow(FlowAppearance.CROW);
    public static final RegistryObject<Item> BEE_FREESTYLE_FLOW = flow(FlowAppearance.BEE_FREESTYLE);
    public static final RegistryObject<Item> LIGHTNING_FLOW = flow(FlowAppearance.LIGHTNING);
    public static final RegistryObject<Item> EMPEROR_FLOW = flow(FlowAppearance.EMPEROR);
    public static final RegistryObject<Item> DEMON_KING_FLOW = flow(FlowAppearance.DEMON_KING);
    public static final RegistryObject<Item> DRIBBLER_FLOW = flow(FlowAppearance.DRIBBLER);
    public static final RegistryObject<Item> SNAKE_FLOW = flow(FlowAppearance.SNAKE);
    public static final RegistryObject<Item> KINGS_AUTHORITY_FLOW = flow(FlowAppearance.KINGS_AUTHORITY);
    public static final RegistryObject<Item> CONTRARIAN_FLOW = flow(FlowAppearance.CONTRARIAN);
    public static final RegistryObject<Item> DEMON_WINGS_FLOW = flow(FlowAppearance.DEMON_WINGS);
    public static final RegistryObject<Item> WILD_CARD_FLOW = flow(FlowAppearance.WILD_CARD);
    public static final RegistryObject<Item> ACE_EATER_FLOW = flow(FlowAppearance.ACE_EATER);
    public static final RegistryObject<Item> SINGULARITY_FLOW = flow(FlowAppearance.SINGULARITY);
    public static final RegistryObject<Item> PUZZLE_FLOW = flow(FlowAppearance.PUZZLE);
    public static final RegistryObject<Item> MONSTER_FLOW = flow(FlowAppearance.MONSTER);
    public static final RegistryObject<Item> STEALTH_FLOW = flow(FlowAppearance.STEALTH);
    public static final RegistryObject<Item> ICE_FLOW = flow(FlowAppearance.ICE);
    public static final RegistryObject<Item> GENIUS_FLOW = flow(FlowAppearance.GENIUS);
    public static final RegistryObject<Item> MAGICIAN_FLOW = flow(FlowAppearance.MAGICIAN);
    public static final RegistryObject<Item> TRAP_FLOW = flow(FlowAppearance.TRAP);

    public static final RegistryObject<Item> BUTTERFLY_DANCER_FLOW = flow(FlowAppearance.BUTTERFLY_DANCER);
    public static final RegistryObject<Item> MASTER_OF_ALL_TRADES_FLOW = flow(FlowAppearance.MASTER_OF_ALL_TRADES);
    public static final RegistryObject<Item> CROWN_MESSENGER_FLOW = flow(FlowAppearance.CROWN_MESSENGER);
    public static final RegistryObject<Item> GODSPEED_FLOW = flow(FlowAppearance.GODSPEED);

    public static final List<RegistryObject<Item>> FLOW_ITEMS = List.of(
            PUZZLE_FLOW, LIGHTNING_FLOW,
            GENIUS_FLOW, STEALTH_FLOW, MONSTER_FLOW, ICE_FLOW,
            MAGICIAN_FLOW, DRIBBLER_FLOW, DEMON_WINGS_FLOW, WILD_CARD_FLOW, CROW_FLOW, TRAP_FLOW,
            SNAKE_FLOW, KINGS_AUTHORITY_FLOW, CONTRARIAN_FLOW, BEE_FREESTYLE_FLOW,
            EMPEROR_FLOW, DEMON_KING_FLOW, DESTRUCTIVE_IMPULSES_FLOW, AWAKENED_GENIUS_FLOW, SINGULARITY_FLOW, ACE_EATER_FLOW, MASTER_OF_ALL_TRADES_FLOW,
            BUTTERFLY_DANCER_FLOW, CROWN_MESSENGER_FLOW, GODSPEED_FLOW);

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    public static final RegistryObject<GoalBlock.Root> GOAL = BLOCKS.register("stadium_goal", GoalBlock.Root::new);
    public static final RegistryObject<GoalBlock.Part> GOAL_PART = BLOCKS.register("goal_part", GoalBlock.Part::new);
    public static final RegistryObject<BlockEntityType<GoalEntity>> GOAL_ENTITY = ENTITIES.register("stadium_goal",
            () -> BlockEntityType.Builder.of(GoalEntity::new, GOAL.get()).build(null));
    public static final RegistryObject<Item> GOAL_ITEM = ITEMS.register("stadium_goal", GoalBlock.Item::new);

    public static final RegistryObject<GoalBlock.Root> SCORE = BLOCKS.register("scoreboard", () -> new GoalBlock.Root(true));
    public static final RegistryObject<GoalBlock.BoardPart> SCORE_PART = BLOCKS.register("scoreboard_part", GoalBlock.BoardPart::new);
    public static final RegistryObject<BlockEntityType<ScoreEntity>> SCORE_ENTITY = ENTITIES.register("scoreboard",
            () -> BlockEntityType.Builder.of(ScoreEntity::new, SCORE.get()).build(null));
    public static final RegistryObject<Item> SCORE_ITEM = ITEMS.register("scoreboard", () -> new GoalBlock.Item(SCORE.get()));

    private static final RegistryObject<Item> TAB_ICON = ITEMS.register("tab_icon", () -> new Item(new Item.Properties()));
    public static final RegistryObject<CreativeModeTab> FLOWS_TAB = CREATIVE_TABS.register("flows", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mitowlock.flows"))
            .icon(() -> new ItemStack(TAB_ICON.get()))
            .withBackgroundLocation(ResourceLocation.tryBuild(MOD_ID,
                    "textures/gui/container/creative_inventory/tab_mitowlock.png"))
            .displayItems((parameters, output) -> {
                FLOW_ITEMS.forEach(item -> output.accept(item.get()));
                output.accept(GOAL_ITEM.get());
                output.accept(SCORE_ITEM.get());
            })
            .build());

    private static RegistryObject<Item> flow(FlowAppearance appearance) {
        return ITEMS.register(appearance.id(), () -> new FlowChestplateItem(appearance));
    }

    public MitowLock() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ScoreEntity.register();
        modBus.addListener(dev.mitowlock.client.vfx.VfxBootstrap::common);
        modBus.addListener(dev.mitowlock.client.vfx.VfxBootstrap::client);
        BLOCKS.register(modBus);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);
    }
}
