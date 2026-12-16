#version 150

uniform sampler2D Sampler0;
in vec2 texCoord;
in vec4 tint;
out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord) * tint;
    if (fragColor.a < 0.002) discard;
}
