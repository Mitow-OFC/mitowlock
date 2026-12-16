package dev.mitowlock.client;

final class DestructiveImpulsesAura {
    private static final int DETAILS = 0;
    private static final int DISCHARGE = 1;
    private static final int CURRENT = 2;
    private static final int SPLASH = 3;
    static final int LAST_COLOR_ROW = SPLASH;
    private static final int GLOW = 7;
    private static final float TAU = (float) (Math.PI * 2);

    private DestructiveImpulsesAura() {
    }

    static void draw(FlowSprites sprites, float elapsed, int id, float rightX, float rightZ,
                     float height, float fade, boolean nearby, boolean firstPerson) {
        float time = elapsed + 27 * noise(id);
        float scale = height / 1.8f;
        float depth = firstPerson ? -0.12f : 0.34f;
        haze(sprites, time, rightX, rightZ, height, fade, nearby);
        currents(sprites, time, rightX, rightZ, height, fade);
        splashes(sprites, time, rightX, rightZ, height, depth, fade, nearby);
        sparks(sprites, time, rightX, rightZ, height, fade, nearby);

        // The front flash travels from the feet to the crown in roughly a quarter second.
        float cycle = time / 5.1f;
        int pulse = (int) cycle;
        float phase = cycle - pulse;
        int frame = (int) (phase * 8);
        float width = 1.21f + 0.16f * noise(pulse + 97);
        float tilt = 0.60f * (noise(pulse + 157) - 0.5f);
        float offset = (noise(pulse + 113) - 0.5f) * 0.18f;
        float y = height * (0.48f + 0.10f * phase);
        float power = phase < 0.74f ? 1 : (1 - phase) / 0.26f;
        layer(sprites, DISCHARGE, frame, rightX, rightZ, offset, y, depth,
                width, 1.31f * scale, tilt, fade * power, 0.91f);
    }

    private static void haze(FlowSprites sprites, float time, float rx, float rz,
                             float height, float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 3 : 2); i++) {
            float clock = time / (19 + i * 3) + i * 0.43f;
            float life = clock - (int) clock;
            float side = (i & 1) == 0 ? -1 : 1;
            float x = side * (0.29f + 0.62f * life);
            float y = height * (0.07f + 0.58f * life);
            float opacity = envelope(life, 0.24f, 0.39f) * fade;
            float size = 0.96f + 0.43f * life;
            layer(sprites, DETAILS, 3 + i % 2, rx, rz, x, y, -0.32f, size, size * 0.84f,
                    0.33f * sin(i + life * 3), opacity * 0.69f, 0);
            layer(sprites, GLOW, 1, rx, rz, x, y, -0.32f, size, size * 0.75f,
                    0, opacity * 0.35f, 0);
        }
    }

    private static void currents(FlowSprites sprites, float time, float rx, float rz,
                                 float height, float fade) {
        // Offset risers overlap at the shoulders, then sweep over the head.
        for (int i = 0; i < 4; i++) {
            float clock = time / 18.0f + i * 0.25f;
            float life = clock - (int) clock;
            float side = (i & 1) == 0 ? -1 : 1;
            float reach = sin(life * (float) Math.PI);
            float x = side * (0.10f + 0.42f * reach);
            float y = height * (-0.13f + life * 1.34f);
            float angle = -side * (1.35f * reach - 0.12f);
            int frame = ((int) (time * 1.28f) + 3 * i) & 3;
            layer(sprites, CURRENT, frame, rx, rz, x, y, -0.11f, 0.58f, 0.47f,
                    angle, fade * envelope(life, 0.11f, 0.14f), 0.91f);
        }

        float cycle = time / 6.0f;
        float phase = cycle - (int) cycle;
        float wave = sin(phase * TAU);
        layer(sprites, CURRENT, 4 + (int) (phase * 4), rx, rz, -0.07f, height * (0.88f + phase * 0.25f),
                -0.07f, 0.58f, 0.48f, -0.24f + wave * 0.24f, fade * envelope(phase, 0.16f, 0.21f), 0.96f);
        layer(sprites, CURRENT, (int) (phase * 4), rx, rz, 0.12f + 0.11f * wave,
                height * (0.053f + wave * 0.04f), -0.17f, 0.62f, 0.54f, wave * 0.64f, fade, 0.40f);
    }

    private static void splashes(FlowSprites sprites, float time, float rx, float rz,
                                  float height, float front, float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 3 : 2); i++) {
            float clock = time / (13.2f + 1.85f * i) + i * 0.351f;
            int emission = (int) clock;
            float life = clock - emission;
            int key = i * 197 + emission * 569;
            float side = ((i + emission) & 1) == 0 ? -1 : 1;
            float x = side * (0.14f + (0.73f + 0.50f * noise(key + 4)) * life);
            float y = height * (0.04f + 0.44f * noise(key + 8) + 0.54f * life);
            float tilt = -side * (0.24f + 0.82f * life + noise(key + 15) * 1.1f);
            float depth = i == 1 ? front - 0.06f : -0.02f;
            float size = 0.21f + (0.22f + 0.15f * noise(key + 67)) * sin(life * 3.14159f);
            float alpha = fade * envelope(life, 0.18f, 0.30f);
            layer(sprites, DETAILS, Math.floorMod(key, 3), rx, rz, x * 0.9f, y - 0.06f, depth - 0.04f,
                    size * 1.52f, size * 1.63f, tilt + 0.54f, alpha * 0.93f, 0);
            layer(sprites, SPLASH, (int) (life * 8), rx, rz, x, y, depth, size, size,
                    tilt, alpha, 0.65f);

            if (nearby && life > 0.47f) {
                for (int k = 0; k < 3; k++) {
                    float dx = side * (life - 0.47f) * (0.4f + noise(key + k * 81));
                    float dy = (life - 0.47f) * (noise(key + k * 93) - 0.5f);
                    float radius = (0.09f + 0.07f * k) * (1.21f - life);
                    layer(sprites, DETAILS, 5, rx, rz, x + dx, y + dy, depth, radius,
                            radius * 0.84f, tilt + k, alpha, 0);
                    layer(sprites, GLOW, 0, rx, rz, x + dx, y + dy, depth, radius * 2,
                            radius * 2, 0, alpha * 0.85f, 0);
                }
            }
        }
    }

    private static void sparks(FlowSprites sprites, float time, float rx, float rz,
                               float height, float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 12 : 5); i++) {
            float clock = time / (11.2f + i % 4 * 2.5f) + i * 0.618f;
            int key = (int) clock * 421 + i * 109;
            float life = clock - (int) clock;
            float side = (i & 1) == 0 ? -1 : 1;
            float x = side * (0.33f + (0.67f + 0.96f * noise(key + 12)) * life);
            float y = height * (noise(key + 37) * 0.96f + 0.26f * life);
            float size = 0.038f + 0.085f * noise(key + 66);
            float opacity = fade * envelope(life, 0.27f, 0.49f);
            if (i % 3 == 0) {
                layer(sprites, DETAILS, 7, rx, rz, x, y, 0, size * 1.52f, size * 0.48f,
                        -side * 0.91f, opacity, 0);
            } else {
                layer(sprites, DETAILS, 6, rx, rz, x, y, 0, size, size, 0, opacity, 0);
            }
            layer(sprites, GLOW, 0, rx, rz, x, y, 0, size * 1.7f, size * 1.7f, 0, opacity, 0);
        }
    }

    // The colored drawings and their soft emission masks share the same 2D transform.
    private static void layer(FlowSprites sprites, int row, int frame, float rx, float rz,
                              float side, float y, float depth, float width, float height,
                              float angle, float opacity, float glow) {
        if (opacity < 0.012f) {
            return;
        }
        float x = rx * side - rz * depth;
        float z = rz * side + rx * depth;
        sprites.draw(row, frame, x, y, z, width, height, angle, opacity);
        if (glow > 0) {
            sprites.draw(row + 3, frame, x, y, z, width, height, angle, opacity * glow);
        }
    }

    private static float envelope(float life, float attack, float release) {
        return smooth(life / attack) * smooth((1 - life) / release);
    }

    private static float smooth(float value) {
        float t = Math.max(0, Math.min(1, value));
        return t * t * (3 - 2 * t);
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    private static float noise(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
