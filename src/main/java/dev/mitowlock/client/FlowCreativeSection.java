package dev.mitowlock.client;

import com.mojang.math.Axis;
import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowChestplateItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID, value = Dist.CLIENT)
public final class FlowCreativeSection {
    private static final int COLUMNS = 9;
    private static final int VISIBLE_ROWS = 5;
    private static final int SCENERY_GROUP = Integer.MAX_VALUE;
    private static final int SLOT_SIZE = 18;
    private static final int LEFT = 8;
    private static final int TOP = 17;
    private static final int WIDTH = COLUMNS * SLOT_SIZE;
    private static final int HEIGHT = SLOT_SIZE;
    private static final Component TITLE = Component.literal("FLOWS");
    private static final Component SCENERY = Component.literal("CENÁRIO");
    private static final Field SELECTED_TAB = ObfuscationReflectionHelper.findField(
            CreativeModeInventoryScreen.class, "f_98507_");
    private static final Field SCROLL_OFFSET = ObfuscationReflectionHelper.findField(
            CreativeModeInventoryScreen.class, "f_98508_");

    private FlowCreativeSection() {
    }

    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        CreativeModeInventoryScreen creative = flowScreen(event.getScreen());
        if (creative != null) {
            prepareRows(creative);
        }
    }

    @SubscribeEvent
    public static void afterRender(ScreenEvent.Render.Post event) {
        CreativeModeInventoryScreen creative = flowScreen(event.getScreen());
        if (creative == null) {
            return;
        }
        int x = creative.getGuiLeft() + LEFT;
        int y = creative.getGuiTop() + TOP;
        GuiGraphics graphics = event.getGuiGraphics();
        drawBanner(graphics, x, y, TITLE);
        int row = sceneryRow(creative);
        if (row >= 0) {
            drawBanner(graphics, x, y + row * SLOT_SIZE, SCENERY);
        }
    }

    private static void drawBanner(GuiGraphics graphics, int x, int y, Component title) {
        // Rotate the vertical GUI gradient so the darkest blue sits behind the title.
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(x, y + HEIGHT, 0);
            pose.mulPose(Axis.ZN.rotationDegrees(90));
            graphics.fill(0, 0, HEIGHT, WIDTH, 0xFF073464);
            graphics.fillGradient(1, 1, HEIGHT - 1, WIDTH - 1, 0xFF0B407D, 0xFF188EDB);
            graphics.fillGradient(HEIGHT - 2, 1, HEIGHT - 1, WIDTH - 1, 0xFF2969A5, 0xFF66C2FF);
        } finally {
            pose.popPose();
        }
        graphics.drawString(Minecraft.getInstance().font, title, x + 6, y + 5, 0xFFFFFF, true);
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        CreativeModeInventoryScreen creative = flowScreen(event.getScreen());
        if (creative == null) {
            return;
        }
        prepareRows(creative);
        double x = event.getMouseX() - creative.getGuiLeft() - LEFT;
        double y = event.getMouseY() - creative.getGuiTop() - TOP;
        int row = (int) (y / SLOT_SIZE);
        if (x >= 0 && x < WIDTH && y >= 0 && (row == 0 || row == sceneryRow(creative))) {
            event.setCanceled(true);
        }
    }

    private static int sceneryRow(CreativeModeInventoryScreen creative) {
        var menu = creative.getMenu();
        // Each rarity starts in column zero. Only the separator has an empty
        // first slot below the pinned title. Use the slots already scrolled by Minecraft.
        if (menu.items.isEmpty() || !menu.items.get(0).isEmpty()) return -1;
        for (int row = 1; row < VISIBLE_ROWS; row++) {
            if (!menu.getSlot(row * COLUMNS).hasItem()) return row;
        }
        return -1;
    }

    private static CreativeModeInventoryScreen flowScreen(Screen screen) {
        if (!(screen instanceof CreativeModeInventoryScreen creative)) {
            return null;
        }
        try {
            return SELECTED_TAB.get(null) == MitowLock.FLOWS_TAB.get() ? creative : null;
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Could not read the selected creative tab", error);
        }
    }

    private static int rarity(ItemStack stack) {
        return stack.getItem() instanceof FlowChestplateItem flow
                ? FlowBorder.forFlow(flow.appearance()).ordinal()
                : SCENERY_GROUP;
    }

    private static boolean arrangeRows(List<ItemStack> items) {
        // The empty header marks a list we've already formatted. Only pad the
        // client menu, never the tab's item collection or creative search results.
        if (items.isEmpty() || items.get(0).isEmpty()) {
            return false;
        }
        // Stable sort preserves the order of FLOW_ITEMS within each rarity.
        items.sort(Comparator.comparingInt(FlowCreativeSection::rarity));
        items.addAll(0, Collections.nCopies(COLUMNS, ItemStack.EMPTY));
        int previous = rarity(items.get(COLUMNS));
        for (int i = COLUMNS + 1; i < items.size(); i++) {
            int current = rarity(items.get(i));
            if (current != previous) {
                int padding = (COLUMNS - i % COLUMNS) % COLUMNS;
                // Reserve a full row between the last flow and the first scenery block.
                if (current == SCENERY_GROUP) padding += COLUMNS;
                items.addAll(i, Collections.nCopies(padding, ItemStack.EMPTY));
                i += padding;
                previous = current;
            }
        }
        return true;
    }

    private static void prepareRows(CreativeModeInventoryScreen creative) {
        var menu = creative.getMenu();
        if (arrangeRows(menu.items)) {
            menu.scrollTo(scrollOffset(creative));
        }

        // Hide only the visible slots under the pinned banner. Scrolling restores them from menu.items.
        for (int column = 0; column < COLUMNS; column++) {
            var slot = menu.getSlot(column);
            if (slot.hasItem()) {
                slot.set(ItemStack.EMPTY);
            }
        }
    }

    private static float scrollOffset(CreativeModeInventoryScreen creative) {
        try {
            return SCROLL_OFFSET.getFloat(creative);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Could not read the creative tab scroll offset", error);
        }
    }
}
