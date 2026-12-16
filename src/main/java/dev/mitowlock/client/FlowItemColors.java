package dev.mitowlock.client;

import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FlowItemColors {
    private FlowItemColors() {
    }

    @SubscribeEvent
    public static void registerBorders(RegisterItemDecorationsEvent event) {
        for (RegistryObject<Item> entry : MitowLock.FLOW_ITEMS) {
            FlowChestplateItem item = (FlowChestplateItem) entry.get();
            event.register(item, FlowBorder.forFlow(item.appearance()));
        }
    }

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.Item event) {
        Item[] flows = MitowLock.FLOW_ITEMS.stream().map(RegistryObject::get).toArray(Item[]::new);
        event.register((stack, layer) -> ((FlowChestplateItem) stack.getItem()).iconColor(layer), flows);
    }
}
