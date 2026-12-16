#version 150
uniform sampler2D Sampler0;
out vec4 fragColor;

float emptyAt(ivec2 p, ivec2 limit) {
    return 1.0 - step(0.001, texelFetch(Sampler0, clamp(p, ivec2(0), limit), 0).a);
}

void main() {
    ivec2 p = ivec2(gl_FragCoord.xy);
    vec4 skin = texelFetch(Sampler0, p, 0);
    if (skin.a < 0.001) discard;
    // Draw inside visible skin only. Abutting body parts form a single silhouette.
    ivec2 lim = textureSize(Sampler0, 0) - 1;
    float sides = emptyAt(p+ivec2(1,0),lim) + emptyAt(p-ivec2(1,0),lim)
                + emptyAt(p+ivec2(0,1),lim) + emptyAt(p-ivec2(0,1),lim);
    float corners = emptyAt(p+ivec2(1,1),lim) + emptyAt(p-ivec2(1,1),lim)
                  + emptyAt(p+ivec2(1,-1),lim) + emptyAt(p-ivec2(1,-1),lim);
    // A single missing depth sample inside a moving face is not a contour.
    if (sides + corners < 2.0) discard;
    float a = skin.a * 0.94 * min(1.0, (sides + corners - 1.0) * 0.5);
    fragColor = vec4(skin.rgb * a, a);
}
