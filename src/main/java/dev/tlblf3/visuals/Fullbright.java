package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Клиентский ночной эффект: сервер о нём не знает. */
public final class Fullbright {
    private static boolean applied = false;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) { applied = false; return; }
        if (ModuleManager.FULLBRIGHT.enabled) {
            StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 600) {
                mc.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
            }
            applied = true;
        } else if (applied) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            applied = false;
        }
    }
}
