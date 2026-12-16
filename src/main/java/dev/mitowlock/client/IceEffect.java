package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Ice uses independent 2D flame cycles, bands of snow and short tapered sweeps. */
final class IceEffect {
    static final int COLUMNS = 12;
    static final int LAST_COLOR_ROW = -1;
    private static final float TAU = Mth.PI * 2;
    private static final int HOOK = 24, FORK = 48, SPIRE = 72, CREST = 96, SLIVER = 120;
    private static final int FLAKE = 0, STAR = 2, DOT = 3, SHARD = 4, LIGHT = 6, HALO = 7, BAND = 8;

    private IceEffect() {}

    static <T extends FlowSprites & SnakeWrap.Sink> void draw(T out, FlowView view, float ticks,
                                                              int id, float yaw, float height,
                                                              float fade, boolean near) {
        float time = ticks * .05f + (id & 63) * .151f;
        float size = Math.min(1, height / 1.8f);
        float c = size * Mth.cos(yaw), s = size * Mth.sin(yaw);
        flames(out, view, time, c, s, size, height, fade, near);
        sweep(out, view, time, c, s, size, height, fade, near);
        snow(out, time, c, s, size, height, fade, near);
        glints(out, time, c, s, size, height, fade, near);
    }

    private static void flames(FlowSprites out, FlowView view, float t, float c, float s, float scale,
                               float h, float alpha, boolean near) {
        int frame = (int) (t * 30);
        for (int side = -1; side <= 1; side += 2) {
            // The soft blue envelope has an uneven outer edge and hugs the hips.
            for (int i = 0; i < 3; i++) {
                float a = t * 4.8f + i * 1.57f + side * 2;
                float x = side * (.323f + .085f * Mth.sin(a));
                float z = (i - 1) * .264f;
                float y = h * (.375f + i * .144f + .039f * Mth.cos(a));
                behind(out, view, (frame + i * 7 + 4 * side + 24) % 24,
                        c*x - s*z, y, s*x + c*z, side * .58f * scale,
                        h * .395f, .19f * side, alpha * .49f);
            }
            // Faint inner wisps wash across the clothes between the white pulses.
            float drift = fract(t * 1.32f + .24f * side + 1);
            float lateral = side * (.264f + .126f * Mth.cos(t * 5));
            float depth = side * .37f;
            sprite(out, (frame + 12 + side * 6) % 24, c*lateral - s*depth,
                    h * (.167f + drift * .791f), s*lateral + c*depth,
                    side * .49f * scale, h * .342f, side * .49f,
                    alpha * .34f * Mth.sin(drift * Mth.PI));
            for (int i = 0; i < (near ? 4 : 3); i++) {
                float cycle = t * (1.13f + .079f * i) + side * .153f + i * .25f + 1;
                float age = fract(cycle);
                float wave = t * 6 + side + i * 2.92f;
                float x = side * (.428f + .114f * Mth.sin(age * Mth.PI) - .178f * age
                        + .095f * Mth.sin(wave));
                float z = (i % 2 == 0 ? -.278f : .278f) + .096f * Mth.cos(wave * .71f);
                float y = h * (.218f + .859f * age);
                float w = (.359f + .081f * Mth.cos(wave)) * scale;
                float a = alpha * Mth.sin(age * Mth.PI);
                float px = c*x - s*z, pz = s*x + c*z;
                int tile = ((i & 1) == 0 ? HOOK : FORK) + (frame + i * 5 + 6 + side * 4) % 24;
                behind(out, view, tile, px, y, pz, side * w, (.233f + .09f * age) * h,
                        side * (.48f - .85f * age) + .34f * Mth.cos(wave), a);
                behind(out, view, 11*COLUMNS + LIGHT, px, y, pz, w * 1.48f, .298f * h, 0, a * .79f);
            }
        }
        // Long tongues pass up the front in bursts, leaving the face clear between pulses.
        for (int i = 0; i < 3; i++) {
            float cycle = t * (i == 0 ? 1.72f : i == 1 ? 1.36f : 1.18f) + .337f * i;
            float age = fract(cycle);
            float phase = (int) cycle * 2.4f + i * 3;
            float x = .221f * Mth.sin(phase + 2.6f * age) + (i == 1 ? .126f : -.073f);
            float z = i == 0 ? .392f : i == 1 ? -.373f : .016f;
            float y = h * (.386f + .885f * age + (i == 2 ? .175f : 0));
            float px = c*x - s*z, pz = s*x + c*z;
            float opacity = alpha * envelope(age, .184f, i == 2 ? .57f : .66f) * (i == 1 ? .76f : 1);
            float w = scale * (.389f - .105f * age);
            int f = (frame + 11 * i) % 24;
            float angle = .355f * Mth.cos(phase + 3.2f * age);
            int tile = i == 1 ? HOOK : i == 2 ? FORK : SPIRE;
            float length = h * (.354f + age * .099f);
            if (i == 0) {
                sprite(out, tile + f, px, y, pz, w, length, angle, opacity);
            } else {
                behind(out, view, tile + f, px, y, pz, w, length, angle, opacity);
            }
            out.draw(11, LIGHT, px, y, pz, w * 1.37f, h * .43f, angle, opacity * .46f);
            if (near && i != 1) {
                sprite(out, SLIVER + f % 12, px + .52f * w * c, y + .136f * h, pz + .52f * w * s,
                        -w * .67f, h * .31f, angle - .18f, opacity * .72f);
            }
            if (i == 0) {
                float crest = fract(cycle + .235f);
                sprite(out, CREST + f, px, h * (.339f + .617f * crest), pz,
                        scale * .572f, h * .173f, .37f * Mth.sin(t * 8 + i),
                        alpha * .87f * Mth.sin(crest * Mth.PI));
            }
        }
    }

    // Preserve each sprite's projected position while placing the outer fire behind
    // the skin. A card intersecting a turning arm would otherwise have a hard seam.
    private static void behind(FlowSprites out, FlowView view, int tile, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        float bias = Math.max(0, view.towardCamera.dot(x, 0, z) + .24f);
        if (view.isInventory()) {
            x -= bias * view.towardCamera.x;
            y -= bias * view.towardCamera.y;
            z -= bias * view.towardCamera.z;
        } else {
            float dx = x - view.eyeX(), dy = y - view.eyeY(), dz = z - view.eyeZ();
            float k = bias / Math.max(.9f, Mth.sqrt(dx*dx + dy*dy + dz*dz));
            x += dx*k;
            y += dy*k;
            z += dz*k;
            w *= 1+k;
            h *= 1+k;
        }
        sprite(out, tile, x, y, z, w, h, angle, alpha);
    }

    private static void snow(FlowSprites out, float t, float c, float s, float scale,
                             float h, float fade, boolean near) {
        // Packets follow oblique arcs. The densest trail passes the wearer's left shoulder.
        for (int group = 0; group < (near ? 4 : 3); group++) {
            float cycle = t * (.81f + .089f * group) + .298f * group;
            float age = fract(cycle);
            int seed = (int) cycle * 73 + group * 31;
            float side = group == 2 ? -1 : 1;
            float angle = -1.26f + age * 2.89f;
            float bearing = 1.06f * Mth.sin(seed + age * 2.55f);
            float strength = fade * envelope(age, .13f, .81f);
            int count = group == 0 ? 8 : group == 3 ? 4 : 6;
            for (int j = 0; j < count; j++) {
                int k = seed + j * 113;
                float phase = angle + (j - count * .5f) * .143f + .118f * Mth.cos(j * 3 + t * 7);
                float radius = .842f + .259f * hash(k + 5);
                float turn = bearing + (hash(k + 8) - .5f) * .69f;
                float x = side * radius * (.16f + .88f * Mth.cos(phase) * Mth.cos(turn));
                float y = h * (.574f + .499f * Mth.sin(phase) + .066f * (hash(k) - .5f));
                float z = radius * Mth.cos(phase) * Mth.sin(turn);
                float spin = t * 3.5f + j * .43f + seed;
                float thin = .136f + .864f * Math.abs(Mth.cos(spin));
                float r = (.076f + .102f * hash(k + 4)) * scale;
                float rot = t * (hash(k + 3) - .42f) * 3 + k;
                float px = c*x - s*z, pz = s*x + c*z;
                out.draw(11, FLAKE, px, y, pz, r, r * thin, rot, strength);
                if (near) out.draw(11, HALO, px, y, pz, r * 1.65f, r * 1.65f, 0, strength * .47f);
            }
        }
    }

    private static void glints(FlowSprites out, float t, float c, float s, float scale,
                               float h, float fade, boolean near) {
        for (int i = 0; i < (near ? 34 : 16); i++) {
            float cycle = t * (1.24f + .79f * hash(i)) + .618034f * i;
            float age = fract(cycle);
            int k = (int) cycle * 133 + i * 67;
            float a = TAU * hash(k);
            float d = .17f + .65f * hash(k + 5) + .18f * age;
            float x = d * Mth.cos(a), z = d * Mth.sin(a);
            boolean high = i % 4 == 3;
            float y = h * (high ? .59f + .385f * hash(k + 4) + age * .335f
                    : .011f + .292f * hash(k + 2) + age * .127f);
            float pulse = Mth.sin(age * Mth.PI);
            int tile = high ? SHARD + (k & 1) : i % 5 == 0 ? STAR : i % 6 == 0 ? FLAKE + 1 : DOT;
            float r = scale * (.033f + hash(k + 11) * .093f) * (.54f + .57f * pulse);
            float px = c*x - s*z, pz = s*x + c*z;
            out.draw(11, tile, px, y, pz, high ? .47f*r : r, high ? 1.47f*r : r,
                    high ? .48f * Mth.sin(k) : 0, fade * pulse);
            if (tile == FLAKE + 1 || tile == STAR) {
                out.draw(11, LIGHT, px, y, pz, r*1.51f, r*1.51f, 0, fade * pulse * .65f);
            }
        }
    }

    private static void sweep(SnakeWrap.Sink out, FlowView view, float t, float c, float s, float size,
                              float h, float fade, boolean near) {
        // A flat tapered brush stroke on a tilted orbit. Each segment keeps
        // its own depth, so the far half passes behind the skin.
        float cycle = t * 1.72f + .23f;
        int index = (int) cycle;
        float age = fract(cycle);
        float opacity = envelope(age, .16f, .69f) * fade;
        float tilt = .13f + 1.25f * hash(index + 3);
        float direction = index % 2 == 0 ? 1 : -1;
        float ct = Mth.cos(tilt), st = Mth.sin(tilt);
        float radius = .78f + .52f * hash(index + 9);
        int steps = near ? 36 : 16;
        float lastX = 0, lastY = 0, lastZ = 0, lastA = 0;
        float prevDx = 0, prevDy = 0, prevDz = 0;
        for (int j = 0; j <= steps; j++) {
            float u = j / (float) steps;
            float theta = direction * (age * TAU + 3.39f * u) + index * 2.4f;
            float x = radius * Mth.cos(theta);
            float z = radius * Mth.sin(theta);
            float px = c*x - s*z*ct, pz = s*x + c*z*ct;
            float py = h * (.41f + .22f * age) + z * st * size;
            float w = .178f * size * Mth.sin(u * Mth.PI) * (.52f + .65f*u);
            float a = opacity * Math.min(1, Math.min(u*3, (1-u)*12));
            // Keep the brush perpendicular to the projected path, even in profile.
            float tx = -c*z - s*x*ct, ty = x*st*size, tz = -s*z + c*x*ct;
            if (!view.isInventory()) {
                float vx = px - view.eyeX(), vy = py - view.eyeY(), vz = pz - view.eyeZ();
                float depth = Math.max(.15f, -view.towardCamera.dot(vx, vy, vz));
                float slope = view.towardCamera.dot(tx, ty, tz) / depth;
                tx += vx*slope;
                ty += vy*slope;
                tz += vz*slope;
            }
            float along = view.right.dot(tx, ty, tz), up = view.up.dot(tx, ty, tz);
            float speed2 = along*along + up*up;
            // Taper smoothly where the orbit turns back on itself.
            float r = w / Mth.sqrt(speed2 + .17f);
            a *= Math.min(1, speed2 * 4.5f);
            float dx = r * (view.up.x*along - view.right.x*up);
            float dy = r * (view.up.y*along - view.right.y*up);
            float dz = r * (view.up.z*along - view.right.z*up);
            if (j > 0) {
                out.stripVertex(11, BAND, lastX+prevDx, lastY+prevDy, lastZ+prevDz, .5f, 0, lastA);
                out.stripVertex(11, BAND, px+dx, py+dy, pz+dz, .5f, 0, a);
                out.stripVertex(11, BAND, px-dx, py-dy, pz-dz, .5f, 1, a);
                out.stripVertex(11, BAND, lastX-prevDx, lastY-prevDy, lastZ-prevDz, .5f, 1, lastA);
            }
            lastX = px; lastY = py; lastZ = pz; lastA = a;
            prevDx = dx; prevDy = dy; prevDz = dz;
        }
    }

    private static float envelope(float age, float in, float tail) {
        return Math.min(1, Math.min(age / in, (1 - age) / (1 - tail)));
    }

    private static float fract(float t) {
        return t - (int) t;
    }

    private static void sprite(FlowSprites out, int frame, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        out.draw(frame / COLUMNS, frame % COLUMNS, x, y, z, w, h, angle, alpha);
    }

    private static float hash(int n) {
        int bits = (n ^ 0x9b49) * 0x45d9f3b;
        bits = (bits ^ bits >>> 16) * 0x45d9f3b;
        return (bits >>> 8) * 0x1.0p-24f;
    }
}
