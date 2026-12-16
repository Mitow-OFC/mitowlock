#version 150
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
in vec3 Position;
in vec4 Color;
in vec2 UV0;
out vec2 texCoord;
out vec4 tint;
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    // Allow for depth rounding when the same model is drawn a second time.
    gl_Position.z -= 0.000002 * gl_Position.w;
    texCoord = UV0;
    tint = Color;
}
