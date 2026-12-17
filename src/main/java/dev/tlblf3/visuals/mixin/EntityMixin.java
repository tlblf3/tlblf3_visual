package dev.tlblf3.visuals.mixin;

import dev.tlblf3.visuals.EspHelper;
import dev.tlblf3.visuals.ModuleManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void tlblf3$color(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (ModuleManager.ESP.enabled && EspHelper.shouldOutline(self)) {
            cir.setReturnValue(EspHelper.color(self));
        }
    }
}
