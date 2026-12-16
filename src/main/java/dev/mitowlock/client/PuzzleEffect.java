package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Blue flame bands and two populations of drifting, flat jigsaw pieces. */
final class PuzzleEffect {
    static final int LAST_COLOR_ROW = 6;
    private static final float TAU = 6.2831853f;
    private static final int BLACK = 0, CYAN = 1;
    private static final int TAB_LIGHT = 0, HALO = 1, CORE = 2, PIN = 3, HAZE = 4;

    // Each band follows the player's own lateral axis. The narrower ankles
    // and crown leave the widest part of the fire at the player's elbows.
    private record Band(float level, float lateral, float width, float rise) {}
    private static final Band[] BANDS = {
            new Band(.125f, .184f, .395f, .202f),
            new Band(.282f, .253f, .477f, .242f),
            new Band(.454f, .403f, .55f, .248f),
            new Band(.625f, .437f, .51f, .257f),
            new Band(.764f, .354f, .490f, .233f),
            new Band(.891f, .221f, .43f, .213f)
    };

    private PuzzleEffect() {}

    static void draw(FlowSprites sprites, FlowView view, float ticks, int id, float yaw,
                     float height, float fade, boolean nearby) {
        float time = ticks * .05f + (id & 63) * .173f;
        float scale = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw) * scale, s = Mth.sin(yaw) * scale;
        for (int side = -1; side <= 1; side += 2) {
            for (int band = 0; band < BANDS.length; band++) {
                flame(sprites, view, time, c, s, height, scale, fade, side, band, nearby);
            }
        }
        pieces(sprites, time, c, s, height, scale, fade, nearby);
        sparks(sprites, time, c, s, height, scale, fade, nearby);
    }

    private static void flame(FlowSprites out, FlowView view, float time, float c, float s,
                              float h, float scale, float alpha, int side, int index, boolean near) {
        Band b = BANDS[index];
        int phase = index * 17 + (side == 1 ? 23 : 0);
        int frame = ((int) (time * 30) + phase) % 48;
        float wave = time * 5.7f + phase;
        float x = side * (b.lateral + .044f * Mth.sin(wave));
        float y = h * (b.level + .018f * Mth.sin(wave * .84f));
        float z = .062f * Mth.sin(wave * .74f);
        float w = b.width * scale * (1 + .092f * Mth.sin(wave * 1.46f));
        float angle = .34f * Mth.sin(wave) - side * .09f;
        float px = c * x - s * z, pz = s * x + c * z;

        // A second, short plume just inside the chest/back keeps the side
        // silhouette full when one arm is directly in front of the other.
        if (near && index > 0 && index < 5) {
            float along = side * (.119f + .019f * Mth.sin(wave * .81f));
            int plume = (frame + 8) % 48;
            float sx = -s * along - .16f * scale * view.towardCamera.x;
            float sz = c * along - .16f * scale * view.towardCamera.z;
            out.draw(plume / 8, plume % 8, sx, y, sz, side * w * .98f, b.rise * h,
                    -.21f * side, alpha * .88f);
            out.draw(7, CORE, sx, y, sz, .39f * scale, .20f * h, 0, alpha * .47f);
        }

        // Keep the hot part within the silhouette even in profile. Only
        // depth is biased. Projection and the distance between emitters stay intact.
        float depth = (.196f + b.lateral * .55f) * scale;
        float size = 1;
        if (view.isInventory()) {
            px -= depth * view.towardCamera.x;
            y -= depth * view.towardCamera.y;
            pz -= depth * view.towardCamera.z;
        } else {
            float dx = px - view.eyeX(), dy = y - view.eyeY(), dz = pz - view.eyeZ();
            float offset = depth / Math.max(.5f, Mth.sqrt(dx * dx + dy * dy + dz * dz));
            px += offset * dx;
            y += offset * dy;
            pz += offset * dz;
            size += offset;
        }
        out.draw(frame / 8, frame % 8, px, y, pz, side * w * size * .95f, h * b.rise * size, angle, alpha);
        out.draw(7, CORE, px, y, pz, w * .78f * size, h * b.rise * size, 0, alpha * .35f);
        if (near) {
            // Short, detached wisps move up over the outside edge of each band.
            float cycle = time * 1.37f + phase * .318f;
            float age = cycle - (int) cycle;
            float lift = (age - .32f) * h * .215f;
            float reach = side * age * (.12f + .085f * Mth.cos(phase));
            float spread = w * (.62f - .31f * age) * size;
            int tip = (frame + 16) % 48;
            out.draw(tip / 8, tip % 8, px + c * reach, y + lift, pz + s * reach,
                    -side * spread, .142f * h * size, angle + side * .33f,
                    alpha * .57f * Mth.sin(age * Mth.PI));
            int curl = (frame + 29) % 48;
            out.draw(curl / 8, curl % 8, px, y, pz, -side * w * size * 1.06f,
                    h * b.rise * size * .87f, -.54f * side - angle, alpha * .69f);
            out.draw(7, HAZE, px, y, pz, w * 1.14f * size, h * .237f * size, 0, alpha * .41f);
        }
    }

    private static void pieces(FlowSprites out, float time, float c, float s,
                               float h, float scale, float alpha, boolean near) {
        for (int i = 0; i < (near ? 35 : 19); i++) {
            float cycle = time * (.79f + .43f * random(i + 7)) + .618034f * i;
            int emission = (int) cycle;
            float age = cycle - emission;
            int key = emission * 179 + i * 331;
            boolean lit = (i & 1) == 0;
            // Short drifts near the kit alternate with outward bursts.
            float direction = i * 2.39996f + (random(key + 2) - .5f) * 1.7f;
            float outward = 1 - (1 - age) * (1 - age);
            float radius = .23f + .21f * random(key + 3)
                    + outward * (i % 3 == 0 ? .242f : .64f + .417f * random(key + 5));
            float x = radius * Mth.cos(direction);
            float z = radius * Mth.sin(direction) * .87f;
            float level = .114f + .714f * ((i % 7 + random(key + 8)) / 7);
            float y = h * (level + (random(key + 11) - .41f) * .51f * outward);
            if (y < .02f) continue;
            float turn = (random(key + 19) - .5f) * 1.9f;
            float angle = TAU * random(key + 6) + turn * age;
            float tilt = Mth.cos(TAU * random(key + 7) + turn * age * 1.2f);
            float aspect = .24f + .76f * Math.abs(tilt);
            float shrink = 1 - age * age * .92f;
            float r = scale * (.083f + .049f * random(key + 13)) * shrink;
            float fade = alpha * Math.min(1, Math.min(age * 11, (1 - age) * 8));
            float px = c * x - s * z, pz = s * x + c * z;
            out.draw(6, lit ? CYAN : BLACK, px, y, pz, r, r * aspect, angle, fade);
            if (lit) {
                out.draw(7, HALO, px, y, pz, 2.34f * r, 2.34f * r, 0, .67f * fade);
                if (near) out.draw(7, TAB_LIGHT, px, y, pz, r, r * aspect, angle, .54f * fade);
            }
        }
    }

    private static void sparks(FlowSprites out, float time, float c, float s, float h,
                               float scale, float alpha, boolean near) {
        for (int i = 0; i < (near ? 23 : 9); i++) {
            float cycle = time * (1.16f + .65f * random(i + 42)) + i * .75488f;
            float age = cycle - (int) cycle;
            int key = i * 229 + (int) cycle * 47;
            float theta = TAU * random(key + 21);
            float radius = .22f + age * .53f;
            float x = radius * Mth.cos(theta), z = radius * Mth.sin(theta);
            float y = h * (.045f + .60f * random(key + 13) + .22f * age);
            float r = scale * (.014f + .022f * random(key + 29));
            float fade = alpha * Mth.sin(age * Mth.PI);
            float px = c * x - s * z, pz = s * x + c * z;
            out.draw(7, PIN, px, y, pz, r, r, 0, fade);
            if (near) {
                float halo = r * (i % 6 == 0 ? 5.2f : 2.45f);
                out.draw(7, HAZE, px, y, pz, halo, halo, 0, .43f * fade);
            }
        }
    }

    private static float random(int n) {
        n = (n ^ (n >>> 16)) * 0x7feb352d;
        n = (n ^ (n >>> 15)) * 0x846ca68b;
        return ((n ^ (n >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
