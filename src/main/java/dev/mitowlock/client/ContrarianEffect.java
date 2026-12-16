package dev.mitowlock.client;

/** Rear plumes, cyan currents on the body and gold sparks breaking away from them. */
final class ContrarianEffect {
    private static final int CYAN = 0;
    private static final int GOLD = 1;
    private static final int FLAME = 2;
    private static final int ARC = 3;
    static final int LAST_COLOR_ROW = ARC;
    private static final float TAU = (float) (2 * Math.PI);

    // One side of the outline, from the inside of the foot up to the temple.
    // The first seven points preserve the silhouette at reduced detail.
    private static final float[] X = {0.12f, 0.27f, 0.285f, 0.49f, 0.51f, 0.35f, 0.19f,
            0.255f, 0.405f, 0.52f, 0.12f, 0.07f};
    private static final float[] Y = {0.036f, 0.103f, 0.33f, 0.46f, 0.66f, 0.77f, 0.84f,
            0.23f, 0.39f, 0.56f, 0.69f, 0.27f};

    private ContrarianEffect() {
    }

    static void draw(FlowSprites out, float elapsed, int id, float rx, float rz,
                     float height, float fade, boolean nearby, boolean firstPerson) {
        float time = elapsed * 0.05f + (id & 63) * 0.137f;
        float size = Math.min(1, height / 1.8f);
        fire(out, time, rx, rz, height, size, fade, nearby);
        for (int side = -1; side <= 1; side += 2) {
            outline(out, time, rx, rz, height, size, fade, nearby, side, firstPerson);
            sparks(out, time, rx, rz, height, size, fade, nearby, side, firstPerson);
        }
    }

    private static void fire(FlowSprites out, float time, float rx, float rz, float h,
                             float size, float fade, boolean nearby) {
        // Short-lived plumes rise in groups, separate at the tips and collapse.
        for (int i = 0; i < (nearby ? 8 : 4); i++) {
            float life = fract(time * (0.79f + (i % 3) * 0.032f) + 0.382f * i);
            float wave = 0.5f + 0.5f * sin(TAU * (time * 0.49f + i * 0.047f));
            float peak = 0.68f + 0.35f * wave;
            float x = (i % 2 == 0 ? 1 : -1) * (0.10f + 0.38f * fract(i * 0.713f));
            float y = 0.07f + (life * 1.79f - life * life * 0.79f) * peak;
            float alpha = fade * envelope(life) * (0.87f + 0.13f * wave);
            float width = size * (0.39f - 0.09f * life);
            float rise = h * (0.263f + 0.086f * wave) * (1 - 0.42f * life);
            sprite(out, FLAME, ((int) (time * 12) + 3 * i) & 7, rx, rz,
                    size * (x + 0.045f * sin(life * TAU + i)), h * y, -0.31f,
                    width, rise, 0.20f * sin(i + life * 4), alpha, 0.89f);
        }
    }

    private static void outline(FlowSprites out, float time, float rx, float rz, float h,
                                float size, float fade, boolean nearby, int side, boolean firstPerson) {
        for (int i = 0; i < (nearby ? X.length : 7); i++) {
            float phase = i * 2.4f + side * 1.9f;
            float wave = TAU * time * (0.88f + 0.11f * (i % 4)) + phase;
            float drift = sin(wave);
            float x = (X[i] + 0.055f * drift) * side;
            float y = Y[i] + 0.041f * sin(wave * 0.75f + phase);
            float radius = (nearby ? 0.295f : 0.38f) + 0.049f * sin(wave - 1.12f);
            float strength = 0.83f + 0.17f * sin(phase + time * 7.2f);
            int frame = ((int) (time * 16) + i * 3 + 2 * side) & 7;
            // Keep the broad flames behind the head. Bring the inner ripples
            // across the shins, sleeves and chest at staggered heights.
            boolean front = !firstPerson && (i == 0 || i == 3 || i == 4 || i == 7 || i >= 10);
            if (front) {
                x = x * 0.70f + 0.066f * sin(wave * 0.61f);
                if (i == 10) y -= side > 0 ? 0.15f : 0.05f;
                radius *= i >= 10 ? 0.82f : 0.94f;
                strength *= i >= 10 ? 0.56f : 0.81f;
            }
            float depth = front ? 0.31f + 0.046f * drift : -0.17f;
            sprite(out, CYAN, frame, rx, rz, x * size, y * h, depth, radius * size,
                    radius * size * 1.09f, phase + drift * 0.72f, fade * strength, front ? 0.50f : 0.34f);
        }
    }

    private static void sparks(FlowSprites out, float time, float rx, float rz, float h,
                               float size, float fade, boolean nearby, int side, boolean firstPerson) {
        // Yellow clusters appear in different places, leaving small flecks as they detach.
        for (int i = 0; i < (nearby ? 6 : 3); i++) {
            float cycle = time * (1.22f + 0.11f * i) + i * 0.61f + side * (0.18f + i * 0.071f);
            float life = fract(cycle);
            int seed = (int) Math.floor(cycle) * (side > 0 ? 1 : 2) + 17 * i + 2 * side;
            boolean front = !firstPerson && i % 2 == 0;
            int anchor = Math.floorMod(seed * 3, front ? 5 : 7);
            float x = X[anchor] + 0.042f + 0.157f * life;
            float y = Y[anchor] + (life - 0.54f) * 0.16f;
            float r = size * (0.158f + 0.048f * sin(life * 3.14f));
            int frame = (seed + (int) (life * 9)) & 7;
            float angle = side * (seed % 6 + life * 1.94f);
            if (front) {
                x *= 0.36f + 0.49f * life;
                r *= 0.80f;
            }
            sprite(out, GOLD, frame, rx, rz, side * x * size, y * h, front ? 0.38f : -0.08f,
                    r, r, angle, fade * envelope(life), 0.75f);
            if (nearby && life > 0.38f) {
                float tail = (life - 0.38f) / 0.62f;
                float fleck = size * (0.10f - 0.048f * tail);
                sprite(out, GOLD, (frame + 4) & 7, rx, rz, side * (x + 0.11f * tail) * size,
                        y * h + 0.08f * tail * size, front ? 0.39f : -0.06f, fleck, fleck, -angle,
                        fade * envelope(tail), 0.34f);
            }
        }
        if (!nearby) {
            return;
        }
        // A narrow crescent opens out of the edge of a cluster, then breaks apart.
        for (int i = 0; i < 4; i++) {
            float cycle = time * (1.05f + i * 0.09f) + 0.37f * i + 0.19f * side;
            float life = fract(cycle) * 1.76f;
            if (life >= 1) {
                continue;
            }
            int seed = (int) Math.floor(cycle) + i * 5 + side * (1 + i);
            int anchor = Math.floorMod(seed * 3, 7);
            int frame = (int) (life * 4) + (((seed + i) & 1) == 0 ? 0 : 4);
            float x = X[anchor] + 0.073f + life * 0.12f;
            float y = Y[anchor] + (life - 0.5f) * 0.122f;
            float angle = (side > 0 ? TAU * 0.5f : 0) + 1.09f * sin(seed * 1.78f) + life * side * 0.38f;
            float w = (0.28f + life * 0.18f) * size;
            sprite(out, ARC, frame, rx, rz, side * x * size, y * h, -0.04f,
                    w, w * 0.47f, angle, fade * envelope(life), 1);
        }
    }

    private static void sprite(FlowSprites out, int row, int frame, float rx, float rz,
                               float offset, float y, float depth, float w, float h, float angle,
                               float alpha, float glow) {
        if (alpha < 0.018f) {
            return;
        }
        float x = rx * offset - rz * depth;
        float z = rz * offset + rx * depth;
        out.draw(row, frame, x, y, z, w, h, angle, alpha);
        out.draw(row + 4, frame, x, y, z, w, h, angle, alpha * glow);
    }

    private static float fract(float v) {
        return v - (float) Math.floor(v);
    }

    private static float envelope(float v) {
        return Math.min(1, Math.min(5 * v, 3.6f * (1 - v)));
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }
}
