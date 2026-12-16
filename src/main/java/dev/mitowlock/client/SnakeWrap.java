package dev.mitowlock.client;

/**
 * Folds the existing 2D Snake strips around the torso. Both faces use the same
 * local X/Y coordinates and meet at the same two side seams, even as the
 * intersection slides. Reused on the render thread, including in the inventory.
 */
final class SnakeWrap implements FlowSprites {
    interface Sink {
        void stripVertex(int row, int column, float x, float y, float z, float u, float v, float opacity);
    }

    private final Sink sink;
    private final Edge left = new Edge();
    private final Edge right = new Edge();
    private final Edge bend = new Edge();
    private final Edge corner = new Edge();
    private final Edge rim = new Edge();
    private final Edge seam = new Edge();
    private float cos, sin, viewX, viewZ, size, center;
    private boolean nearby;
    private int row, column;

    SnakeWrap(Sink sink) {
        this.sink = sink;
    }

    void begin(float yaw, float height, float eyeX, float eyeZ, boolean nearby) {
        cos = (float) Math.cos(yaw);
        sin = (float) Math.sin(yaw);
        float length = (float) Math.hypot(eyeX, eyeZ);
        viewX = length < 0.001f ? 0 : (cos * eyeX + sin * eyeZ) / length;
        viewZ = length < 0.001f ? 1 : (cos * eyeZ - sin * eyeX) / length;
        center = height * 0.54f;
        size = Math.min(1, height / 1.8f);
        this.nearby = nearby;
    }

    @Override
    public void draw(int row, int column, float x, float y, float depth,
                     float width, float height, float angle, float opacity) {
        this.row = row;
        this.column = column;
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        float ax = width * c, ay = width * s;
        float bx = -height * s, by = height * c;
        // Violet strands cover just one arm of the X and always point outwards.
        boolean strand = row == 1;
        float start = strand ? -1 : -0.71f;
        float end = strand ? 0.44f : 0.71f;
        float z = depth * size;
        left.set(x + ax * start, y + ay * start, z, bx, by, start, 0, 1);
        right.set(x + ax * end, y + ay * end, z, bx, by, end, 0, 1);
        pair(left, right, opacity);
        if (!strand) {
            turn(left, x, y, -ax, -ay, -1, opacity);
        }
        turn(right, x, y, ax, ay, 1, opacity);
    }

    private void turn(Edge inner, float x, float y, float ax, float ay, int direction, float opacity) {
        float side = Math.signum(ax);
        float vertical = Math.signum(ay);
        boolean strand = row == 1;
        float t = strand ? 0.69f : 0.83f;
        float tipX = x + t * ax;
        float tipY = y + t * ay;
        // Carry the width across the corner as a vertical cross-section. Keep
        // the ends clear of the arms, including when the wearer crouches.
        float radius = 0.50f + 0.072f * size;
        float rise = 0.069f * size * vertical;
        float tipWidth = Math.copySign((float) Math.hypot(inner.bx, inner.by), inner.by);
        float seamY = tipY + rise;
        if (strand) {
            seamY += 0.53f * (center + vertical * 0.43f * size - seamY);
        }
        float layer = inner.z - 0.39f * size;
        seam.set(side * (radius + layer), seamY, 0, 0, tipWidth,
                direction * (strand ? 0.55f : 0.73f), side, 0);
        if (!nearby) {
            pair(inner, seam, opacity);
            return;
        }
        bend.set(tipX, tipY, inner.z * 0.92f, inner.bx, inner.by, direction * t, side * 0.43f, 0.9f);
        float outside = side * (radius + layer);
        corner.set(tipX * 0.7f + outside * 0.3f, tipY * 0.52f + seamY * 0.48f,
                inner.z * 0.73f, inner.bx * 0.58f, inner.by * 0.6f + tipWidth * 0.4f,
                direction * (strand ? 0.78f : 0.87f), side * 0.84f, 0.18f);
        rim.set(tipX * 0.14f + outside * 0.86f, tipY * 0.14f + seamY * 0.86f,
                inner.z * 0.4f, inner.bx * 0.19f, inner.by * 0.2f + tipWidth * 0.8f,
                direction * (strand ? 0.68f : 0.81f), side, 0.08f);
        pair(inner, bend, opacity);
        pair(bend, corner, opacity);
        pair(corner, rim, opacity);
        pair(rim, seam, opacity);
    }

    private void pair(Edge a, Edge b, float opacity) {
        // Fade the far side, so the rear X cannot double the glow along the
        // silhouette. The two halves have equal opacity where z reaches zero.
        for (int face = 1; face >= -1; face -= 2) {
            float start = opacity * visibility(a, face);
            float end = opacity * visibility(b, face);
            if (start + end < 0.004f) {
                continue;
            }
            vertex(a, face, -1, start);
            vertex(b, face, -1, end);
            vertex(b, face, 1, end);
            vertex(a, face, 1, start);
        }
    }

    private float visibility(Edge edge, int face) {
        float dot = edge.nx * viewX + edge.nz * viewZ * face;
        return Math.min(1, Math.max(0, (dot - 0.1f) * 2.2f));
    }

    private void vertex(Edge e, int face, int sign, float alpha) {
        float x = e.x + sign * e.bx;
        float z = face * e.z;
        sink.stripVertex(row, column, cos * x - sin * z, e.y + sign * e.by, sin * x + cos * z,
                e.u, sign < 0 ? 1 : 0, alpha);
    }

    private static final class Edge {
        float x, y, z, bx, by, u, nx, nz;

        void set(float x, float y, float z, float bx, float by, float t, float nx, float nz) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.bx = bx;
            this.by = by;
            this.u = (1 + t) * 0.5f;
            this.nx = nx;
            this.nz = nz;
        }
    }
}
