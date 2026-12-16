package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Upright column, intermittent electrical arcs and tumbling suit symbols. */
final class MagicianEffect {
    static final int COLUMNS = 10;
    static final int LAST_COLOR_ROW = 3;
    private static final int SUIT = 30, CHIP = 34, VEIL = 38, ARC = 40, VAPOR = 70;
    private static final int PINK = 90, WHITE = 91, HAZE = 92, SPARK = 93, FLARE = 94,
            STREAK = 95, POINT = 97, GLINT = 98, BEAM = 99;
    private static final float TAU = 2 * Mth.PI;

    private MagicianEffect() {}

    static <T extends FlowSprites & SnakeWrap.Sink> void draw(T out, FlowView view, float ticks,
            int id, float yaw, float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .163f;
        float size = Math.min(1, height / 1.8f);
        float c = size * Mth.cos(yaw), s = size * Mth.sin(yaw);
        int frame = (int) (t * 30);
        // The inventory portrait only has a few pixels of headroom above the player.
        float plumeHeight = view.isInventory() ? height*.715f : height;
        column(out, view, frame % 30, t, size, plumeHeight, fade);
        radiance(out, view, t, frame, c, s, size, height, fade, near);
        arcs(out, t, frame, c, s, size, height, fade, near);
        fragments(out, t, c, s, size, height, fade, near);
    }

    private static void column(SnakeWrap.Sink out, FlowView view, int frame, float t,
                               float size, float h, float fade) {
        // Keep the feet rooted when looking down. Only the horizontal axis faces the viewer.
        float w = size * (1.046f + .031f * Mth.sin(t * 6));
        float dx = view.right.x * w, dz = view.right.z * w;
        float top = h * (1.69f + .018f * Mth.sin(t * 9)), bottom = -.012f * h;
        int row = frame / COLUMNS, col = frame % COLUMNS;
        out.stripVertex(row, col, -dx, bottom, -dz, 0, 1, fade);
        out.stripVertex(row, col,  dx, bottom,  dz, 1, 1, fade);
        out.stripVertex(row, col,  dx, top,     dz, 1, 0, fade);
        out.stripVertex(row, col, -dx, top,    -dz, 0, 0, fade);
    }

    // Keep broad bloom behind the model even when a steep view would drive
    // a camera-facing light through the legs. Scaling along the eye ray preserves its projection.
    private static void backLight(FlowSprites out, FlowView view, int tile, float y, float w,
                                  float h, float angle, float alpha) {
        float offset = .48f + .86f * Math.abs(view.towardCamera.y);
        if (view.isInventory()) {
            sprite(out, tile, -offset*view.towardCamera.x, y-offset*view.towardCamera.y,
                    -offset*view.towardCamera.z, w, h, angle, alpha);
        } else {
            float dx = -view.eyeX(), dy = y-view.eyeY(), dz = -view.eyeZ();
            float k = offset / Math.max(1, Mth.sqrt(dx*dx + dy*dy + dz*dz));
            sprite(out, tile, k*dx, y+k*dy, k*dz, w*(1+k), h*(1+k), angle, alpha);
        }
    }

    private static void radiance(FlowSprites out, FlowView view, float t, int frame, float c, float s,
                                 float size, float h, float fade, boolean near) {
        float pulse = .794f + .084f * Mth.cos(t * 8.6f);
        // Soft outer bloom, white center, low pool of light and a fine horizontal flare.
        backLight(out, view, HAZE, h*.57f, size*2.34f, h*1.17f, 0, fade*.589f);
        backLight(out, view, PINK, h*.61f, size*1.81f, h*1.1f, 0, fade*.594f);
        backLight(out, view, WHITE, h*.71f, size*.92f, h*.98f, 0, fade*pulse*.83f);
        backLight(out, view, WHITE, h*.92f, size*.765f, h*.59f, 0, fade*.655f);
        backLight(out, view, PINK, h*.066f, size*1.98f, h*.367f, 0, fade*.548f);
        backLight(out, view, WHITE, h*.18f, size*.44f, h*.51f, 0, fade*pulse);
        backLight(out, view, FLARE, h*.551f, size*2.72f, h*.063f, 0, fade*.711f);
        // Soft spill at the crown and shoulders, without changing the player's texture.
        float bias = size*.567f;
        float pxLight = bias*view.towardCamera.x, pzLight = bias*view.towardCamera.z;
        float pyLight = bias*view.towardCamera.y;
        sprite(out, PINK, pxLight, h*.979f+pyLight, pzLight, size*.613f, h*.283f, 0, fade*.456f);
        sprite(out, PINK, pxLight, h*.684f+pyLight, pzLight, size*.992f, h*.228f, 0, fade*.239f);
        for (int i = 0; i < (near ? 14 : 8); i++) {
            float cycle = t * (.88f + hash(i)*.57f) + .618034f*i;
            float age = fract(cycle);
            int seed = (int) cycle * 137 + i*97;
            float theta = i*2.4f + .53f*hash(seed);
            float wave = Mth.sin(Mth.PI*age);
            float radius = .39f + .185f * wave;
            float x = Mth.cos(theta)*radius, z = Mth.sin(theta)*radius;
            float y = h*(.44f + age*.63f + .145f*hash(seed+2));
            float w = size * (.264f + .143f*hash(seed+1));
            float alpha = wave*fade;
            float px = c*x - s*z, pz = s*x + c*z;
            sprite(out, VAPOR + (frame + i*7)%20, px, y, pz, w, w*1.16f,
                    theta + age*1.2f, alpha*.365f);
            sprite(out, PINK, px, y, pz, w*1.61f, w*1.84f, 0, alpha*.332f);
            if (i % 3 == 0) {
                sprite(out, BEAM, px, y, pz, w*.46f, h*.54f, -.09f*x, alpha*.233f);
            }
        }
    }

    private static void arcs(FlowSprites out, float t, int frame, float c, float s, float size,
                             float h, float fade, boolean near) {
        // Each flash opens out from one side and splits into short, tapering segments.
        // Local bearings stay fixed throughout the flash as the camera moves.
        for (int i = 0; i < (near ? 7 : 5); i++) {
            float cycle = t * (1.63f + .15f*i) + i*.354f;
            int seed = i*153 + (int) cycle*79;
            float age = fract(cycle);
            float theta = (i % 2)*Mth.PI + hash(seed+3)*2.6f - 1.3f;
            float pulse = Mth.sin(Mth.PI*age);
            float d = .547f + age*(.27f + .572f*hash(seed));
            float x = d*Mth.cos(theta), z = d*Mth.sin(theta);
            float y = (.20f + .553f * hash(seed+2) + .29f*age)*h;
            float w = (.347f + .166f * hash(seed+6)) * size;
            float len = h * (.172f + hash(seed+8)*.2f);
            float angle = (hash(seed+7) - .5f)*2.27f + .46f*age;
            float px = c*x - s*z, pz = s*x + c*z;
            float a = fade * pulse * (.68f + .31f*hash(seed+4));
            int tile = ARC + (frame + i*11) % 30;
            sprite(out, tile, px, y, pz, w, len, angle, a);
            if (near) {
                sprite(out, tile, px, y, pz, w, len, angle, a*.831f);
                sprite(out, PINK, px, y, pz, w*.91f, len, angle, a*.625f);
            }
        }
        // Short dark breaks moving across the bright upper plume.
        for (int i = 0; i < 3; i++) {
            float age = fract(t*1.19f + i/3f);
            float x = .186f*Mth.sin(t*5 + i*2.1f);
            sprite(out, VEIL+(i&1), c*x, h*(.61f+.52f*age), s*x, .79f*size,
                    .159f*h, .36f*Mth.sin(t*3+i), fade*.56f*Mth.sin(age*Mth.PI));
        }
    }

    private static void fragments(FlowSprites out, float t, float c, float s,
                                  float size, float h, float fade, boolean near) {
        // Suit silhouettes climb past the shoulders. Their changing aspect simulates a flip.
        for (int i = 0; i < (near ? 18 : 10); i++) {
            float cycle = t * (.73f + .58f*hash(i+71)) + .618034f*i;
            int seed = (int) cycle*113 + i*137;
            float age = fract(cycle);
            float bearing = TAU*hash(seed+2);
            float d = .338f + .289f*hash(seed+6) + .136f*Mth.sin(age*Mth.PI);
            float x = d*Mth.cos(bearing) + .113f*Mth.sin(t*4+i), z = d*Mth.sin(bearing);
            float px = c*x - s*z, pz = s*x + c*z;
            float y = h*(.396f + .89f*age + .256f*hash(seed+4));
            float a = fade*Mth.sin(age*Mth.PI);
            float w = size * (.056f + .039f*hash(seed+3));
            float angle = i + t*(hash(seed+11)-.5f)*5;
            float flip = .14f + .86f*Math.abs(Mth.sin(t*4.1f+i));
            int tile = (i%3 == 0 ? CHIP : SUIT) + (seed&3);
            sprite(out, tile, px, y, pz, w*flip, w, angle, a*.73f);
            if (near) {
                sprite(out, PINK, px, y, pz, w*2.11f, w*2.11f, 0, a*.49f);
                sprite(out, WHITE, px, y, pz, w*1.49f, w*1.49f, 0, a*.68f);
            }
        }
        for (int i = 0; i < (near ? 62 : 25); i++) {
            float cycle = t*(.82f+hash(43+i)*1.53f)+i*.381966f;
            int seed = (int) cycle*97 + i*419;
            float age = fract(cycle);
            float theta = hash(seed)*TAU;
            float d = .47f + hash(seed+1)*.61f + age*.54f;
            float x = Mth.cos(theta)*d, z = Mth.sin(theta)*d;
            float px = c*x-s*z, pz = s*x+c*z;
            float y = h*(.056f+1.08f*hash(seed+4)+age*.486f);
            float a = fade*Mth.sin(age*Mth.PI);
            float w = size*(.028f + .048f*hash(seed+5));
            if ((i&1)==0) {
                sprite(out, SPARK, px, y, pz, w, w, 0, a);
                if (near) sprite(out, POINT, px, y, pz, w*.316f, w*.316f, 0, a);
            } else {
                float tilt = theta+age*2;
                int tile = i%3 == 0 ? GLINT : STREAK+(seed&1);
                sprite(out, tile, px, y, pz, w*1.71f, w*.45f, tilt, a);
            }
        }
    }

    private static void sprite(FlowSprites out, int tile, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        out.draw(tile/COLUMNS, tile%COLUMNS, x, y, z, w, h, angle, alpha);
    }

    private static float fract(float x) {
        return x - (int) x;
    }

    private static float hash(int n) {
        int b = (n ^ 0x9b49) * 0x7feb352d;
        b = (b ^ b >>> 15) * 0x846ca68b;
        return ((b ^ b >>> 16) >>> 8) * 0x1.0p-24f;
    }
}
