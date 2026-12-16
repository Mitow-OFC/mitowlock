#version 150
uniform sampler2D Sampler0;
uniform vec4 CpmTint;
in vec2 texCoord;
in vec4 tint;
out vec4 fragColor;
void main() {
    if (texture(Sampler0, texCoord).a < 0.1) discard;
    fragColor = CpmTint.a > 0.0 ? CpmTint : tint;
}
