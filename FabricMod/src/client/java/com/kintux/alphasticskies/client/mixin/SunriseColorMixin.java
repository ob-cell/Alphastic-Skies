package com.kintux.alphasticskies.client.mixin;

import com.kintux.alphasticskies.client.AlphasticSkiesConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SunriseColorMixin {

    private static final float[][] GLOW_STOPS = {
            {0.00f, 0.02f, 0.01f, 0.02f},
            {0.30f, 0.22f, 0.03f, 0.04f},
            {0.60f, 0.65f, 0.12f, 0.06f},
            {0.85f, 0.95f, 0.42f, 0.12f},
            {1.00f, 1.00f, 0.72f, 0.40f},
    };

    private static final float SKY_TINT_R = 0.16f;
    private static final float SKY_TINT_G = 0.02f;
    private static final float SKY_TINT_B = 0.03f;
    private static final float SKY_TINT_MAX_STRENGTH = 1.0f;

    private static final float STAR_BRIGHTNESS_FLOOR_BONUS = 0.05f;

    private static final float DAY_SATURATION_FADE_END = 0.30f;

    @ModifyConstant(method = "buildStars", constant = @Constant(intValue = 1500))
    private int alphasticskies$moreStars(int original) {
        return AlphasticSkiesConfig.INSTANCE.starCount;
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void alphasticskies$recolorSky(
            ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {

        if (state.starBrightness > 0.0F) {
            float boosted = state.starBrightness * AlphasticSkiesConfig.INSTANCE.starBrightnessBoost + STAR_BRIGHTNESS_FLOOR_BONUS;
            state.starBrightness = Math.min(1.0F, boosted);
        }

        float duskProgress = Math.min(1.0F, state.starBrightness / DAY_SATURATION_FADE_END);
        float saturationMultiplier = lerp(AlphasticSkiesConfig.INSTANCE.daySaturationBoost, 1.0F, duskProgress);
        float brightnessScale = lerp(AlphasticSkiesConfig.INSTANCE.dayBrightnessScale, 1.0F, duskProgress);
        if (saturationMultiplier > 1.001F || brightnessScale < 0.999F) {
            Vector3f sky = saturateColor(state.skyColor, saturationMultiplier);
            state.skyColor = darkenColor(sky, brightnessScale);
        }

        Vector4fc vanillaGlow = state.sunriseAndSunsetColor;
        float t = vanillaGlow.w();
        if (toByte(t) == 0) {
            return;
        }

        float[] glowRgb = sampleGradient(t, GLOW_STOPS);
        state.sunriseAndSunsetColor = new Vector4f(glowRgb[0], glowRgb[1], glowRgb[2], t);

        Vector3fc vanillaSky = state.skyColor;
        float tintStrength = t * SKY_TINT_MAX_STRENGTH;
        state.skyColor = new Vector3f(
                clamp01(lerp(vanillaSky.x(), SKY_TINT_R, tintStrength)),
                clamp01(lerp(vanillaSky.y(), SKY_TINT_G, tintStrength)),
                clamp01(lerp(vanillaSky.z(), SKY_TINT_B, tintStrength)));
    }

    private static int toByte(float v) {
        int i = Math.round(v * 255.0F);
        if (i < 0) return 0;
        if (i > 255) return 255;
        return i;
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }

    private static Vector3f saturateColor(Vector3fc c, float multiplier) {
        float luminance = 0.299F * c.x() + 0.587F * c.y() + 0.114F * c.z();
        return new Vector3f(
                clamp01(luminance + (c.x() - luminance) * multiplier),
                clamp01(luminance + (c.y() - luminance) * multiplier),
                clamp01(luminance + (c.z() - luminance) * multiplier));
    }

    private static Vector3f darkenColor(Vector3fc c, float scale) {
        return new Vector3f(
                clamp01(c.x() * scale),
                clamp01(c.y() * scale),
                clamp01(c.z() * scale));
    }

    private static float[] sampleGradient(float t, float[][] stops) {
        for (int i = 0; i < stops.length - 1; i++) {
            float[] a = stops[i];
            float[] b = stops[i + 1];
            if (t >= a[0] && t <= b[0]) {
                float localT = (t - a[0]) / (b[0] - a[0]);
                return new float[]{
                        lerp(a[1], b[1], localT),
                        lerp(a[2], b[2], localT),
                        lerp(a[3], b[3], localT)
                };
            }
        }
        float[] last = stops[stops.length - 1];
        return new float[]{last[1], last[2], last[3]};
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}