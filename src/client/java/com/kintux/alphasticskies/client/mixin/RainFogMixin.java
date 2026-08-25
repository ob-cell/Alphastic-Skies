package com.kintux.alphasticskies.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(AtmosphericFogEnvironment.class)
public class RainFogMixin {


    private static final float EXTRA_FOG_START_REDUCTION = 55.0F;
    private static final float EXTRA_FOG_END_REDUCTION = 90.0F;

    // Don't let fog collapse to an unusably short distance regardless of settings.
    private static final float MIN_FOG_END = 28.0F;
    private static final float MIN_FOG_SPAN = 8.0F;


    private static final float DESATURATION_STRENGTH = 0.35F;


    private static final float TINT_R = 0.55F;
    private static final float TINT_G = 0.62F;
    private static final float TINT_B = 0.68F;
    private static final float TINT_STRENGTH = 0.30F;

    private static float smoothstep(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void alphasticskies$cinematicRainDistance(
            FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker, CallbackInfo ci) {

        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        float rainLevel = level.getRainLevel(partialTicks); // 0 = clear, 1 = full rain
        if (rainLevel <= 0.0F) {
            return;
        }

        float eased = smoothstep(rainLevel);

        fog.environmentalStart = fog.environmentalStart - EXTRA_FOG_START_REDUCTION * eased;
        fog.environmentalEnd = fog.environmentalEnd - EXTRA_FOG_END_REDUCTION * eased;

        // Safety clamps so heavy rain never makes fog nonsensically close or inverted.
        fog.environmentalEnd = Math.max(MIN_FOG_END, fog.environmentalEnd);
        fog.environmentalStart = Mth.clamp(fog.environmentalStart, 0.0F, fog.environmentalEnd - MIN_FOG_SPAN);
    }

    @Inject(method = "getBaseColor", at = @At("RETURN"), cancellable = true)
    private void alphasticskies$cinematicRainColor(
            ClientLevel level, Camera camera, int renderDistance, float partialTicks, CallbackInfoReturnable<Integer> cir) {

        float rainLevel = level.getRainLevel(partialTicks);
        if (rainLevel <= 0.0F) {
            return;
        }

        int vanillaColor = cir.getReturnValue();
        float r = ARGB.redFloat(vanillaColor);
        float g = ARGB.greenFloat(vanillaColor);
        float b = ARGB.blueFloat(vanillaColor);

        float eased = smoothstep(rainLevel);

        
        float luminance = 0.299F * r + 0.587F * g + 0.114F * b;
        float desat = DESATURATION_STRENGTH * eased;
        r = lerp(r, luminance, desat);
        g = lerp(g, luminance, desat);
        b = lerp(b, luminance, desat);

        
        float tint = TINT_STRENGTH * eased;
        r = lerp(r, TINT_R, tint);
        g = lerp(g, TINT_G, tint);
        b = lerp(b, TINT_B, tint);

        int alpha = (vanillaColor >>> 24) & 0xFF;
        int newColor = (alpha << 24) | (toByte(r) << 16) | (toByte(g) << 8) | toByte(b);
        cir.setReturnValue(newColor);
    }

    private static int toByte(float v) {
        int i = Math.round(Mth.clamp(v, 0.0F, 1.0F) * 255.0F);
        return i;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}