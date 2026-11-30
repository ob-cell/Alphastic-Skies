#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform GradeConfig {
    float VignetteStrength;
    float VignetteRadius;
    float Saturation;
    float Contrast;
    vec3 ShadowTint;
    vec3 HighlightTint;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 baseColor = texture(InSampler, texCoord);
    vec3 color = baseColor.rgb;

    // --- Vignette ---
    vec2 centered = texCoord - vec2(0.5);
    centered.x *= OutSize.x / OutSize.y; // correct for aspect ratio so it's circular, not oval
    float dist = length(centered);
    float vignette = smoothstep(VignetteRadius, VignetteRadius - 0.35, dist);
    vignette = mix(1.0 - VignetteStrength, 1.0, vignette);

    // --- Saturation ---
    float luminance = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(luminance), color, Saturation);

    // --- Contrast ---
    color = (color - 0.5) * Contrast + 0.5;

    // --- Split tone: cool shadows, warm highlights (classic cinematic grade) ---
    color = mix(color * ShadowTint, color * HighlightTint, clamp(luminance, 0.0, 1.0));

    color *= vignette;

    fragColor = vec4(clamp(color, 0.0, 1.0), baseColor.a);
}
