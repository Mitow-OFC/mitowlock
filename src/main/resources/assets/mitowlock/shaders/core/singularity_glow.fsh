#version 150

uniform sampler2D Sampler0;
in vec2 texCoord;
in vec4 tint;
out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord) * tint;
    // The light pass stores squared alpha in the 8-bit coverage channel.
    // Ramp RGB in at its first representable step to avoid a circular edge.
    if (fragColor.a < 0.043) discard;
    fragColor.rgb *= smoothstep(0.043, 0.155, fragColor.a);
}
