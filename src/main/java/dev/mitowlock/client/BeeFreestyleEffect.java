package dev.mitowlock.client;

final class BeeFreestyleEffect {
    static final int SOOT = 0;
    static final int FLAME = 1;
    static final int CURL = 2;
    static final int STAR = 3;
    static final int SPARK = 4;

    private static final float TAU = (float) (2 * Math.PI);

    private BeeFreestyleEffect() {
    }

    static void draw(FlowSprites sprites, float elapsed, int id, float yaw, float height, float fade, boolean nearby) {
        float time = elapsed + 29 * random(id);
        flames(sprites, time, yaw, height, fade, nearby ? 5 : 3);
        curls(sprites, time, yaw, height, fade, nearby ? 13 : 6);
        stars(sprites, time, yaw, height, fade, nearby ? 21 : 10);
        sparks(sprites, time, yaw, height, fade, nearby ? 10 : 4);
    }

    private static void flames(FlowSprites sprites, float time, float yaw, float height, float fade, int perBand) {
        for (int band = 0; band < 4; band++) {
            for (int i = 0; i < perBand; i++) {
                int emitter = band * 5 + i;
                float clock = time / (8.5f + 1.9f * (emitter % 4)) + emitter * 0.739f;
                int cycle = (int) Math.floor(clock);
                float life = clock - cycle;
                int key = emitter * 83 + cycle * 971;
                float power = envelope(life, 0.13f, 1.0f, 0.32f);
                if (power < 0.04f) {
                    continue;
                }

                float angle = TAU * (i / (float) perBand + band * 0.37f)
                        + (random(key + 2) - 0.5f) * 0.69f + life * 0.28f;
                float radius = (band == 3 ? 0.48f : 0.39f) + 0.17f * random(key + 7) + 0.08f * life;
                float x = cos(angle) * radius * 1.12f;
                float z = sin(angle) * radius * 0.83f;
                float y = height * (0.015f + band * 0.247f + 0.058f * random(key + 12)) + 0.27f * life;
                float width = 0.23f + 0.16f * random(key + 21) + 0.036f * life;
                float length = 0.29f + 0.20f * random(key + 30);
                float tilt = cos(angle + yaw) * (-0.32f + 0.65f * life) + (random(key + 37) - 0.5f) * 1.52f;
                float flare = 0.83f + 0.17f * sin(TAU * (life * 2.1f + random(key + 41)));
                int variant = (key + band) & 7;

                sprite(sprites, SOOT, variant, x * 1.13f, y - 0.015f, z * 1.13f, yaw,
                        width * 1.16f, length * 1.08f, tilt + 0.22f, power * fade * 0.73f);
                sprite(sprites, FLAME, variant, x, y, z, yaw,
                        width, length, tilt, power * fade * flare);
            }
        }
    }

    private static void curls(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (9.4f + i % 5 * 1.53f) + i * 0.39f;
            int cycle = (int) Math.floor(clock);
            float life = clock - cycle;
            int key = i * 109 + cycle * 593;
            float opacity = envelope(life, 0.16f, 0.95f, 0.47f) * fade;
            if (opacity < 0.04f) {
                continue;
            }

            float angle = TAU * random(key + 7) + life * (random(key + 17) - 0.5f) * 0.8f;
            float radius = 0.38f + life * (0.41f + 0.61f * random(key + 31));
            float y = height * (0.035f + 0.80f * random(key + 43)) + (0.11f + 0.37f * random(key + 51)) * life;
            float size = (0.122f + 0.136f * random(key + 67)) * (0.76f + 0.38f * life);
            float roll = TAU * random(key + 71) + (random(key + 79) - 0.50f) * 3.8f * life;
            sprite(sprites, CURL, key & 7, cos(angle) * radius, y, sin(angle) * radius * 0.88f, yaw,
                    size, size * 0.92f, roll, opacity * 0.94f);
        }
    }

    private static void stars(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (11.8f + 2.0f * (i % 5)) + i * 0.618f;
            int cycle = (int) Math.floor(clock);
            float life = clock - cycle;
            int key = i * 397 + cycle * 709;
            float bright = envelope(life, 0.17f, 0.81f, 0.45f);
            if (bright < 0.055f) {
                continue;
            }

            float around = TAU * (i * 0.38196f + 0.38f * random(key + 5));
            float radius = 0.33f + 0.24f * random(key + 18) + 0.04f * life;
            float y = height * (0.095f + 0.15f * (i % 5) + 0.14f * random(key + 36)) + 0.13f * life;
            float size = (0.07f + 0.131f * random(key + 52)) * (0.46f + 0.54f * bright);
            float tilt = (random(key + 61) - 0.50f) * 0.20f;
            sprite(sprites, STAR, key & 1, cos(around) * radius * 1.14f, y, sin(around) * radius * 0.72f, yaw,
                    size, size, tilt, bright * fade);
        }
    }

    private static void sparks(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (6 + i % 5) + i * 0.627f;
            int cycle = (int) Math.floor(clock);
            float life = clock - cycle;
            float opacity = envelope(life, 0.12f, 0.9f, 0.47f) * fade;
            if (opacity < 0.06f) {
                continue;
            }

            int key = i * 231 + cycle * 773;
            float angle = TAU * random(key + 9);
            float radius = 0.51f + life * (0.26f + 0.84f * random(key + 21));
            float y = height * (0.10f + 0.78f * random(key + 45)) + 0.43f * life;
            float width = 0.016f + 0.034f * random(key + 57);
            sprite(sprites, SPARK, key & 7, cos(angle) * radius, y, sin(angle) * radius, yaw,
                    width, width * 1.19f, angle, opacity * 0.73f);
        }
    }

    private static void sprite(FlowSprites sprites, int row, int column, float x, float y, float z, float yaw,
                               float width, float height, float angle, float opacity) {
        float c = cos(yaw);
        float s = sin(yaw);
        sprites.draw(row, column, x * c - z * s, y, x * s + z * c, width, height, angle, opacity);
    }

    private static float envelope(float life, float rise, float end, float fall) {
        return smooth(life / rise) * smooth((end - life) / fall);
    }

    private static float smooth(float value) {
        float t = Math.max(0, Math.min(1, value));
        return t * t * (3 - 2 * t);
    }

    private static float cos(float x) {
        return (float) Math.cos(x);
    }

    private static float sin(float x) {
        return (float) Math.sin(x);
    }

    private static float random(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
