#version 330
#moj_import <minecraft:dynamictransforms.glsl>

in float twinkle;
out vec4 fragColor;

void main() {
    fragColor = vec4(ColorModulator.rgb * twinkle, ColorModulator.a);
}   