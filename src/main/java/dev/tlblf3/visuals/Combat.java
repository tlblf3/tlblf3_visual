package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayDeque;

/** Только учёт и статистика: комбо, reach, CPS, текущая цель. Ничего не автоматизирует. */
public final class Combat {
    public static int combo;
    public static double lastReach;
    public static LivingEntity lastTarget;
    public static long lastTargetMs;
    public static LivingEntity shownTarget;
    public static float shownHp;

    private static Entity pending;
    private static long pendingMs;
    private static double pendingReach;
    private static long lastHitMs;
    private static int prevHurt;
    private static World lastWorld;

    private static final ArrayDeque<Long> LMB = new ArrayDeque<>();
    private static final ArrayDeque<Long> RMB = new ArrayDeque<>();
    private static boolean lastL, lastR;

    public static int cpsL() { return LMB.size(); }
    public static int cpsR() { return RMB.size(); }

    public static void onAttack(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        pending = e;
        pendingMs = now;
        pendingReach = reach(mc.player.getEyePos(), e.getBoundingBox());
        if (e instanceof LivingEntity le) {
            lastTarget = le;
            lastTargetMs = now;
        }
    }

    private static double reach(Vec3d eye, Box b) {
        double x = MathHelper.clamp(eye.x, b.minX, b.maxX);
        double y = MathHelper.clamp(eye.y, b.minY, b.maxY);
        double z = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
        return eye.distanceTo(new Vec3d(x, y, z));
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        long now = System.currentTimeMillis();

        if (mc.world != lastWorld) {
            lastWorld = mc.world;
            combo = 0; lastTarget = null; pending = null; shownTarget = null;
        }

        boolean l = mc.options.attackKey.isPressed();
        if (l && !lastL) LMB.add(now);
        lastL = l;
        boolean r = mc.options.useKey.isPressed();
        if (r && !lastR) RMB.add(now);
        lastR = r;
        while (!LMB.isEmpty() && now - LMB.peekFirst() > 1000) LMB.pollFirst();
        while (!RMB.isEmpty() && now - RMB.peekFirst() > 1000) RMB.pollFirst();

        int hurt = mc.player.hurtTime;
        if (hurt > 0 && prevHurt == 0) combo = 0;
        prevHurt = hurt;

        if (pending instanceof LivingEntity t) {
            if (now - pendingMs > 400) {
                pending = null;
            } else if (t.hurtTime > 0) {
                combo++;
                lastReach = pendingReach;
                lastHitMs = now;
                pending = null;
            }
        }
        if (combo > 0 && now - lastHitMs > 4000) combo = 0;
    }
}
