package dev.tlblf3.visuals.mixin;

import dev.tlblf3.visuals.EspHelper;
import dev.tlblf3.visuals.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void tlblf3$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ModuleManager.ESP.enabled && EspHelper.shouldOutline(entity)) {
            cir.setReturnValue(true);
        }
    }
}
