package dev.mitowlock.client;

/** Camera-facing mantle with the two sliding diagonals attached to the torso. */
final class SnakeEffect {
    private static final int BLADE = 0;
    private static final int VIOLET = 1; // Trails in columns 0..3, smoke in 4..7.
    private static final int PLASMA = 2;
    private static final int INK = 3;
    static final int LAST_COLOR_ROW = INK;
    private static final float TAU = (float) (Math.PI * 2);

    private SnakeEffect() {
    }

    static void draw(FlowSprites sprites, FlowSprites wrap, float elapsed, int id, float rightX, float rightZ,
                     float height, float fade, boolean nearby, boolean firstPerson) {
        float seconds = elapsed * 0.05f;
        float seed = (id & 255) * 0.618034f;
        float size = Math.min(1, height / 1.8f);
        mantle(sprites, seconds + seed, rightX, rightZ, height, size, fade, nearby);
        if (firstPerson) {
            cross(sprites, seconds, rightX, rightZ, height * 0.54f, size, fade, true, nearby);
        } else {
            frontPlasma(sprites, seconds + seed, rightX, rightZ, height, size, fade, nearby);
            // Local X points across the chest and local Z points forward.
            cross(wrap, seconds, 1, 0, height * 0.54f, size, fade, false, nearby);
        }
    }

    // Keep the ink and broad mist behind the body. Smaller violet and
    // green wisps curl over the limbs, inside the existing wrap.
    private static void frontPlasma(FlowSprites out, float time, float rx, float rz, float height,
                                    float size, float fade, boolean nearby) {
        int count = nearby ? 8 : 4;
        for (int i = 0; i < count; i++) {
            float cycle = time * 0.91f + (float) i / count;
            float life = cycle - (int) cycle;
            float side = (i & 1) == 0 ? -1 : 1;
            float bend = sin(life * TAU + i * 2.4f);
            float x = size * side * (0.13f + 0.22f * life + 0.11f * bend);
            float y = height * (0.025f + 0.72f * life);
            float depth = 0.29f + 0.043f * bend;
            float reach = size * (0.235f + 0.070f * life);
            float slope = side * (1.1f + 0.72f * bend);
            float alpha = fade * Math.min(1, Math.min(life * 6, (1 - life) * 4));
            if (nearby) {
                sprite(out, VIOLET, 4 + i % 4, rx, rz, x, y, depth - 0.04f, reach, reach * 1.35f,
                        slope, alpha * 0.52f, 0);
            }
            sprite(out, PLASMA, ((int) (time * 17) + i * 3) & 7, rx, rz, x, y, depth,
                    reach, reach * 1.23f, slope, alpha * 0.96f, 0.49f);
        }
    }

    // One sample every four source frames. Offsets and widths are in the local
    // coordinates of a 440-unit diagonal, measured perpendicular to that diagonal.
    private static final float[] MAIN_OFFSET = {
            0, 0, 0, 1, 8, 14, 17, 16, 12, 9, 6, 2, 0, 0, 0,
            1, 7, 15, 25, 32, 37, 37, 35, 32, 28, 24, 19, 14, 10, 6
    };
    private static final float[] MAIN_WIDTH = {
            14, 19, 29, 36, 32, 23, 15, 10, 8, 9, 10, 10, 9, 10, 9,
            9, 9, 9, 8, 8, 7, 9, 14, 18, 20, 18, 15, 13, 11, 10
    };
    private static final float[] SIDE_OFFSET = {
            -28, -30, -32, -34, -36, -37, -37, -36, -34, -31, -22, -10, -4, 2, 7,
            11, 15, 22, 32, 45, 49, 52, 53, 53, 52, 53, 54, 55, -23, -26
    };
    private static final float[] SIDE_WIDTH = {
            12, 10, 8, 6, 4, 3, 2, 1, 1, 0, 0, 0, 2, 4, 5,
            5, 6, 7, 6, 5, 4, 4, 3, 3, 3, 3, 3, 0, 0, 7
    };

    private static float sample(float[] keys, float index) {
        int i = (int) index;
        float t = index - i;
        return keys[i] + (keys[(i + 1) % keys.length] - keys[i]) * t;
    }

    private static void cross(FlowSprites out, float time, float rx, float rz, float y,
                              float size, float fade, boolean firstPerson, boolean nearby) {
        float key = (time % 4) * 7.5f;
        float depth = firstPerson ? -0.09f : 0.39f;
        float unit = size * 0.00263f;
        float main = sample(MAIN_OFFSET, key);
        float width = sample(MAIN_WIDTH, key);
        float side = sample(SIDE_OFFSET, key);
        float thin = sample(SIDE_WIDTH, key);
        float wave = TAU * key / 15;
        float sweep = cos(wave - 0.92f);
        float spread = cos(wave - 1.36f);
        float beat = cos(TAU * key / 30);
        float flare = Math.max(0, cos(wave - 0.15f));
        float opening = Math.min(1, Math.max(0, (7 - Math.abs(key - 19)) / 3));
        for (int i = 0; i < 2; i++) {
            float sign = i == 0 ? 1 : -1;
            float angle = sign * TAU / 8;
            // The entire strip travels across the chest, including the intersection.
            for (int pass = 0; pass < 2; pass++) {
                float opacity = fade * (pass == 0 ? 1 - opening : opening);
                if (opacity <= 0) {
                    continue;
                }
                int base = pass * 5;
                ribbon(out, rx, rz, y, depth, unit, opacity, angle, base, main, width, 0.021f * sin(wave));
                if (nearby) {
                    ribbon(out, rx, rz, y, depth, unit, opacity, angle, base + 1, main - 8 - 7 * spread,
                            4.6f + 3.4f * spread, -0.033f * sweep);
                }
            }
            ribbon(out, rx, rz, y, depth, unit, fade, angle, 2, side, thin, -0.008f);
            if (nearby) {
                ribbon(out, rx, rz, y, depth, unit, fade, angle, 3, main + 6 + 7 * sweep,
                        4.5f + 2.1f * beat, 0.016f);
            }
            if (nearby && (key > 27 || key < 6)) {
                float k = key > 27 ? key - 30 : key;
                ribbon(out, rx, rz, y, depth, unit, fade, angle, 4, -25 - 1.3f * k,
                        Math.min(10, Math.min((k + 3) * 4, (6 - k) * 2)), -0.012f);
            }

            // The violet strands sweep along each half and wrap back across the lime.
            float c = cos(angle);
            float s = sin(angle);
            float tilt = -0.123f - 0.167f * sweep;
            float off = 3 + 12 * spread;
            for (int half = -1; half <= 1; half += 2) {
                float shift = half * off + sign * (0.30f * main + 13 * sin(wave));
                float x = (half * 119 * c - shift * s) * unit;
                float dy = (half * 119 * s + shift * c) * unit;
                float a = angle + tilt + (half < 0 ? TAU * 0.5f : 0);
                sprite(out, VIOLET, 0, rx, rz, x, y + dy, depth + 0.025f,
                        124 * unit, (72 + 11 * spread) * unit, a,
                        fade * (0.62f + 0.35f * sweep), 0);
                float curve = 0.85f - 0.73f * flare;
                if (nearby) {
                    sprite(out, VIOLET, 1, rx, rz, x, y + dy, depth - 0.025f,
                            132 * unit, 68 * unit, angle + 0.27f * sin(wave + 0.5f) + (half < 0 ? TAU * 0.5f : 0),
                            fade * 0.82f * curve, 0);
                }
            }
        }
    }

    private static void ribbon(FlowSprites out, float rx, float rz, float y, float depth,
                               float unit, float fade, float angle, int shape, float offset,
                               float width, float lean) {
        if (width < 1.2f) {
            return;
        }
        float d = (angle > 0 ? offset : -offset) * unit;
        float alpha = fade * Math.min(1, width / 5.0f);
        float scale = switch (shape) {
            case 0, 5 -> 1.8f;
            case 2, 3, 7 -> 3.1f;
            default -> 2.1f;
        };
        sprite(out, BLADE, shape, rx, rz, -sin(angle) * d, y + cos(angle) * d, depth,
                242 * unit, width * scale * unit, angle + lean, alpha,
                shape == 0 || shape == 5 ? Math.min(0.99f, width / 21) : 0);
    }

    private static void mantle(FlowSprites out, float time, float rx, float rz, float height,
                               float size, float fade, boolean nearby) {
        // Form the broken rim behind the player's silhouette. Each patch warps in place
        // and dissolves independently, leaving open gaps between the bright contours.
        for (int i = 0; i < (nearby ? 12 : 7); i++) {
            float direction = i * 2.39996f;
            float life = time * (0.86f + 0.13f * (i % 4)) + i * 0.37f;
            float age = life - (int) life;
            float beat = age * TAU;
            float angle = direction + 0.27f * sin(time * 3.6f + i);
            float x = (0.63f + 0.043f * sin(beat)) * cos(angle) * size;
            float y = height * (0.49f + 0.442f * sin(angle));
            float radius = size * (0.455f + 0.095f * sin(beat + direction));
            float slope = angle + 0.31f * sin(beat);
            sprite(out, VIOLET, 4 + i % 4, rx, rz, x * 0.87f, y, -0.23f, radius, radius * 1.26f,
                    slope, fade * (0.77f + 0.22f * sin(beat)), 0);

            int frame = ((int) (time * 17) + i * 3) & 7;
            float reach = size * (0.36f + 0.09f * age);
            if (nearby) {
                sprite(out, INK, frame, rx, rz, x * 1.09f, y, -0.15f, reach, reach * 1.24f,
                        slope, fade * 0.94f, 0);
            }
            float strength = Math.min(1, Math.min(age * 5, (1 - age) * 2.8f));
            if (strength > 0.03f) {
                sprite(out, PLASMA, (frame + 3) & 7, rx, rz, x * (0.98f + 0.16f * age),
                        y + size * (age - 0.5f) * 0.22f, -0.065f, reach * 0.84f, reach * 1.12f,
                        slope + direction, fade * strength, nearby ? 0.43f : 0);
            }
        }
    }

    private static void sprite(FlowSprites out, int row, int frame, float rx, float rz,
                               float across, float y, float depth, float w, float h,
                               float angle, float alpha, float glow) {
        float x = rx * across - rz * depth;
        float z = rz * across + rx * depth;
        out.draw(row, frame, x, y, z, w, h, angle, alpha);
        if (glow > 0) {
            out.draw(row + 4, frame, x, y, z, w, h, angle, alpha * glow);
        }
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    private static float cos(float angle) {
        return (float) Math.cos(angle);
    }
}
