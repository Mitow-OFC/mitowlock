package dev.mitowlock.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dev.mitowlock.MitowLock;

@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID)
public final class FlowChestplateItem extends Item implements Equipable {
    private final FlowAppearance appearance;

    public FlowChestplateItem(FlowAppearance appearance) {
        super(new Item.Properties().stacksTo(1));
        this.appearance = appearance;
    }

    @Override
    public Component getName(ItemStack stack) {
        return appearance.displayName();
    }

    @Override
    public Component getDescription() {
        return appearance.displayName();
    }

    public int iconColor(int layer) {
        return appearance.iconColor(layer);
    }

    public FlowAppearance appearance() {
        return appearance;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return getEquipmentSlot();
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot slot, Entity entity) {
        return !(entity instanceof ArmorStand) && super.canEquip(stack, slot, entity);
    }

    // Vanilla stands swap items directly on interactAt. Leave empty-hand removal
    // available for flows placed in worlds saved with older versions.
    @SubscribeEvent
    public static void onInteractAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget() instanceof ArmorStand && event.getItemStack().getItem() instanceof FlowChestplateItem) {
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }
}
