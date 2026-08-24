#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:globals.glsl>

in vec3 Position;
out float twinkle;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    float seed = fract(sin(dot(Position, vec3(12.9898, 78.233, 45.164))) * 43758.5453);
    float flicker = fract(sin((floor(GameTime * 15.0 + seed * 100.0))) * 91245.372);
    twinkle = 0.32 + 0.45 * flicker;
}