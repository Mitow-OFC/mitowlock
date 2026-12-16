package dev.mitowlock.client;

final class DemonKingEffect {
    static final int SHADOW = 0;
    private static final int PLASMA = 1;
    private static final int PLUME = 2;
    private static final int CURL = 3;
    private static final int POINT = 4;
    private static final float TAU = (float) (2 * Math.PI);

    private DemonKingEffect() {
    }

    static void draw(FlowSprites sprites, float elapsed, int entityId, float yaw, float height,
                     float fade, boolean nearby) {
        float time = elapsed + 19 * random(entityId);
        body(sprites, time, yaw, height, fade, nearby ? 5 : 3);
        crown(sprites, time, yaw, height, fade, nearby ? 4 : 2);
        curls(sprites, time, yaw, height, fade, nearby ? 10 : 5);
        sparks(sprites, time, yaw, height, fade, nearby ? 17 : 7);
    }

    private static void body(FlowSprites sprites, float time, float yaw, float height, float fade, int perBand) {
        for (int band = 0; band < 4; band++) {
            for (int i = 0; i < perBand; i++) {
                int source = band * 5 + i;
                float cycle = time / (9.6f + source % 5 * 1.8f) + source * 0.617f;
                int emission = (int) Math.floor(cycle);
                float life = cycle - emission;
                float opacity = envelope(life, 0.17f, 0.97f, 0.34f) * fade;
                if (opacity < 0.05f) {
                    continue;
                }

                int key = source * 313 + emission * 719;
                float angle = TAU * (i / (float) perBand + band * 0.372f)
                        + (random(key + 3) - 0.5f) * 0.84f;
                float playerAngle = yaw + angle;
                float radius = (band == 0 ? 0.30f : 0.37f) + 0.19f * random(key + 23) + 0.16f * life;
                float x = cos(playerAngle) * radius * 1.14f;
                float z = sin(playerAngle) * radius * 0.87f;
                float y = height * (0.008f + band * 0.203f + 0.07f * random(key + 43)) + 0.29f * life;
                float width = 0.23f + 0.16f * random(key + 61) + 0.027f * life;
                float length = 0.26f + 0.17f * random(key + 76);
                float turn = (random(key + 90) - 0.5f) * 2.04f + life * 0.43f;
                float flicker = 0.80f + 0.20f * sin(TAU * (life * 1.6f + random(key + 51)));
                int tile = key & 7;

                if (Math.abs(cos(angle)) > 0.58f && (source + emission) % 3 != 1) {
                    sprites.draw(SHADOW, (tile + 3) & 7, x * 1.16f, y + 0.056f, z * 1.15f,
                            width * 1.16f, length * 1.04f, turn - 0.21f, opacity * 0.64f);
                }
                float front = 1 - 0.55f * smooth((sin(angle) - 0.40f) * 2.14f);
                sprites.draw(PLASMA, tile, x, y, z, width, length, turn,
                        opacity * flicker * (band == 0 ? 0.98f : 0.92f * front));
                if (band == 0 && (i & 1) == 0) {
                    sprites.draw(PLUME, tile, x, y - 0.057f, z, width * 0.84f, length * 0.89f,
                            turn, opacity * flicker * 0.76f);
                }
            }
        }
    }

    private static void crown(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float cycle = time / (12.3f + 2.68f * i) + i * 0.31f;
            int emission = (int) Math.floor(cycle);
            float life = cycle - emission;
            float opacity = envelope(life, 0.20f, 0.99f, 0.32f) * fade;
            if (opacity < 0.04f) {
                continue;
            }

            int key = i * 347 + emission * 577;
            float at = yaw + 3.28f + i * 0.86f + (random(key + 28) - 0.5f) * 0.48f;
            float radius = 0.20f + 0.12f * random(key + 37);
            float x = cos(at) * radius;
            float z = sin(at) * radius;
            float y = height * (0.917f + 0.062f * random(key + 56)) + 0.245f * life;
            float width = 0.31f + 0.085f * random(key + 72) + 0.095f * life;
            float tall = 0.37f + 0.10f * random(key + 93);
            float tilt = (random(key + 11) - 0.5f) * 0.97f + 0.40f * (life - 0.5f);
            float frameClock = time * 0.39f + i * 2.4f;
            int frame = (int) Math.floor(frameClock);
            float blend = frameClock - frame;
            if (blend < 0.96f) {
                sprites.draw(PLUME, frame & 7, x, y, z, width, tall, tilt, opacity * (1 - blend));
            }
            if (blend > 0.04f) {
                sprites.draw(PLUME, (frame + 1) & 7, x, y, z, width, tall, tilt, opacity * blend);
            }
        }
    }

    private static void curls(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float cycle = time / (9.1f + i % 5 * 1.83f) + i * 0.594f;
            int emission = (int) Math.floor(cycle);
            float life = cycle - emission;
            float opacity = envelope(life, 0.20f, 0.94f, 0.52f) * fade;
            if (opacity < 0.055f) {
                continue;
            }

            int key = i * 109 + emission * 841;
            float angle = yaw + TAU * random(key + 28);
            float radius = 0.47f + (0.39f + 0.51f * random(key + 57)) * life;
            float y = height * (0.036f + 0.91f * random(key + 71)) + 0.36f * life;
            float size = (0.094f + 0.158f * random(key + 87)) * (0.68f + life * 0.45f);
            float tilt = TAU * random(key + 99) + (random(key + 109) - 0.5f) * 2.61f * life;
            sprites.draw(CURL, key & 7, cos(angle) * radius, y, sin(angle) * radius,
                    size, size * 0.87f, tilt, opacity * 0.85f);
        }
    }

    private static void sparks(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float cycle = time / (14.5f + i % 7 * 2.4f) + i * 0.731f;
            int emission = (int) Math.floor(cycle);
            float life = cycle - emission;
            float opacity = envelope(life, 0.28f, 0.99f, 0.41f) * fade;
            if (opacity < 0.07f) {
                continue;
            }

            int key = i * 521 + emission * 607;
            float angle = yaw + TAU * random(key + 19);
            float radius = 0.53f + 0.35f * random(key + 41) + (0.33f + 0.70f * random(key + 48)) * life;
            float y = height * (0.061f + 0.95f * random(key + 65)) + 0.40f * life;
            float size = 0.030f + 0.061f * random(key + 82);
            sprites.draw(POINT, key & 7, cos(angle) * radius, y, sin(angle) * radius,
                    size, size, 0, opacity * 0.96f);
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
