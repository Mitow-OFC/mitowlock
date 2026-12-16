package dev.mitowlock.client;

final class DribblerEffect {
    static final int COLOR = 0;
    private static final int GLOW = 1;
    private static final int EMBER = 3;
    private static final float TAU = (float) (2 * Math.PI);

    // Each pair traces the silhouette from the shoes to the sides of the head.
    private static final Band[] BANDS = {
            new Band(0.04f, 0.17f, 0.30f, 0.30f),
            new Band(0.24f, 0.23f, 0.29f, 0.36f),
            new Band(0.45f, 0.43f, 0.34f, 0.36f),
            new Band(0.64f, 0.44f, 0.35f, 0.38f),
            new Band(0.78f, 0.29f, 0.35f, 0.33f),
            new Band(0.88f, 0.19f, 0.31f, 0.34f)
    };

    private record Band(float level, float offset, float width, float height) {
    }

    private DribblerEffect() {
    }

    static void draw(FlowSprites sprites, float elapsed, int id, float rightX, float rightZ,
                     float height, float fade, boolean nearby, boolean firstPerson) {
        float time = elapsed + 31 * noise(id);
        for (int i = 0; i < BANDS.length; i++) {
            band(sprites, time, i * 2, BANDS[i], -1, rightX, rightZ, height, fade, nearby);
            band(sprites, time, i * 2 + 1, BANDS[i], 1, rightX, rightZ, height, fade, nearby);
        }
        if (!firstPerson) {
            risingFlames(sprites, time, rightX, rightZ, height, fade, nearby ? 8 : 4);
        }
        embers(sprites, time, height, fade, nearby ? 22 : 8);
    }

    // Narrow tongues climb in front of the boots and jacket. The larger
    // yellow cores stay at the back so the face remains visible.
    private static void risingFlames(FlowSprites sprites, float time, float rx, float rz,
                                     float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float cycle = time / 17.5f + (float) i / count;
            float life = cycle - (int) cycle;
            int seed = i * 89 + (int) cycle * 151;
            float side = (i & 1) == 0 ? -1 : 1;
            float flare = sin(life * TAU + seed);
            float across = side * (0.09f + 0.26f * life + 0.10f * flare);
            float depth = 0.32f + 0.05f * sin(life * TAU + i);
            float y = height * (0.015f + life * 0.72f);
            float width = 0.16f + 0.062f * noise(seed);
            float tilt = side * (0.54f * flare - 0.28f);
            float alpha = fade * envelope(life, 0.16f, 0.28f);
            float x = rx * across - rz * depth;
            float z = rz * across + rx * depth;
            // The odd tiles carry the flames, except tile 5 (halftone).
            int flame = switch (seed % 3) {
                case 0 -> 1;
                case 1 -> 3;
                default -> 7;
            };
            sprites.draw(COLOR, flame, x, y, z, width, width * 1.55f, tilt, alpha * 0.87f);
            sprites.draw(GLOW, 0, x, y, z, width * 1.42f, width * 1.88f, tilt, alpha * 0.42f);
        }
    }

    private static void band(FlowSprites sprites, float time, int index, Band band, int side,
                             float rightX, float rightZ, float height, float fade, boolean nearby) {
        float phase = time * (0.31f + 0.12f * noise(index + 7)) + index * 2.4f;
        float offset = side * (band.offset + 0.032f * sin(phase));
        float y = band.level * height + 0.035f * sin(phase * 1.34f);
        float depth = 0.09f + 0.075f * noise(index + 13);
        float x = rightX * offset + rightZ * depth;
        float z = rightZ * offset - rightX * depth;
        float width = band.width * (1 + 0.10f * sin(phase + 0.7f));
        float tall = band.height * (1 + 0.11f * cos(phase));
        float angle = side * (0.12f + 0.18f * sin(phase * 0.63f));

        // Keep the core solid throughout the cycle. Only the outer tongues dissolve.
        sprites.draw(COLOR, index & 7, x, y, z, width, tall, angle, fade);
        sprites.draw(GLOW, 0, x, y, z, width * 1.42f, tall * 1.42f, angle, fade * 0.53f);
        if (!nearby && index % 4 >= 2) {
            return;
        }

        float cycle = time / (9.5f + 4.5f * noise(index + 51)) + index * 0.618f;
        int emission = (int) Math.floor(cycle);
        float life = cycle - emission;
        float opacity = fade * envelope(life, 0.13f, 0.31f);
        int key = index * 89 + emission * 151;
        float drift = side * (0.046f + 0.084f * life + 0.052f * noise(key));
        float dx = rightX * drift - rightZ * 0.075f;
        float dz = rightZ * drift + rightX * 0.075f;
        float rise = (life - 0.43f) * 0.33f;
        float tilt = side * (0.28f - 0.61f * life);
        sprites.draw(COLOR, key & 7, x + dx, y + rise, z + dz, width * 0.73f,
                tall * 0.91f, tilt, opacity);
    }

    private static void embers(FlowSprites sprites, float time, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float cycle = time / (15 + i % 7 * 1.43f) + i * 0.582f;
            int emission = (int) Math.floor(cycle);
            float life = cycle - emission;
            int key = i * 127 + 607 * emission;
            float angle = TAU * noise(key + 35);
            float radius = 0.42f + life * (0.32f + noise(key + 18) * 0.33f);
            float y = height * (0.12f + 0.82f * noise(key + 44)) + 0.48f * life;
            float size = 0.021f + 0.022f * noise(key + 96);
            sprites.draw(EMBER, key & 7, cos(angle) * radius, y, sin(angle) * radius,
                    size, size, 0, fade * envelope(life, 0.25f, 0.49f) * 0.85f);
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

    private static float cos(float angle) {
        return (float) Math.cos(angle);
    }

    private static float noise(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
