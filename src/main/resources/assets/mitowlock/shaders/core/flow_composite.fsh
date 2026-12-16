#version 150

uniform sampler2D Sampler0;
out vec4 fragColor;

void main() {
    vec4 aura = texelFetch(Sampler0, ivec2(gl_FragCoord.xy), 0);
    if (aura.a == 0.0) discard;

    // Color already includes all overlapping lights. Keep the softest wisps
    // translucent, but isolate solid cores and dark ink from the background.
    float t = clamp((aura.a - 0.05) / 0.65, 0.0, 1.0);
    float coverage = max(aura.a, t * (2.0 - t));
    vec3 rgb = aura.rgb * (1.0 + 0.2 * (coverage - aura.a));
    fragColor = vec4(rgb, coverage);
}
