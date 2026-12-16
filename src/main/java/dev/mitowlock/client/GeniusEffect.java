package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** The base Genius flow. Emitters are in body space and the individual sprites face the viewer. */
final class GeniusEffect {
    static final int COLUMNS = 10;
    static final int LAST_COLOR_ROW = 7;
    private static final float TAU = Mth.PI * 2;
    private static final int NUMBER = 60, PETAL = 76, AURA = 80, HOT = 81,
            RAY = 82, EMBER = 83, DASH = 84, HAZE = 85;
    // The four groups cycle in a different order from the numbers within a group.
    private static final int[] SEQUENCE = {0, 1, 2, 3, 12, 13, 14, 15, 8, 9, 10, 11, 4, 5, 6, 7};

    private GeniusEffect() {}

    static void draw(FlowSprites out, FlowView view, float ticks, int id, float yaw,
                     float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .137f;
        float scale = Math.min(1, height / 1.8f);
        float c = scale * Mth.cos(yaw), s = scale * Mth.sin(yaw);
        smoke(out, view, t, c, s, height, scale, fade, near);
        numbers(out, view, t, c, s, height, scale, fade, near);
        sparks(out, t, c, s, height, scale, fade, near);
    }

    private static void smoke(FlowSprites out, FlowView view, float t, float c, float s,
                              float h, float scale, float fade, boolean near) {
        int frame = (int) (t * 30);
        // The smoke rises along the shoulders and calves. Its depth is much smaller
        // than its width, especially where it passes the sides of the head.
        int count = near ? 48 : 24;
        for (int i = 0; i < count; i++) {
            float cycle = t * (.91f + .61f * hash(i + 53)) + i * .37137f;
            float age = cycle - (int) cycle;
            int k = (int) cycle * 103 + i * 277;
            float angle = i * Mth.HALF_PI + .89f * (hash(k + 2) - .5f);
            float wave = Mth.sin(age * Mth.PI);
            float level = ((i / 4 * 5 + i % 4) % 12 + hash(k + 6)) / 12;
            float y = .096f + .811f * level + (age - .5f) * .194f;
            float shape = Mth.clamp(1 - Math.abs(y - .59f) * 1.17f, .4f, 1);
            float x = Mth.cos(angle) * (.548f * shape + .068f * wave)
                    + .045f * Mth.sin(t * 8 + i);
            float z = Mth.sin(angle) * (.114f + .099f * shape + .023f * wave);
            float px = c*x - s*z, pz = s*x + c*z;
            float w = scale * (.222f + .078f * hash(k + 9)) * (.79f + .28f * wave);
            float rot = angle + (age - .5f) * (2.6f * hash(k + 11) - 1.3f);
            float alpha = fade * Mth.clamp(wave * 1.6f, 0, 1) * Mth.clamp(y * 12, 0, 1);
            boolean dark = i % 7 == 1 || i % 7 == 4 || i % 7 == 5;
            int tile = (dark ? 30 : 0) + (frame + 13 * i) % 30;
            float hot = .55f + .44f * Mth.sin(t*9 + i*2.21f);
            // Push only the dense smoke behind the skin along the projection ray.
            // The thinner pink wash, digits and sparks have their own depth.
            float bias = Math.max(0, view.towardCamera.dot(px, 0, pz) + .22f);
            float bx = px, by = y*h, bz = pz;
            if (view.isInventory()) {
                bx -= bias * view.towardCamera.x;
                by -= bias * view.towardCamera.y;
                bz -= bias * view.towardCamera.z;
            } else {
                float dx = px - view.eyeX(), dy = by - view.eyeY(), dz = pz - view.eyeZ();
                float b = bias / Math.max(.9f, Mth.sqrt(dx*dx + dy*dy + dz*dz));
                bx += b*dx;
                by += b*dy;
                bz += b*dz;
                w *= 1+b;
            }
            sprite(out, tile, bx, by, bz, w, w*1.09f, rot, alpha);
            sprite(out, AURA, bx, by, bz, w*1.56f, w*1.51f, 0, alpha * (.106f + hot*.201f));
            if (!dark) {
                sprite(out, HOT, bx, by, bz, w*.75f, w*.86f, rot, alpha * hot * .69f);
            } else {
                sprite(out, HAZE + (frame / 3 + i) % 15, px, y*h, pz, w*1.71f, w*1.86f,
                        rot, alpha * .285f);
            }
        }
    }

    private static void numbers(FlowSprites out, FlowView view, float t, float c, float s,
                                float h, float scale, float fade, boolean near) {
        // Two faces and two narrow strips along the arms. Each calculation has
        // a fixed anchor, a slow upward drift and a fast forward or reverse flipbook.
        float front = Math.abs(view.towardCamera.dot(-s, 0, c));
        float profile = Math.abs(view.towardCamera.dot(c, 0, s));
        int count = near ? 104 : 52;
        for (int i = 0; i < count; i++) {
            float cycle = t * (.93f + .64f * hash(97 + i)) + i * .37137f;
            float age = cycle - (int) cycle;
            int k = (int) cycle * 1013 + i * 73;
            boolean side = i % 4 == 0;
            float sign = ((i ^ (i >> 2)) & 1) == 0 ? -1 : 1;
            float y = .056f + .853f * hash(k + 8) + (age - .5f) * .092f;
            float span = y < .37f || y > .74f ? .234f : .462f;
            float x = side ? sign * (span + .087f) : span * (hash(k + 3)*2 - 1);
            float z = side ? (hash(k + 4) - .5f) * .249f : sign * ((y > .712f ? .294f : .191f) + .056f * hash(k + 6));
            float px = c*x - s*z, pz = s*x + c*z;
            float w = (.039f + .029f * hash(k + 7)) * scale;
            float spin = (hash(k + 17) - .5f) * .29f;
            int step = (int) (t*15 + 16*hash(k + 11));
            int tile = NUMBER + SEQUENCE[(hash(k + 13) < .5f ? step : -step) & 15];
            float a = fade * smooth(age * 4.7f) * smooth((1 - age) * 3.7f)
                    * smooth(y * 22) * (.51f + .49f * hash(k + 1));
            a *= smooth((side ? profile : front) * 1.67f + .42f * Math.abs(view.towardCamera.y));
            if (a < .018f) continue;
            sprite(out, tile, px, y*h, pz, w, w, spin, a);
            if (near) sprite(out, AURA, px, y*h, pz, w*1.13f, w*1.05f, spin, a*.38f);
        }
    }

    private static void sparks(FlowSprites out, float t, float c, float s,
                               float h, float scale, float fade, boolean near) {
        for (int i = 0; i < (near ? 78 : 34); i++) {
            float cycle = t * (1.4f + 1.48f * hash(161 + i)) + i * .381966f;
            float age = cycle - (int) cycle;
            int k = (int) cycle * 413 + i * 19;
            boolean petal = i % 5 == 0;
            float angle = TAU * hash(k + 5);
            float y = .014f + hash(k + 7)*.83f + age*.196f;
            float spread = (petal ? .94f : .51f + hash(k + 1)*.41f) + age*.31f;
            float x = Mth.cos(angle) * spread * (.68f - .48f * Math.abs(y-.54f));
            float z = Mth.sin(angle) * spread * .373f;
            float px = c*x - s*z, pz = s*x + c*z;
            float a = fade * Mth.sin(age*Mth.PI);
            float tilt = angle + age * (hash(k+4) - .5f) * 4;
            float w = scale * (.024f + .061f*hash(k+3));
            if (petal) {
                sprite(out, PETAL + (k & 3), px, y*h, pz, w, w*(.19f+.81f*Math.abs(Mth.cos(tilt))),
                        tilt, a);
                sprite(out, AURA, px, y*h, pz, w*1.61f, w*1.61f, tilt, a*.52f);
            } else if (i % 2 == 0) {
                sprite(out, i % 3 == 0 ? DASH : RAY, px, y*h, pz, w*1.61f, .019f*scale,
                        tilt, a*.82f);
            } else {
                sprite(out, EMBER, px, y*h, pz, w*.31f, w*.41f, tilt, a);
            }
        }
    }

    private static void sprite(FlowSprites out, int tile, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        out.draw(tile / COLUMNS, tile % COLUMNS, x, y, z, w, h, angle, alpha);
    }

    private static float smooth(float x) {
        float v = Mth.clamp(x, 0, 1);
        return v*v*(3-2*v);
    }

    private static float hash(int n) {
        int bits = (n ^ 0x9b49) * 0x7feb352d;
        bits = (bits ^ bits >>> 15) * 0x846ca68b;
        bits ^= bits >>> 16;
        return (bits >>> 8) * 0x1.0p-24f;
    }
}
