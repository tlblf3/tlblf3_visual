package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/** Снижает нагрузку через настройки игры. Старые значения запоминаются, можно откатить. */
public final class Optimizer {
    private record Snapshot(int view, int sim, ParticlesMode particles, CloudRenderMode clouds,
                            int blend, boolean vsync, int maxFps, boolean shadows, GraphicsMode gfx) {}

    private static Snapshot saved;
    public static boolean active() { return saved != null; }

    public static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        if (saved == null) {
            saved = new Snapshot(o.getViewDistance().getValue(), o.getSimulationDistance().getValue(),
                    o.getParticles().getValue(), o.getCloudRenderMode().getValue(),
                    o.getBiomeBlendRadius().getValue(), o.getEnableVsync().getValue(),
                    o.getMaxFps().getValue(), o.getEntityShadows().getValue(), o.getGraphicsMode().getValue());
        }
        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(6);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);
        o.getEntityShadows().setValue(false);
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.write();
    }

    public static void revert(MinecraftClient mc) {
        if (saved == null) return;
        GameOptions o = mc.options;
        o.getViewDistance().setValue(saved.view());
        o.getSimulationDistance().setValue(saved.sim());
        o.getParticles().setValue(saved.particles());
        o.getCloudRenderMode().setValue(saved.clouds());
        o.getBiomeBlendRadius().setValue(saved.blend());
        o.getEnableVsync().setValue(saved.vsync());
        o.getMaxFps().setValue(saved.maxFps());
        o.getEntityShadows().setValue(saved.shadows());
        o.getGraphicsMode().setValue(saved.gfx());
        o.write();
        saved = null;
    }
}
