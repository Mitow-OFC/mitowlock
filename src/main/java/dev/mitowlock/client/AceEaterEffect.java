package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Body-local emitters. Only individual 2D sprites face the view. */
final class AceEaterEffect {
    // 16 x 16 atlas: plasma, flares, cloth discharges, dense curls and a pin light.
    private static final int PLASMA = 0, FLARE = 64, ARC = 128, CURL = 192, SPARK = 255;

    private final FlowView view;

    AceEaterEffect(FlowView view) {
        this.view = view;
    }

    void draw(FlowSprites out, float ticks, int id, float yaw, float height,
                     float fade, boolean nearby) {
        float clock = ticks * 1.5f + (id & 63) * 19;
        int frame = (int) clock;
        float size = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw) * size, s = Mth.sin(yaw) * size;
        for (int side = -1; side <= 1; side += 2) {
            int offset = side < 0 ? 0 : 27;
            for (int level = 0; level < 6; level++) {
                int phase = offset + level * 19;
                float wave = clock * .117f + phase;
                float rise = .036f * Mth.sin(wave);
                float breadth = level < 2 ? .15f : level < 5 ? .289f : .175f;
                float x = (breadth + .051f * Mth.cos(wave)) * side;
                float y = .155f + .141f * level + rise;
                float r = level == 0 ? .306f : level == 5 ? .337f : .391f;
                float tilt = .42f * Mth.sin(wave * .71f);

                // Depth testing against the player hides the inner ends of the curls.
                sprite(out, CURL + (frame + phase) % 63, c, s, height, size,
                        x, y, .042f * Mth.sin(wave), side * r * 1.27f, r * .91f, tilt, fade);
                sprite(out, PLASMA + ((frame + phase + 9) & 63), c, s, height, size,
                        x * 1.32f, y + .032f, 0, -side * r * 1.12f, r * .94f, -tilt, fade);

                // Short front and rear plumes fill the silhouette in profile.
                float depth = side * (.066f + .013f * Mth.sin(wave));
                sprite(out, PLASMA + ((frame + phase + 35) & 63), c, s, height, size,
                        .056f * Mth.cos(wave), y, depth, side * r * 1.31f, r, tilt, fade);
                if (nearby && (level == 1 || level == 4)) {
                    sprite(out, CURL + (frame + phase + 23) % 63, c, s, height, size,
                            .065f * side, y + .037f, -depth, -side * r * 1.18f, r, tilt, fade);
                }
            }

            // The filaments crossing the shirt are independent of the outer plasma.
            sprite(out, ARC + ((frame + offset) & 63), c, s, height, size,
                    0, .451f, side * .204f, side * .474f, .588f, 0, fade);
            if (nearby) {
                sprite(out, ARC + ((frame + offset + 36) & 63), c, s, height, size,
                        .33f * side, .39f, 0, .327f, .352f, side * .43f, fade);
                sprite(out, ARC + ((frame + offset + 19) & 63), c, s, height, size,
                        .49f * side, .641f, 0, .235f, .287f, -.45f * side, fade);
            }
        }
        // Each flare grows out of the volume and expires before restarting.
        int count = nearby ? 15 : 6;
        for (int i = 0; i < count; i++) {
            float cycle = clock / (15 + i % 9) + i * .618034f;
            float age = cycle - (int) cycle;
            int key = (int) cycle * 73 + i * 139;
            float angle = i * 2.4f + hash(key) * .56f;
            float x = Mth.cos(angle) * (.38f + .173f * age);
            float z = Mth.sin(angle) * (.22f + .226f * age);
            float y = .225f + .513f * hash(key + 2) + age * .15f;
            float r = (.344f + .211f * age) * (.82f + .36f * hash(key + 11));
            sprite(out, FLARE + ((frame + 11 * i) & 63), c, s, height, size,
                    x, y, z, (i & 1) == 0 ? -r : r, r, .54f * Mth.sin(angle + age), envelope(age) * fade);
        }

        for (int i = 0; i < (nearby ? 27 : 8); i++) {
            float cycle = i * .755f + clock / (19 + i % 13);
            float age = cycle - (int) cycle;
            int key = (int) cycle * 157 + i * 31;
            float angle = hash(key) * 6.283185f;
            float spread = .29f + age * (.4f + .78f * hash(key + 3));
            float y = .12f + .8f * hash(key + 17) + age * .32f;
            float r = .014f + .041f * hash(key + 8);
            sprite(out, SPARK, c, s, height, size, spread * Mth.cos(angle), y,
                    spread * .74f * Mth.sin(angle), r, r, 0, fade * envelope(age));
        }
    }

    private static float envelope(float age) {
        return Math.min(1, Math.min(age * 5, (1 - age) * 3));
    }

    private static float hash(int n) {
        n = (n ^ (n >>> 16)) * 0x7feb352d;
        n = (n ^ (n >>> 15)) * 0x846ca68b;
        return ((n ^ (n >>> 16)) >>> 8) * 0x1.0p-24f;
    }

    private void sprite(FlowSprites out, int tile, float c, float s, float height, float size,
                        float x, float y, float z, float w, float h, float angle, float alpha) {

        float px = c * x - s * z;
        float py = y * height;
        float pz = s * x + c * z;
        if (tile < ARC || (tile >= CURL && tile < SPARK)) {
            // Test the thick plasma a little deeper, so a tilted view does not slice
            // the face or shoulder. Move along the eye ray and scale by the same
            // ratio: the projected center and dimensions are exactly unchanged.
            float bias = (.337f + .22f * Math.abs(view.towardCamera.y)
                    + (tile >= FLARE && tile < ARC ? .14f : 0)) * size;
            if (view.isInventory()) {
                px -= bias * view.towardCamera.x;
                py -= bias * view.towardCamera.y;
                pz -= bias * view.towardCamera.z;
            } else {
                float dx = px - view.eyeX(), dy = py - view.eyeY(), dz = pz - view.eyeZ();
                float shift = bias / Math.max(.5f, Mth.sqrt(dx * dx + dy * dy + dz * dz));
                px += shift * dx;
                py += shift * dy;
                pz += shift * dz;
                size *= 1 + shift;
            }
        }
        out.draw(tile >> 4, tile & 15, px, py, pz, w * size, h * size, angle, alpha);
    }
}
