package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mitowlock.item.FlowAppearance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;
import org.joml.Matrix4f;

/** Slot decoration only. Rarity is independent of the flow's name, emblem and aura colors. */
enum FlowBorder implements IItemDecorator {
    RARE(0xFF1957E5, 0xFF39EFFF, 0xFF1957E5),
    EPIC(0xFF720DFF, 0xFFDA32EF, 0xFF720DFF),
    LEGENDARY(0xFFFDB900, 0xFFFFF066, 0xFFFDB900),
    MYTHIC(0xFFE70400, 0xFFFF150C, 0xFFE70400),
    WORLD_CLASS(0xFFB9B9BC, 0xFFFFFFFF, 0xFFB9B9BC),
    MASTER(0xFFEA5800, 0xFFFFD900, 0xFF48DB00, 0xFF00F0BC,
            0xFF00BEF4, 0xFF303BFF, 0xFFD600CC, 0xFFDA004F);

    private final int[] colors;

    FlowBorder(int... colors) {
        this.colors = colors;
    }

    static FlowBorder forFlow(FlowAppearance flow) {
        return switch (flow) {
            case PUZZLE, LIGHTNING -> RARE;
            case GENIUS, STEALTH, MONSTER, ICE -> EPIC;
            case MAGICIAN, DRIBBLER, DEMON_WINGS, WILD_CARD, CROW, TRAP -> LEGENDARY;
            case SNAKE, KINGS_AUTHORITY, CONTRARIAN, BEE_FREESTYLE -> MYTHIC;
            case EMPEROR, DEMON_KING, DESTRUCTIVE_IMPULSES, AWAKENED_GENIUS,
                    SINGULARITY, ACE_EATER, MASTER_OF_ALL_TRADES -> WORLD_CLASS;
            case BUTTERFLY_DANCER, CROWN_MESSENGER, GODSPEED -> MASTER;
        };
    }

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        RenderType layer = RenderType.gui();
        var buffers = graphics.bufferSource();
        draw(buffers.getBuffer(layer), graphics.pose().last().pose(), x, y);
        buffers.endBatch(layer);
        return true;
    }

    void draw(VertexConsumer vertices, Matrix4f pose, int x, int y) {
        // One GUI pixel inside the 16x16 icon area. Leave the top and the two lower corners open.
        int last = colors.length - 1;
        side(vertices, pose, x, y, colors[0]);
        side(vertices, pose, x + 15, y, colors[last]);
        int step = 14 / last;
        for (int i = 0; i < last; i++) {
            int left = x + 1 + i * step;
            vertex(vertices, pose, left, y + 15, colors[i]);
            vertex(vertices, pose, left, y + 16, colors[i]);
            vertex(vertices, pose, left + step, y + 16, colors[i + 1]);
            vertex(vertices, pose, left + step, y + 15, colors[i + 1]);
        }
    }

    private static void side(VertexConsumer vertices, Matrix4f pose, int x, int y, int color) {
        int clear = color & 0x00FFFFFF;
        vertex(vertices, pose, x, y + 1, clear);
        vertex(vertices, pose, x, y + 15, color);
        vertex(vertices, pose, x + 1, y + 15, color);
        vertex(vertices, pose, x + 1, y + 1, clear);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f pose, int x, int y, int color) {
        // Above the slot background, below the item and its vanilla count overlay.
        vertices.vertex(pose, x, y, 100).color(color).endVertex();
    }
}
