package dev.mitowlock.client;

import net.minecraft.util.Mth;

final class TrapEffect {
    static final int COLUMNS = 14;
    static final int LAST_COLOR_ROW = 11;
    private static final int FRAMES = 56;

    private TrapEffect() {}

    static <T extends FlowSprites & SnakeWrap.Sink> void draw(T out, FlowView view, float ticks,
            int id, float yaw, float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .137f;
        int frame = Mth.floor(t * 30);
        float size = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw), s = Mth.sin(yaw);
        float profile = Math.abs(c * view.towardCamera.x + s * view.towardCamera.z);
        float rx = view.right.x, rz = view.right.z;
        float mid = height * .62f;
        // Move the flame sheet along the sight line, preserving its projected size and
        // position even when the wearer is off centre. Inventory uses parallel rays.
        float depth = .34f * size;
        float k = view.isInventory() ? 0 : depth / Math.max(.9f,
                view.towardCamera.dot(view.eyeX(), view.eyeY() - mid, view.eyeZ()));
        float x = view.isInventory() ? -depth * view.towardCamera.x : -view.eyeX() * k;
        float y = view.isInventory() ? -depth * view.towardCamera.y : -view.eyeY() * k;
        float z = view.isInventory() ? -depth * view.towardCamera.z : -view.eyeZ() * k;
        for (int side = -1; side <= 1; side += 2) {
            int tile = Math.floorMod(frame + (side > 0 ? 23 : 0), FRAMES);
            float w = side * 1.18f * size * (1 + k);
            float h = height * (1 + k);
            float split = y + mid * (1 + k);
            sheet(out, tile, x, z, rx * w, rz * w, split, y + 1.19f * h, fade);
            sheet(out, tile + FRAMES, x, z, rx * w, rz * w, y + .05f * h, split, fade);
        }

        // Staggered curls around the calves and shoulders. Their centres follow body yaw.
        int count = near ? 28 : 14;
        for (int i = 0; i < count; i++) {
            boolean lower = (i & 1) == 0;
            float phase = t * (.68f + (i % 5) * .043f) + i * .618034f;
            float u = phase - Mth.floor(phase);
            float a = i * 1.94f + .22f * Mth.sin(t * 3 + i);
            float radius = lower ? .26f + u * .17f : .52f - u * .32f;
            float lx = radius * Mth.cos(a), lz = .84f * radius * Mth.sin(a);
            float px = (c * lx - s * lz) * size, pz = (s * lx + c * lz) * size;
            float py = height * (lower ? .174f + .24f * u : .658f + .385f * u);
            float r = size * (.28f + .06f * Mth.sin(i * 7.52f));
            float alpha = fade * Mth.sin(u * Mth.PI);
            float bias = Math.max(0, view.towardCamera.dot(px, 0, pz) + .20f * size);
            float f = view.isInventory() ? 0 : k * bias / depth;
            float bx = view.isInventory() ? -view.towardCamera.x * bias : (px - view.eyeX()) * f;
            float by = view.isInventory() ? -view.towardCamera.y * bias : (py - view.eyeY()) * f;
            float bz = view.isInventory() ? -view.towardCamera.z * bias : (pz - view.eyeZ()) * f;
            r *= 1 + f;
            sprite(out, 112 + Math.floorMod(frame + i * 13, 42), px + bx, py + by, pz + bz,
                    r, r * 1.18f, a + .52f * u, alpha);
        }
        for (int side = -1; side <= 1; side += 2) {
            float offset = side * size;
            // When a shoulder turns edge-on the inner roll becomes visible under it.
            if (profile > .04f) {
                for (int j = 0; j < (near ? 6 : 3); j++) {
                    float u = (t * .86f + j * .382f + .1f * side) % 1;
                    float spread = (.25f + .083f * Mth.sin(j * 13.61f + t * 3)) * offset;
                    sprite(out, 112 + Math.floorMod(frame + 7 * j + side, 42),
                            rx * spread + x, y + (.24f + .58f * u) * height * (1 + k), rz * spread + z,
                            size * .247f, size * .31f, j + side * u, fade * profile * Mth.sin(u * Mth.PI));
                }
            }
            float beat = .5f + .5f * Mth.sin(t * 5.3f + side);
            float streak = fade * (.12f + .87f * profile * profile) * (side > 0 ? 1 : .35f);
            float d = offset * (.49f + beat * .055f);
            sprite(out, 154 + Math.floorMod(frame / 2 + side, 10), rx * d, height * .57f, rz * d,
                    size * .318f, height * .57f, side * -.29f, streak);
            if (near) {
                sprite(out, 164 + Math.floorMod(frame / 3 + side, 4), rx * d, height * .54f, rz * d,
                        size * .19f, height * .46f, side * -.37f, streak * .8f);
            }
            sprite(out, 190, rx * offset * .61f, height * .61f, rz * offset * .61f,
                    size * .53f, height * .52f, 0, fade * (.5f + .14f * beat));
            sprite(out, 189, rx * offset * .32f, height * .25f, rz * offset * .32f,
                    size * .44f, height * .24f, 0, fade * .28f);
            // Reflected cyan along the edges facing the flames.
            sprite(out, 194, c * offset * .49f, height * .66f, s * offset * .49f,
                    size * .16f, height * .23f, 0, fade * .33f * (1 - profile));
        }
        if (!near) return;
        float spark = .5f + .5f * Mth.sin(t * 5.4f);
        float tip = .18f * Mth.sin(t * 2.7f) * size;
        sprite(out, 192, rx * tip + x, height * (1.025f + .018f * spark) * (1 + k) + y, rz * tip + z,
                size * .30f, size * .093f, .26f * Mth.cos(t * 2.7f), fade * spark * .92f);
        for (int i = 0; i < 13; i++) {
            float f = t * (.81f + .085f * (i % 4)) + .382f * i;
            float u = f - Mth.floor(f);
            float side = (i & 1) == 0 ? 1 : -1;
            float d = side * size * (.37f + .56f * u + .09f * Mth.sin(t * 4.3f + i));
            float py = height * (.12f + (i % 7) * .093f + u * .325f);
            float r = size * (.073f + .02f * (i % 4));
            sprite(out, 168 + Math.floorMod(frame + i * 4, 21), rx * d, py, rz * d,
                    r, r * .48f, side * (u * 3.8f + i), fade * Mth.sin(u * Mth.PI));
        }
    }

    private static void sheet(SnakeWrap.Sink out, int tile, float x, float z, float dx, float dz,
                              float low, float high, float alpha) {
        int row = tile / COLUMNS, col = tile % COLUMNS;
        out.stripVertex(row, col, x, low, z, 0, 1, alpha);
        out.stripVertex(row, col, x + dx, low, z + dz, 1, 1, alpha);
        out.stripVertex(row, col, x + dx, high, z + dz, 1, 0, alpha);
        out.stripVertex(row, col, x, high, z, 0, 0, alpha);
    }

    private static void sprite(FlowSprites out, int tile, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        out.draw(tile / COLUMNS, tile % COLUMNS, x, y, z, w, h, angle, alpha);
    }
}
