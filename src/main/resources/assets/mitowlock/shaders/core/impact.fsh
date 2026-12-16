#version 150
uniform sampler2D Sampler0;
uniform float Strength;
out vec4 fragColor;
void main(){
    vec3 original=texelFetch(Sampler0,ivec2(gl_FragCoord.xy),0).rgb;
    float l=dot(original,vec3(0.299,0.587,0.114));
    float ink=smoothstep(.43,.47,l);
    fragColor=vec4(mix(original,vec3(Strength<0.0?1.0-ink:ink),abs(Strength)),1.0);
}
