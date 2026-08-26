package com.kintux.alphasticskies.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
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

    private static final int NEW_STAR_COUNT = 6000;


    private static final float STAR_BRIGHTNESS_BOOST = 1.8f;
    private static final float STAR_BRIGHTNESS_FLOOR_BONUS = 0.05f;


    private static final float DAY_SATURATION_BOOST = 1.9f;

    private static final float DAY_SATURATION_FADE_END = 0.30f;

    private static final float DAY_BRIGHTNESS_SCALE = 0.72f;

    @ModifyConstant(method = "buildStars", constant = @Constant(intValue = 1500))
    private int alphasticskies$moreStars(int original) {
        return NEW_STAR_COUNT;
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void alphasticskies$recolorSky(
            ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {

   
        if (state.starBrightness > 0.0F) {
            float boosted = state.starBrightness * STAR_BRIGHTNESS_BOOST + STAR_BRIGHTNESS_FLOOR_BONUS;
            state.starBrightness = Math.min(1.0F, boosted);
        }

       
        float duskProgress = Math.min(1.0F, state.starBrightness / DAY_SATURATION_FADE_END);
        float saturationMultiplier = lerp(DAY_SATURATION_BOOST, 1.0F, duskProgress);
        float brightnessScale = lerp(DAY_BRIGHTNESS_SCALE, 1.0F, duskProgress);
        if (saturationMultiplier > 1.001F || brightnessScale < 0.999F) {
            state.skyColor = saturateColor(state.skyColor, saturationMultiplier);
            state.skyColor = darkenColor(state.skyColor, brightnessScale);
        }

        int vanillaGlowColor = state.sunriseAndSunsetColor;
        int alpha8 = (vanillaGlowColor >>> 24) & 0xFF;
        if (alpha8 == 0) {
            return; 
        }

        float t = alpha8 / 255.0F;

        
        float[] glowRgb = sampleGradient(t, GLOW_STOPS);
        int a = alpha8;
        int r = toByte(glowRgb[0]);
        int g = toByte(glowRgb[1]);
        int b = toByte(glowRgb[2]);
        state.sunriseAndSunsetColor = (a << 24) | (r << 16) | (g << 8) | b;

        
        int vanillaSky = state.skyColor;
        float vr = ((vanillaSky >> 16) & 0xFF) / 255.0F;
        float vg = ((vanillaSky >> 8) & 0xFF) / 255.0F;
        float vb = (vanillaSky & 0xFF) / 255.0F;

        float tintStrength = t * SKY_TINT_MAX_STRENGTH;
        float nr = lerp(vr, SKY_TINT_R, tintStrength);
        float ng = lerp(vg, SKY_TINT_G, tintStrength);
        float nb = lerp(vb, SKY_TINT_B, tintStrength);

        int skyAlpha = (vanillaSky >>> 24) & 0xFF;
        state.skyColor = (skyAlpha << 24) | (toByte(nr) << 16) | (toByte(ng) << 8) | toByte(nb);
    }

    private static int toByte(float v) {
        int i = Math.round(v * 255.0F);
        if (i < 0) return 0;
        if (i > 255) return 255;
        return i;
    }

    private static int saturateColor(int color, float multiplier) {
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        float luminance = 0.299F * r + 0.587F * g + 0.114F * b;
        float nr = luminance + (r - luminance) * multiplier;
        float ng = luminance + (g - luminance) * multiplier;
        float nb = luminance + (b - luminance) * multiplier;

        int alpha = (color >>> 24) & 0xFF;
        return (alpha << 24) | (toByte(nr) << 16) | (toByte(ng) << 8) | toByte(nb);
    }

    private static int darkenColor(int color, float scale) {
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        int alpha = (color >>> 24) & 0xFF;
        return (alpha << 24) | (toByte(r * scale) << 16) | (toByte(g * scale) << 8) | toByte(b * scale);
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