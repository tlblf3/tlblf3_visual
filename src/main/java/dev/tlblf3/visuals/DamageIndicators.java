package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Всплывающие цифры урона над игроками. */
public final class DamageIndicators {
    private record Floater(Vec3d pos, String text, long born) {}

    private static final Map<UUID, Float> LAST = new HashMap<>();
    private static final List<Floater> LIST = new ArrayList<>();
    private static World world;
    private static final long LIFE = 1200;

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) { LAST.clear(); LIST.clear(); return; }
        if (mc.world != world) { world = mc.world; LAST.clear(); LIST.clear(); }
        if (!ModuleManager.DAMAGE.enabled) return;
        long now = System.currentTimeMillis();
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            Float prev = LAST.put(p.getUuid(), hp);
            if (prev != null && prev - hp >= 0.5f) {
                LIST.add(new Floater(new Vec3d(p.getX(), p.getY() + p.getHeight(), p.getZ()),
                        String.format("-%.1f", prev - hp), now));
            }
        }
    }

    public static void render(DrawContext ctx, MinecraftClient mc, float tp, int w, int h) {
        long now = System.currentTimeMillis();
        LIST.removeIf(f -> now - f.born() > LIFE);
        for (Floater f : LIST) {
            long age = now - f.born();
            Vec3d p = f.pos().add(0, 0.8 * age / 1000.0, 0);
            float[] s = Projector.project(mc, p, tp, w, h);
            if (s == null) continue;
            int alpha = (int) (255 * (1.0 - (double) age / LIFE));
            if (alpha < 10) continue;
            int tw = mc.textRenderer.getWidth(f.text());
            ctx.drawTextWithShadow(mc.textRenderer, f.text(),
                    Math.round(s[0]) - tw / 2, Math.round(s[1]), (alpha << 24) | 0xFF5050);
        }
    }
}
