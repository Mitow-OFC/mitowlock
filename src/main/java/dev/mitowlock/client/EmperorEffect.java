package dev.mitowlock.client;

final class EmperorEffect {
    static final int ROSE = 0;
    private static final int BLUE = 1;
    private static final int MAGENTA = 2;
    private static final int VINE = 3;
    private static final int SHARD = 4;
    private static final int SPARK = 5;
    private static final int ROSE_GLOW = 6;
    private static final float TAU = (float) (2 * Math.PI);
    private static final float[] SHOULDER_ANGLES = {0.06f, 3.01f, -1.26f, -2.34f, -0.61f};

    private EmperorEffect() {
    }

    static void draw(FlowSprites sprites, float elapsed, int entityId, float yaw, float height,
                     float fade, boolean nearby) {
        float time = elapsed + 28 * random(entityId);
        flames(sprites, time, yaw, height, fade, nearby ? 5 : 3);
        blooms(sprites, time, yaw, height, fade, nearby ? 12 : 6);
        vines(sprites, time, yaw, height, fade, nearby ? 11 : 5);
        shards(sprites, time, yaw, height, fade, nearby ? 6 : 3);
        sparks(sprites, time, yaw, height, fade, nearby ? 14 : 6);
    }

    private static void flames(FlowSprites sprites, float time, float yaw, float height, float fade, int perBand) {
        for (int band = 0; band < 4; band++) {
            for (int i = 0; i < perBand; i++) {
                int emitter = band * 5 + i;
                float clock = time / (9.2f + emitter % 5 * 1.6f) + emitter * 0.629f;
                int emission = (int) Math.floor(clock);
                float life = clock - emission;
                float opacity = envelope(life, 0.15f, 0.99f, 0.38f) * fade;
                if (opacity < 0.045f) {
                    continue;
                }

                int key = emitter * 103 + emission * 619;
                float anchor = band == 3 ? SHOULDER_ANGLES[i] : TAU * (i / (float) perBand + band * 0.349f);
                float angle = yaw + anchor
                        + (random(key + 1) - 0.5f) * 0.76f + 0.43f * life;
                float radius = 0.36f + 0.17f * random(key + 36) + 0.16f * life;
                float y = height * (0.022f + band * 0.25f + 0.08f * random(key + 47)) + 0.22f * life;
                float x = cos(angle) * radius * 1.11f;
                float z = sin(angle) * radius * 0.89f;
                float width = 0.31f + 0.17f * random(key + 71);
                float length = 0.27f + 0.18f * random(key + 5);
                float tilt = sin(angle * 1.9f) * 0.51f + (random(key + 19) - 0.5f) * 0.74f;
                int column = key & 7;

                sprites.draw(BLUE, column, x, y, z, width, length, tilt, opacity * 0.98f);
                if ((i + band + emission) % 3 != 1) {
                    float pulse = 0.56f + 0.44f * sin(TAU * (life * 1.35f + random(key + 8)));
                    sprites.draw(MAGENTA, (column + 3) & 7, x * 0.86f, y + 0.046f, z * 0.86f,
                            width * 0.83f, length * 0.93f, tilt + 0.49f, opacity * (0.47f + 0.52f * pulse));
                }
            }
        }
    }

    private static void blooms(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (17.8f + i % 4 * 2.6f) + i * 0.411f;
            int emission = (int) Math.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.16f, 0.98f, 0.36f) * fade;
            if (opacity < 0.045f) {
                continue;
            }

            int key = i * 313 + emission * 821;
            float side = (i % 2) * TAU * 0.5f;
            float angle = yaw + side + (random(key + 26) - 0.5f) * 1.83f + 0.27f * life;
            float radius = 0.44f + 0.13f * random(key + 36) + 0.14f * life;
            float y = height * (0.032f + (i % 3) * 0.391f + 0.10f * random(key + 58)) + 0.14f * life;
            float size = (0.094f + 0.060f * random(key + 12)) * (0.71f + 0.29f * smooth(life * 4.2f));
            float roll = (random(key + 72) - 0.5f) * 1.53f + (i % 2 == 0 ? 0.43f : -0.43f) * life;
            float x = cos(angle) * radius;
            float z = sin(angle) * radius;
            sprites.draw(ROSE, key & 7, x, y, z, size, size * 0.92f, roll, opacity * 0.98f);
            sprites.draw(ROSE_GLOW, 0, x, y, z, size * 1.53f, size * 1.48f, roll, opacity * 0.58f);
        }
    }

    private static void vines(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (12.2f + i % 5 * 2.0f) + i * 0.604f;
            int emission = (int) Math.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.26f, 0.94f, 0.36f) * fade;
            if (opacity < 0.05f) {
                continue;
            }

            int key = i * 479 + emission * 991;
            int band = i % 4;
            float anchor = band == 3 ? SHOULDER_ANGLES[i % SHOULDER_ANGLES.length] : TAU * i * 0.38196f;
            float angle = yaw + anchor + 1.07f * (random(key + 7) - 0.5f) + 0.26f * life;
            float radius = 0.30f + 0.25f * random(key + 19) + 0.09f * life;
            float y = height * (0.042f + band * 0.216f + 0.065f * random(key + 56)) + 0.15f * life;
            float width = 0.139f + 0.11f * random(key + 71);
            float length = 0.17f + 0.18f * random(key + 81);
            float roll = (random(key + 96) - 0.5f) * 2.63f + 0.63f * life;
            sprites.draw(VINE, key & 7, cos(angle) * radius * 1.13f, y, sin(angle) * radius,
                    width, length, roll, opacity * 0.92f);
        }
    }

    private static void shards(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (11.2f + i % 3 * 2.9f) + i * 0.832f;
            int emission = (int) Math.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.17f, 0.92f, 0.39f) * fade;
            if (opacity < 0.065f) {
                continue;
            }

            int key = i * 461 + emission * 811;
            float angle = yaw + TAU * random(key + 17);
            float radius = 0.46f + 0.34f * life + 0.11f * random(key + 51);
            float y = height * (0.035f + 0.77f * random(key + 61)) + 0.19f * life;
            float size = 0.11f + 0.14f * random(key + 31);
            sprites.draw(SHARD, key & 7, cos(angle) * radius, y, sin(angle) * radius,
                    size * 1.22f, size, angle + life * 1.93f, opacity * 0.69f);
        }
    }

    private static void sparks(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (7.1f + i % 5 * 1.7f) + i * 0.779f;
            int emission = (int) Math.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.16f, 0.95f, 0.38f) * fade;
            if (opacity < 0.08f) {
                continue;
            }

            int key = i * 173 + emission * 659;
            float angle = yaw + TAU * random(key + 39);
            float radius = 0.25f + 0.41f * random(key + 49) + 0.29f * life;
            float y = height * (0.020f + 0.94f * random(key + 56)) + 0.34f * life;
            float size = 0.019f + 0.031f * random(key + 91);
            sprites.draw(SPARK, key & 7, cos(angle) * radius, y, sin(angle) * radius,
                    size, size * 1.15f, angle * 0.34f, opacity);
        }
    }

    private static float envelope(float life, float rise, float end, float fall) {
        return smooth(life / rise) * smooth((end - life) / fall);
    }

    private static float smooth(float value) {
        float t = Math.max(0, Math.min(1, value));
        return t * t * (3 - 2 * t);
    }

    private static float cos(float angle) {
        return (float) Math.cos(angle);
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    private static float random(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
