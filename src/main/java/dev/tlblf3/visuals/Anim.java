package dev.tlblf3.visuals;

/** Плавные анимации HUD (экспоненциальное сглаживание). Если модуль выключен, значения меняются мгновенно. */
public final class Anim {
    private static long last = System.nanoTime();
    private static float dt = 0.016f;

    public static void beginFrame() {
        long n = System.nanoTime();
        dt = Math.min(0.1f, (n - last) / 1e9f);
        last = n;
    }

    public static float approach(float cur, float target, float speed) {
        if (!ModuleManager.HUD_ANIM.enabled) return target;
        return cur + (target - cur) * (1f - (float) Math.exp(-speed * dt));
    }
}
