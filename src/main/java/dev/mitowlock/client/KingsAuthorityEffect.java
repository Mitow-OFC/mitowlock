package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Black-edged scarlet fire, branching discharges and short white-hot flashes. */
final class KingsAuthorityEffect {
    static final int COLUMNS = 16;
    static final int LAST_COLOR_ROW = 14;
    private static final int TORSO = 128, FIRE = 192, BOLT = 224, LIGHT = 240;

    private KingsAuthorityEffect() {}

    static <T extends FlowSprites & SnakeWrap.Sink> void draw(T out, FlowView view, float ticks,
            int id, float yaw, float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .127f;
        int frame = Mth.floor(t * 30);
        float size = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw), s = Mth.sin(yaw);
        float facing = Math.min(1, Math.abs(c * view.right.x + s * view.right.z));
        // Each shoulder has its own discharge cycle. Their separation drops in profile.
        edges(out, view.right.x, view.right.z, facing, frame, size, height, fade);
        for (int side = -1; side <= 1; side += 2) {
            float z = side * .242f * size;
            sprite(out, TORSO + ((frame + (side > 0 ? 0 : 31)) & 63),
                    -s*z, height*.534f, c*z, size*.423f, height*.316f,
                    .095f*Mth.sin(t*6 + side), fade * (.13f + .81f*facing*facing));
        }
        flames(out, view, t, frame, c, s, size, height, fade, near);
        flashes(out, view, t, frame, c, s, size, height, fade, near);
    }

    // The two halves share a seam at mid-height. Narrowing the roots leaves the shoes visible.
    private static void edges(SnakeWrap.Sink out, float rx, float rz, float facing,
                              int frame, float size, float h, float fade) {
        for (int side = -1; side <= 1; side += 2) {
            int tile = (frame + (side > 0 ? 0 : 27)) & 63;
            float base = .036f + .084f*facing;
            float middle = .121f + .185f*facing;
            float top = .014f + .121f*facing;
            float width = 1.045f;
            float dx = rx * size * side, dz = rz * size * side;
            half(out, tile, dx, dz, middle, top, width, h*.603f, h*1.205f, fade);
            half(out, tile + 64, dx, dz, base, middle, width, h*.001f, h*.603f, fade);
        }
    }

    private static void half(SnakeWrap.Sink out, int tile, float dx, float dz, float start,
                             float end, float width, float low, float high, float alpha) {
        int row = tile / COLUMNS, column = tile % COLUMNS;
        out.stripVertex(row, column, dx*start, low, dz*start, 0, 1, alpha);
        out.stripVertex(row, column, dx*(start+width), low, dz*(start+width), 1, 1, alpha);
        out.stripVertex(row, column, dx*(end+width), high, dz*(end+width), 1, 0, alpha);
        out.stripVertex(row, column, dx*end, high, dz*end, 0, 0, alpha);
    }

    private static void flames(FlowSprites out, FlowView view, float t, int frame, float c, float s, float size,
                               float h, float fade, boolean near) {
        // Stagger the roots at the shoulders, ribs and calves in local space.
        for (int i = 0; i < (near ? 32 : 18); i++) {
            float f = t * (1.04f + rand(i+71)*.83f) + i*.618034f;
            float u = f - Mth.floor(f);
            int seed = Mth.floor(f)*107 + i*311;
            float wave = Mth.sin(Mth.PI*u);
            float side = (i & 1) == 0 ? 1 : -1;
            int zone = (i / 2) % 3;
            float y = switch (zone) {
                case 0 -> .062f + .196f*u + .105f*rand(seed+5);
                case 1 -> .328f + .232f*u + .146f*rand(seed+5);
                default -> .684f + .181f*u + .127f*rand(seed+5);
            };
            float reach = zone == 0 ? .227f : zone == 1 ? .493f : .445f;
            float x = side * (reach + .115f*wave - (zone == 2 ? .243f*u : .047f*u)
                    + .118f*(rand(seed+4)-.5f));
            float z = (rand(seed+9) - .5f) * (zone == 2 ? .46f : .59f);
            float px = (c*x - s*z)*size, pz = (s*x + c*z)*size;
            float w = (.14f + .118f*rand(seed+7)) * size * (.67f + .47f*wave);
            float angle = side * (u*1.65f + rand(seed+24)*1.34f - 1.8f);
            int tile = FIRE + ((frame + i*13) & 31);
            float strength = fade*wave;
            float across = Math.abs(view.right.x*px + view.right.z*pz);
            strength *= .27f + .73f * Mth.clamp((across/size-.09f)*4.6f, 0, 1);
            sprite(out, tile, px, h*y, pz, side*w, w*1.38f, angle, strength);
            if (near && (i%3)==0) {
                sprite(out, 248, px, h*y, pz, w*1.56f, w*1.61f, 0, .27f*fade*wave);
            }
        }
    }

    private static void flashes(FlowSprites out, FlowView view, float t, int frame, float c, float s,
                                float size, float h, float fade, boolean near) {
        // Short, narrow flares detach from the shoulders in the brightest bursts.
        float phase = t * 1.73f;
        int burst = Mth.floor(phase);
        float life = phase - burst;
        if (life < .29f) {
            float side = (burst & 1) == 0 ? 1 : -1;
            float x = side * (.43f + life*1.21f), z = (rand(burst+41)-.5f)*.82f;
            float py = h*(.25f + .63f*rand(burst+26) + life*.31f);
            float tilt = side*(rand(burst+31)-.5f)*1.37f;
            float power = fade*Mth.sin(life*Mth.PI/.29f);
            float span = size*(.36f + .48f*rand(burst+27));
            sprite(out, 252 + (burst & 3), (c*x-s*z)*size, py, (s*x+c*z)*size,
                    span, size*.079f, tilt, power);
        }
        for (int i = 0; i < (near ? 15 : 8); i++) {
            float f = t * (2.08f + rand(i+3)*1.35f) + i*.618034f;
            float u = f - Mth.floor(f);
            if (u > .76f) continue;
            int seed = i*197 + Mth.floor(f)*97;
            float pulse = Mth.sin(u * (Mth.PI/.76f));
            float side = (i & 1) == 0 ? -1 : 1;
            float y = .06f + .825f * rand(seed+3) + .148f*u;
            float x = side * (.345f + .224f*rand(seed+7) + .232f*u - (y<.33f?.132f:0));
            float z = ((seed & 1) == 0 ? -1 : 1) * (.198f + .223f*rand(seed+4));
            float px = (c*x - s*z)*size, pz = (s*x + c*z)*size;
            boolean hot = i < 4;
            float angle = side*((rand(seed+1)-.5f)*2.74f + .44f*u);
            float w = size * (.136f + .264f*rand(seed+6)) * (.72f + .54f*pulse);
            float len = w * (hot ? .52f + .56f*rand(seed+8) : .81f + .47f*rand(seed+8));
            int step = hot ? (seed + frame/4) & 7 : (seed + frame/7) & 7;
            float a = fade * Math.min(1, pulse*1.5f);
            float across = Math.abs(view.right.x*px + view.right.z*pz);
            a *= .24f + .76f*Mth.clamp((across/size - .076f)*4.2f, 0, 1);
            sprite(out, BOLT + step + (hot ? 0 : 8), px, h*y, pz, w, len, angle, a);
            if (hot) {
                sprite(out, LIGHT + step, px, h*y, pz, w, len, angle, a*.87f);
                sprite(out, 249, px, h*y, pz, w*1.72f, len*2.36f, angle, a*.65f);
            }
            if (!near || i%5 != 0) continue;
            for (int j=0;j<4;j++) {
                float v = (u + j*.077f);
                float r = side * size * (.036f + .073f*j + .211f*v);
                float lift = (rand(seed+11+j)-.5f)*v*.82f;
                float d = size*(.009f + .022f*rand(seed+j));
                float sx = px + c*r, sy = h*y + lift, sz = pz + s*r;
                sprite(out, 250, sx, sy, sz, d, d*.65f, angle, a);
                sprite(out, 248, sx, sy, sz, d*3.1f, d*2.65f, 0, a*.87f);
            }
        }
    }

    private static float rand(int seed) {
        int x = seed * 0x45d9f3b;
        x = (x ^ (x >>> 16)) * 0x45d9f3b;
        return (x >>> 8) * 0x1.0p-24f;
    }

    private static void sprite(FlowSprites out, int tile, float x, float y, float z, float w,
                               float h, float angle, float alpha) {
        out.draw(tile / COLUMNS, tile % COLUMNS, x, y, z, w, h, angle, alpha);
    }
}
