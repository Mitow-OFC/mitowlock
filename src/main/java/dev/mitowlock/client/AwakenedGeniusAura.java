package dev.mitowlock.client;

final class AwakenedGeniusAura {
    private static final int PULSE = 0;
    private static final int FLAME = 1;
    private static final int NUMBERS = 2;
    private static final int EXTRA_NUMBERS = 3;
    static final int LAST_COLOR_ROW = EXTRA_NUMBERS;
    private static final int MIST = 5;
    private static final int FRAGMENT = 6;
    private static final int SPARK = 7;

    private AwakenedGeniusAura() {
    }

    static void draw(FlowSprites sprites, float elapsed, int id, float rightX, float rightZ,
                     float height, float fade, boolean nearby, boolean firstPerson) {
        float time = elapsed + 31 * noise(id);
        float front = firstPerson ? -0.09f : 0.35f;
        haze(sprites, time, rightX, rightZ, height, fade, nearby);
        flames(sprites, time, rightX, rightZ, height, front, fade, nearby);
        calculations(sprites, time, rightX, rightZ, height, front, fade, nearby);
        pulse(sprites, time, rightX, rightZ, height, front, fade);
        motes(sprites, time, rightX, rightZ, height, fade, nearby);
    }

    private static void pulse(FlowSprites sprites, float time, float rx, float rz, float height,
                              float front, float fade) {
        // Ten source frames at 30 fps. The two final frames are the gap between pulses.
        float clock = time * 0.15f;
        float frame = (clock - (int) clock) * 10;
        if (frame >= 8) {
            return;
        }
        float strength = smooth(frame * 2.5f) * smooth((8 - frame) * 0.61f);
        float y = height * (0.46f + 0.023f * frame);
        sprite(sprites, PULSE, (int) frame, rx, rz, 0, y, front + 0.085f,
                1.29f, height * 0.69f, 0, fade * strength, 1);
    }

    private static void haze(FlowSprites sprites, float time, float rx, float rz, float height,
                             float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 6 : 3); i++) {
            float cycle = time / (16 + i % 3 * 2) + i * 0.47f;
            float life = cycle - (int) cycle;
            float side = (i & 1) == 0 ? -1 : 1;
            float x = side * (0.27f + 0.30f * noise(i + 31));
            float y = height * (life * 1.22f - 0.11f);
            float width = 0.56f + 0.17f * life;
            sprite(sprites, FLAME, MIST, rx, rz, x, y, -0.26f, width, 0.71f,
                    0.4f * side, fade * envelope(life, 0.17f, 0.29f) * 0.74f, 0.61f);
        }
    }

    private static void flames(FlowSprites sprites, float time, float rx, float rz, float height,
                               float front, float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 3 : 2); i++) {
            float clock = time / (12.8f + i * 1.93f) + i * 0.39f;
            int emission = (int) clock;
            float life = clock - emission;
            int key = emission * 353 + i * 97;
            float side = (key & 1) == 0 ? -1 : 1;
            float x = side * (0.17f + noise(key + 29) * 0.40f);
            float y = height * (-0.08f + 1.23f * life);
            float depth = i == 0 ? front : -0.11f;
            float size = (0.42f + 0.31f * noise(key + 11)) * (1.16f - 0.28f * life);
            float tilt = (noise(key + 67) - 0.5f) * 2.4f;
            float opacity = fade * envelope(life, 0.13f, 0.32f) * (0.68f + 0.32f * noise(key + 88));
            int frame = Math.min(4, (int) (life * 5.7f));
            sprite(sprites, FLAME, frame, rx, rz, x, y, depth, size, size * 1.09f, tilt, opacity, 0.92f);

            if (nearby && life > 0.45f) {
                float separation = life - 0.45f;
                float fragment = 0.16f * (1 - life);
                sprite(sprites, FLAME, FRAGMENT, rx, rz, x + side * (0.28f + separation * 0.37f),
                        y + 0.21f, depth, fragment, fragment, tilt + 1.27f, opacity, 0.83f);
            }
        }
    }

    private static void calculations(FlowSprites sprites, float time, float rx, float rz, float height,
                                     float front, float fade, boolean nearby) {
        // Each tile contains a whole block with its own feathered edges and displaced rows.
        for (int i = 0; i < (nearby ? 3 : 2); i++) {
            float clock = time / (10.3f + i * 1.6f) + i * 0.39f;
            int emission = (int) clock;
            float life = clock - emission;
            int key = i * 269 + emission * 743;
            float side = i == 0 ? -1 : 1;
            float x = i == 2 ? (noise(key + 17) - 0.5f) * 0.46f
                    : side * (0.41f + noise(key + 23) * 0.42f);
            float start = -0.09f + 0.30f * noise(key + 54);
            float y = height * (start + life * (0.75f + 0.21f * noise(key + 69)));
            int sequence = Math.floorMod(key + (int) (life * 6), 12);
            float size = 0.66f + 0.17f * noise(key + 36);
            float opacity = fade * envelope(life, 0.25f, 0.48f);
            if (i == 2) {
                opacity *= 0.48f * smooth((0.81f - life) / 0.26f);
            }
            sprite(sprites, NUMBERS + sequence / 8, sequence % 8, rx, rz, x, y,
                    front + 0.027f * i, size, size, 0, opacity, 0.94f);
        }
        float clock = time / 8.6f;
        int emission = (int) clock;
        float life = clock - emission;
        float x = ((emission & 1) == 0 ? -1 : 1) * (0.52f + 0.66f * noise(emission + 3));
        float y = height * (0.70f * noise(emission + 41) + life * 0.34f - 0.08f);
        int pair = 4 + ((emission + (int) (life * 3)) & 3);
        sprite(sprites, EXTRA_NUMBERS, pair, rx, rz, x, y, front, 0.32f, 0.32f, 0,
                fade * envelope(life, 0.18f, 0.41f), 0.88f);
    }

    private static void motes(FlowSprites sprites, float time, float rx, float rz, float height,
                              float fade, boolean nearby) {
        for (int i = 0; i < (nearby ? 10 : 4); i++) {
            float clock = time / (10.4f + i % 5 * 2.1f) + i * 0.61f;
            float life = clock - (int) clock;
            int key = i * 119 + (int) clock * 37;
            float x = (noise(key + 12) - 0.5f) * 2.98f;
            float y = height * (noise(key + 32) * 0.87f + life * 0.52f - 0.14f);
            float size = 0.036f + noise(key + 55) * 0.087f;
            int tile = i % 3 == 0 ? FRAGMENT : SPARK;
            sprite(sprites, FLAME, tile, rx, rz, x, y, 0.13f, size, size,
                    noise(key + 83) * 6.28f, fade * envelope(life, 0.19f, 0.38f), 1);
        }
    }

    private static void sprite(FlowSprites sprites, int row, int frame, float rx, float rz,
                               float side, float y, float depth, float width, float height,
                               float angle, float opacity, float emission) {
        if (opacity < 0.015f) {
            return;
        }
        float x = rx * side - rz * depth;
        float z = rz * side + rx * depth;
        sprites.draw(row, frame, x, y, z, width, height, angle, opacity);
        sprites.draw(row + 4, frame, x, y, z, width, height, angle, opacity * emission);
    }

    private static float envelope(float life, float attack, float release) {
        return smooth(life / attack) * smooth((1 - life) / release);
    }

    private static float smooth(float x) {
        float t = Math.max(0, Math.min(1, x));
        return t * t * (3 - 2 * t);
    }

    private static float noise(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
