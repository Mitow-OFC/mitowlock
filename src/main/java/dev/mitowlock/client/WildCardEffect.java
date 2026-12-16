package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Six burning, horizontal cards share a partial orbit. All fire is animated on 2D quads. */
final class WildCardEffect {
    private static final int INK = 4, FIRE = 5, DETAIL = 6, LIGHT = 7;
    static final int LAST_COLOR_ROW = DETAIL;
    private static final float TAU = Mth.TWO_PI;
    // Angular gaps measured between consecutive crossings of the chest.
    private static final float[] OFFSETS = {0, 0.563f, 1.022f, 1.424f, 1.845f, 2.394f};
    private static final float TURN_FRAMES = 271f / 11f;

    private WildCardEffect() {
    }

    static void draw(FlowSpriteBatch out, FlowView view, float ticks, int id, float yaw, float height,
                     float fade, boolean nearby, boolean ownView) {
        float frame = ticks * 1.5f + (id & 63) * 4.3f;
        float scale = Math.min(1, height / 1.8f);
        float time = frame / 30;
        // In local third person, orbiting the camera used to cancel the rotation on screen.
        // Keep the rate constant in that view, independent of attack swing and body yaw.
        float phase = orbitPhase(ticks, id, ownView ? (float) Math.atan2(-view.right.z, view.right.x) : 0);
        boolean first = view.isFirstPerson();
        mantle(out, view, time, yaw, height, scale, fade, nearby, first);
        for (int i = 0; i < OFFSETS.length; i++) {
            float angle = phase + OFFSETS[i];
            float sin = Mth.sin(angle), cos = Mth.cos(angle);
            float radius = 1.226f * scale;
            float x = sin * radius, z = cos * radius, y = 0.568f * height;
            float power = fade;
            if (first) {
                // Only the forward arc belongs in the wearer's field of view.
                float forward = -view.towardCamera.dot(x, y - 0.9f * height, z);
                if (forward <= 0.06f) continue;
                power *= 0.79f * Mth.clamp((forward - 0.06f) * 2.5f, 0, 1);
            }
            burningCard(out, view, frame, i, x, y, z, sin, cos, scale, power, nearby);
        }
        sparks(out, view, time, height, scale, fade, nearby, first);
    }

    static float orbitPhase(float ticks, int id, float viewAngle) {
        double frames = ticks * 1.5 + (id & 63) * 4.3;
        return viewAngle - (float) (TAU * (frames % TURN_FRAMES) / TURN_FRAMES);
    }

    private static void burningCard(FlowSpriteBatch out, FlowView view, float frame, int i, float x,
                                    float y, float z, float sin, float cos, float scale, float fade,
                                    boolean nearby) {
        int sample = (int) frame + i * 13;
        int row = (sample >> 3) & 3;
        float pulse = Mth.sin(frame * 0.53f + i * 2.7f);
        float size = (0.343f + 0.019f * pulse) * scale;
        float twist = 0.30f * Mth.sin(frame * 0.31f + i);
        // A little soot and a trail of hot fragments fall away from the core.
        if (nearby) {
            float back = 0.115f * scale;
            out.draw(INK, (sample >> 2) & 7, x + back * cos - view.towardCamera.x * back, y,
                    z - back * sin - view.towardCamera.z * back, size, size * 0.81f,
                    twist - 0.4f, fade * 0.92f);
            for (int k = 0; k < 5; k++) {
                float cycle = frame / (5.8f + k * 0.67f) + k * 0.382f + 0.173f * i;
                float life = cycle - (int) cycle;
                int seed = i * 113 + k * 853 + (int) cycle * 41;
                float dir = TAU * random(seed + 2);
                float travel = (0.083f + 0.205f * life) * scale;
                float dx = Mth.cos(dir) * travel, dy = Mth.sin(dir) * travel;
                float r = (0.022f + 0.028f * random(seed + 36)) * scale * (1 - 0.60f * life);
                float alpha = fade * envelope(life);
                float drag = life * life * scale * 0.087f;
                float px = x + view.right.x * dx + cos * drag;
                float pz = z + view.right.z * dx - sin * drag;
                out.draw(DETAIL, 1 + k % 3, px, y + dy, pz, r, r * 2.2f,
                        dir - TAU * 0.25f, alpha);
            }
        }
        out.draw(row, sample & 7, x, y, z, size, size, twist, fade);
        out.draw(LIGHT, 0, x, y, z, size * 1.26f, size * 1.22f, twist, fade * 0.64f);
        card(out, view, x, y, z, sin, cos, scale, fade);
    }

    private static void card(FlowSpriteBatch out, FlowView view, float x, float y, float z,
                             float sin, float cos, float scale, float fade) {
        // The short edge is tangent to the orbit. Keep this surface nearer
        // than its own flame sheet without bypassing terrain or player depth.
        float near = 0.072f * scale;
        x += view.towardCamera.x * near;
        y += view.towardCamera.y * near;
        z += view.towardCamera.z * near;
        float ax = cos * 0.084f * scale, az = -sin * 0.084f * scale;
        float bx = sin * 0.131f * scale, bz = cos * 0.131f * scale;
        out.stripVertex(DETAIL, 0, x - ax - bx, y, z - az - bz, 0, 0, fade);
        out.stripVertex(DETAIL, 0, x + ax - bx, y, z + az - bz, 1, 0, fade);
        out.stripVertex(DETAIL, 0, x + ax + bx, y, z + az + bz, 1, 1, fade);
        out.stripVertex(DETAIL, 0, x - ax + bx, y, z - az + bz, 0, 1, fade);
    }

    private static void mantle(FlowSpriteBatch out, FlowView view, float time, float yaw, float h, float scale,
                               float fade, boolean nearby, boolean first) {
        if (first) return;
        float front = Math.abs(view.right.x * Mth.cos(yaw) + view.right.z * Mth.sin(yaw));
        for (int i = 0; i < (nearby ? 18 : 10); i++) {
            float cycle = time * (1.24f + (i % 4) * 0.23f) + i * 0.618f;
            float life = cycle - (int) cycle;
            int key = i * 521 + (int) cycle * 31;
            float side = (i & 1) == 0 ? -1 : 1;
            float level = 0.12f + random(key + 9) * 0.69f + 0.16f * life;
            float span = level > 0.76f ? 0.222f : level > 0.39f ? 0.151f + 0.302f * front : 0.142f + 0.06f * front;
            float across = side * (span + 0.09f * (random(key + 29) - 0.4f)) * scale;
            float x = view.right.x * across - view.towardCamera.x * 0.25f;
            float z = view.right.z * across - view.towardCamera.z * 0.25f;
            float y = level * h;
            float size = scale * (0.157f + 0.149f * random(key + 11));
            float angle = side * (life * 1.88f + 2.6f * random(key + 7));
            float alpha = fade * envelope(life);
            out.draw(INK, key & 7, x, y, z, size * 1.32f, size * 1.24f, angle, alpha);
            if (random(key + 14) > 0.23f) {
                out.draw(i % 3 == 0 ? FIRE : (key >> 3) & 3, (key + (int) (life * 8)) & 7, x + view.towardCamera.x * 0.07f, y,
                        z + view.towardCamera.z * 0.07f, size, size * 1.22f, angle, alpha);
                out.draw(LIGHT, 0, x, y, z, size, size, angle, alpha * 0.64f);
            }
        }
    }

    private static void sparks(FlowSpriteBatch out, FlowView view, float time, float h, float scale,
                               float fade, boolean nearby, boolean first) {
        int count = first ? 18 : nearby ? 53 : 18;
        for (int i = 0; i < count; i++) {
            float cycle = time * (1.08f + (i % 7) * 0.12f) + 0.75488f * i;
            float life = cycle - (int) cycle;
            int key = i * 223 + (int) cycle * 373;
            float level = (first ? 0.60f : 0.06f) + (first ? 0.21f : 0.62f) * random(key)
                    + 0.14f * life;
            float span = (first ? 0.53f : level < 0.37f ? 0.27f : 0.53f) * scale;
            float across = (2 * random(key + 79) - 1) * span + 0.043f * Mth.sin(5 * life + i);
            float depth = first ? 0.04f : 0.19f + random(key + 56) * 0.19f;
            float radius = scale * (0.006f + 0.014f * random(key + 16));
            float alpha = fade * envelope(life);
            out.draw(LIGHT, 2, view.right.x * across + view.towardCamera.x * depth, level * h,
                    view.right.z * across + view.towardCamera.z * depth, radius, radius, 0, alpha);
        }
    }

    private static float random(int x) {
        x = (x ^ (x >>> 16)) * 0x7feb352d;
        x = (x ^ (x >>> 15)) * 0x846ca68b;
        return ((x ^ (x >>> 16)) >>> 8) * 0x1.0p-24f;
    }

    private static float envelope(float life) {
        return Math.min(1, Math.min(life * 6, (1 - life) * 4));
    }
}
