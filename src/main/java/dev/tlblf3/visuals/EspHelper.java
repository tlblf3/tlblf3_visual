package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class EspHelper {
    public static boolean shouldOutline(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || e == mc.player) return false;
        if (e instanceof PlayerEntity) return true;
        return ModuleManager.ESP_ITEMS.enabled && e instanceof ItemEntity;
    }

    public static int color(Entity e) {
        return e instanceof PlayerEntity ? 0xFF4040 : 0xFFD040;
    }
}
