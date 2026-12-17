package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Проекция мировых координат на HUD. Точна от первого лица. */
public final class Projector {
    /** @return {x, y} в scaled-координатах GUI или null, если точка за спиной. */
    public static float[] project(MinecraftClient mc, Vec3d world, float tp, int w, int h) {
        PlayerEntity p = mc.player;
        if (p == null) return null;

        Vec3d eye = p.getLerpedPos(tp).add(0, p.getStandingEyeHeight(), 0);
        double dx = world.x - eye.x, dy = world.y - eye.y, dz = world.z - eye.z;

        double yaw = Math.toRadians(p.getYaw(tp));
        double pitch = Math.toRadians(p.getPitch(tp));

        double fx = -Math.sin(yaw) * Math.cos(pitch);
        double fy = -Math.sin(pitch);
        double fz = Math.cos(yaw) * Math.cos(pitch);

        double rx = -Math.cos(yaw), ry = 0, rz = -Math.sin(yaw);

        double ux = ry * fz - rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy - ry * fx;

        double depth = dx * fx + dy * fy + dz * fz;
        if (depth < 0.05) return null;

        double sx = dx * rx + dy * ry + dz * rz;
        double sy = dx * ux + dy * uy + dz * uz;

        double fov = Math.toRadians(mc.options.getFov().getValue());
        double scale = (h / 2.0) / Math.tan(fov / 2.0);

        float x = (float) (w / 2.0 + sx / depth * scale);
        float y = (float) (h / 2.0 - sy / depth * scale);
        return new float[]{x, y};
    }
}
