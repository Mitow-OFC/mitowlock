package dev.mitowlock.client;

@FunctionalInterface
interface FlowSprites {
    void draw(int row, int column, float x, float y, float z,
              float halfWidth, float halfHeight, float angle, float opacity);
}
