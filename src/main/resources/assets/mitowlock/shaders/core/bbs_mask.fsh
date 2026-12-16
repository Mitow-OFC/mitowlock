#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 Corner;
uniform vec4 Ink;
out vec4 fragColor;
void main() {
    ivec2 p = ivec2(gl_FragCoord.xy - Corner);
    float z = texelFetch(Sampler1,p,0).r;
    if (z >= texelFetch(Sampler0,p,0).r) discard;
    gl_FragDepth = max(0.0,z-0.0000002);
    fragColor = Ink;
}
