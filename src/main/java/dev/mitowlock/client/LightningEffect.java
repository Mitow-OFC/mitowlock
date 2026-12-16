package dev.mitowlock.client;

final class LightningEffect {
    static final int SHADOW = 0;
    private static final int MIST = 1;
    private static final int ARC = 2;
    private static final int FLASH = 3;
    private static final int GREEN = 4;
    private static final float TAU = (float) (2 * Math.PI);

    private LightningEffect() {
    }

    static void draw(FlowSprites sprites, float elapsed, int entityId, float yaw, float height,
                     float fade, boolean nearby) {
        float time = elapsed + 23 * random(entityId);
        float chargeClock = (time + 3.8f) / 23.4f;
        float charge = envelope(chargeClock - (float) Math.floor(chargeClock), 0.13f, 0.26f, 0.16f);
        mist(sprites, time, yaw, height, fade, nearby ? 4 : 2);
        arcs(sprites, time, yaw, height, fade, charge, nearby ? 4 : 2);
        dots(sprites, time, yaw, height, fade, nearby ? 10 : 4);
    }

    private static void mist(FlowSprites sprites, float time, float yaw, float height, float fade, int perBand) {
        for (int band = 0; band < 4; band++) {
            for (int i = 0; i < perBand; i++) {
                int emitter = band * 4 + i;
                float clock = time / (13.4f + (emitter % 5) * 2.1f) + emitter * 0.683f;
                int emission = (int) Math.floor(clock);
                float life = clock - emission;
                float opacity = envelope(life, 0.17f, 1.0f, 0.33f) * fade;
                if (opacity < 0.04f) {
                    continue;
                }

                int key = emitter * 79 + emission * 619;
                float angle = yaw + angleForBand(band, i, perBand, 0.39f)
                        + (random(key + 17) - 0.5f) * 0.73f + 0.20f * life;
                float radius = 0.33f + 0.14f * random(key + 81) + 0.13f * life;
                float y = height * (0.04f + 0.243f * band + 0.08f * random(key + 96)) + 0.18f * life;
                float size = 0.28f + 0.17f * random(key + 33);
                sprites.draw(MIST, key & 7, cos(angle) * radius * 1.15f, y, sin(angle) * radius * 0.83f,
                        size, size * 0.86f, angle * 0.69f - life * 0.5f, opacity * 0.72f);
            }
        }
    }

    private static void arcs(FlowSprites sprites, float time, float yaw, float height, float fade,
                             float charge, int perBand) {
        for (int band = 0; band < 4; band++) {
            for (int i = 0; i < perBand; i++) {
                int emitter = band * 4 + i;
                float clock = time / (6.1f + (emitter % 4) * 1.17f) + emitter * 0.516f;
                int emission = (int) Math.floor(clock);
                float life = clock - emission;
                float opacity = envelope(life, 0.15f, 0.97f, 0.36f) * fade;
                if (opacity < 0.045f) {
                    continue;
                }

                int key = emitter * 401 + emission * 587;
                float angle = yaw + angleForBand(band, i, perBand, 0.27f)
                        + (random(key + 13) - 0.5f) * 0.93f + 0.22f * life;
                float radius = 0.36f + 0.17f * random(key + 31) + 0.21f * life;
                float x = cos(angle) * radius * 1.13f;
                float z = sin(angle) * radius * 0.86f;
                float y = height * (0.055f + 0.242f * band + 0.096f * random(key + 47)) + 0.15f * life;
                float width = 0.21f + 0.16f * random(key + 61);
                float length = 0.27f + 0.19f * random(key + 68) + 0.045f * life;
                float tilt = (random(key + 85) - 0.5f) * 3.9f + life * 0.29f;
                float glimmer = 0.74f + 0.26f * sin(TAU * (life + random(key + 7)));
                int tile = key & 7;

                if (emitter % 3 != 1) {
                    sprites.draw(SHADOW, tile, x * 1.18f, y + 0.04f, z * 1.18f,
                            width * 1.14f, length * 1.12f, tilt - 0.17f, opacity * 0.70f);
                }
                sprites.draw(ARC, tile, x, y, z, width, length, tilt, opacity * (0.47f + 0.53f * glimmer));
                float localFlash = random(key + 41) > 0.79f ? envelope(life, 0.29f, 0.59f, 0.24f) * 0.58f : 0;
                float flash = Math.max(charge * (0.28f + 0.72f * random(key + 78)), localFlash);
                if (flash > 0.12f) {
                    sprites.draw(FLASH, tile, x, y, z, width, length, tilt, opacity * flash * 0.88f);
                }
            }
        }
    }

    private static void dots(FlowSprites sprites, float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (17.0f + i % 4 * 3.3f) + i * 0.731f;
            int emission = (int) Math.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.24f, 0.96f, 0.35f) * fade;
            if (opacity < 0.07f) {
                continue;
            }

            int key = i * 341 + emission * 521;
            float tilt = yaw + TAU * (i * 0.38196f + 0.27f * random(key + 71)) + 0.37f * life;
            float radius = 0.27f + 0.28f * random(key + 61) + 0.05f * life;
            float y = height * (0.055f + 0.15f * (i % 5) + 0.11f * random(key + 26)) + 0.10f * life;
            float size = 0.035f + 0.024f * random(key + 40);
            sprites.draw(GREEN, key & 7, cos(tilt) * radius * 1.08f, y, sin(tilt) * radius * 0.92f,
                    size, size, 0, opacity * 0.93f);
        }
    }

    private static float envelope(float life, float rise, float end, float fall) {
        return smooth(life / rise) * smooth((end - life) / fall);
    }

    private static float angleForBand(int band, int emitter, int count, float phase) {
        if (band == 3) {
            // Place the highest sprites off the centreline, beside the head.
            return (emitter & 1) * TAU * 0.5f + ((emitter & 2) == 0 ? -0.31f : 0.31f);
        }
        return TAU * (emitter / (float) count + band * phase);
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
