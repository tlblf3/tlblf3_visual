package dev.tlblf3.visuals.mixin;

import dev.tlblf3.visuals.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Быстрый взмах руки (только визуально, сервер о нём не знает). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void tlblf3$swing(CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.SWING.enabled && (Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(Math.min(cir.getReturnValue(), 4));
        }
    }
}
