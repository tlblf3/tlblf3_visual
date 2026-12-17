package dev.tlblf3.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class HudRenderer {
    private static final double RANGE = 96;
    private static final int WHITE = 0xFFFFFFFF;
    private static final Item[] TRACKED = {
            Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE, Items.ENDER_PEARL,
            Items.CHORUS_FRUIT, Items.SHIELD, Items.TOTEM_OF_UNDYING
    };

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Anim.beginFrame();

        float tp = counter.getTickProgress(true);
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        worldOverlays(ctx, mc, tp, w, h);

        int left = 6, right = 30;
        if (ModuleManager.INFO.enabled) left = info(ctx, mc, left);
        if (ModuleManager.MARKERS.enabled) left = markers(ctx, mc, tp, w, h, left);
        if (ModuleManager.COMBO.enabled) left = combo(ctx, mc, left);
        if (ModuleManager.COOLDOWNS.enabled) right = cooldowns(ctx, mc, tp, w, right);
        if (ModuleManager.EFFECTS.enabled) right = effects(ctx, mc, w, right);
        if (ModuleManager.COUNTERS.enabled) right = counters(ctx, mc, w, right);
        if (ModuleManager.ARMOR.enabled) armor(ctx, mc, w, h);
        if (ModuleManager.KEYS.enabled || ModuleManager.CPS.enabled) keystrokes(ctx, mc, h);
        if (ModuleManager.TARGET.enabled) target(ctx, mc, w, h);
        if (ModuleManager.CD_INDICATOR.enabled) cooldownIndicator(ctx, mc, w, h);
    }

    // ---------- мир: tracers, nametags, цифры урона ----------
    private static void worldOverlays(DrawContext ctx, MinecraftClient mc, float tp, int w, int h) {
        if (ModuleManager.TRACERS.enabled || ModuleManager.NAMETAGS.enabled) {
            for (AbstractClientPlayerEntity pl : mc.world.getPlayers()) {
                if (pl == mc.player || pl.isDead()) continue;
                float dist = mc.player.distanceTo(pl);
                if (dist > RANGE) continue;
                Vec3d base = pl.getLerpedPos(tp);

                if (ModuleManager.TRACERS.enabled) {
                    float[] s = Projector.project(mc, base.add(0, pl.getHeight() / 2.0, 0), tp, w, h);
                    if (s != null) line(ctx, w / 2f, h / 2f, s[0], s[1], 0xAAFF4040);
                }
                if (ModuleManager.NAMETAGS.enabled) {
                    float[] s = Projector.project(mc, base.add(0, pl.getHeight() + 0.45, 0), tp, w, h);
                    if (s != null) {
                        float hp = pl.getHealth() + pl.getAbsorptionAmount();
                        String t = pl.getName().getString() + "  " + Math.round(hp) + "HP  " + Math.round(dist) + "m";
                        int tw = mc.textRenderer.getWidth(t);
                        int x = Math.round(s[0]) - tw / 2;
                        int y = Math.round(s[1]) - 10;
                        ctx.fill(x - 2, y - 2, x + tw + 2, y + 10, 0x90000000);
                        ctx.drawTextWithShadow(mc.textRenderer, t, x, y, hpColor(hp));
                    }
                }
            }
        }
        if (ModuleManager.DAMAGE.enabled) DamageIndicators.render(ctx, mc, tp, w, h);
    }

    // ---------- левая колонка ----------
    private static int info(DrawContext ctx, MinecraftClient mc, int y) {
        String ping = "";
        var nh = mc.getNetworkHandler();
        if (nh != null) {
            var e = nh.getPlayerListEntry(mc.player.getUuid());
            if (e != null) ping = e.getLatency() + "ms  ";
        }
        String t = "FPS " + mc.getCurrentFps() + "  " + ping + "XYZ "
                + (int) Math.floor(mc.player.getX()) + " " + (int) Math.floor(mc.player.getY()) + " "
                + (int) Math.floor(mc.player.getZ());
        ctx.drawTextWithShadow(mc.textRenderer, t, 6, y, WHITE);
        return y + 12;
    }

    private static int markers(DrawContext ctx, MinecraftClient mc, float tp, int w, int h, int y) {
        long now = System.currentTimeMillis();
        for (Markers.Marker m : Markers.LIST) {
            long sec = (now - m.createdMs()) / 1000;
            String time = String.format("%02d:%02d", sec / 60, sec % 60);
            Vec3d p = m.pos();
            double d = Math.sqrt(mc.player.squaredDistanceTo(p.x, p.y, p.z));
            String line = m.name() + "  " + Math.round(p.x) + " " + Math.round(p.y) + " " + Math.round(p.z)
                    + "  " + Math.round(d) + "m  " + time;
            ctx.drawTextWithShadow(mc.textRenderer, line, 6, y, 0xFF80FFC0);
            y += 11;
            float[] s = Projector.project(mc, p.add(0, 1, 0), tp, w, h);
            if (s != null) {
                String t = m.name() + " " + Math.round(d) + "m " + time;
                int tw = mc.textRenderer.getWidth(t);
                ctx.drawTextWithShadow(mc.textRenderer, t, Math.round(s[0]) - tw / 2, Math.round(s[1]), 0xFF80FFC0);
            }
        }
        return y;
    }

    private static int combo(DrawContext ctx, MinecraftClient mc, int y) {
        if (Combat.combo > 0) {
            ctx.drawTextWithShadow(mc.textRenderer, "Combo: " + Combat.combo, 6, y, 0xFFFFC040);
            y += 11;
        }
        if (Combat.lastReach > 0) {
            ctx.drawTextWithShadow(mc.textRenderer, String.format("Reach: %.2f", Combat.lastReach), 6, y, 0xFFB0D0FF);
            y += 11;
        }
        return y;
    }

    // ---------- правая колонка ----------
    private static int cooldowns(DrawContext ctx, MinecraftClient mc, float tp, int w, int y) {
        int x = w - 120;
        for (Item item : TRACKED) {
            ItemStack st = new ItemStack(item);
            float prog = mc.player.getItemCooldownManager().getCooldownProgress(st, tp);
            if (prog <= 0f) continue;
            ctx.fill(x - 2, y - 2, x + 118, y + 18, 0x90000000);
            ctx.drawItem(st, x, y);
            ctx.fill(x + 20, y + 6, x + 110, y + 10, 0xFF303030);
            ctx.fill(x + 20, y + 6, x + 20 + Math.round(90 * prog), y + 10, 0xFFFFC040);
            y += 22;
        }
        return y;
    }

    private static int effects(DrawContext ctx, MinecraftClient mc, int w, int y) {
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            if (ModuleManager.FULLBRIGHT.enabled && e.getEffectType().equals(StatusEffects.NIGHT_VISION)) continue;
            String name = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1);
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "inf" : String.format("%d:%02d", sec / 60, sec % 60);
            String t = name + "  " + time;
            int tw = mc.textRenderer.getWidth(t);
            int color = (!e.isInfinite() && sec < 10) ? 0xFFFF6060 : WHITE;
            ctx.drawTextWithShadow(mc.textRenderer, t, w - tw - 6, y, color);
            y += 11;
        }
        return y + 4;
    }

    private static int counters(DrawContext ctx, MinecraftClient mc, int w, int y) {
        PlayerInventory inv = mc.player.getInventory();
        Object[][] rows = {
                {Items.TOTEM_OF_UNDYING, count(inv, Items.TOTEM_OF_UNDYING)},
                {Items.ENDER_PEARL, count(inv, Items.ENDER_PEARL)},
                {Items.GOLDEN_APPLE, count(inv, Items.GOLDEN_APPLE) + count(inv, Items.ENCHANTED_GOLDEN_APPLE)},
                {Items.SPLASH_POTION, count(inv, Items.SPLASH_POTION)},
        };
        for (Object[] r : rows) {
            int n = (Integer) r[1];
            ctx.drawItem(new ItemStack((Item) r[0]), w - 40, y);
            ctx.drawTextWithShadow(mc.textRenderer, "x" + n, w - 22, y + 5, n == 0 ? 0xFFFF6060 : WHITE);
            y += 18;
        }
        return y;
    }

    private static int count(PlayerInventory inv, Item item) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    // ---------- броня ----------
    private static void armor(DrawContext ctx, MinecraftClient mc, int w, int h) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int y = h - 100;
        boolean blink = (System.currentTimeMillis() / 300) % 2 == 0;
        for (EquipmentSlot slot : slots) {
            ItemStack st = mc.player.getEquippedStack(slot);
            if (st.isEmpty()) continue;
            ctx.drawItem(st, w - 24, y);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float ratio = (float) left / st.getMaxDamage();
                int color = ratio < 0.15f ? (blink ? 0xFFFF4040 : 0xFF802020)
                        : ratio < 0.5f ? 0xFFFFD040 : 0xFF60FF60;
                String t = Integer.toString(left);
                ctx.drawTextWithShadow(mc.textRenderer, t, w - 28 - mc.textRenderer.getWidth(t), y + 5, color);
            }
            y += 18;
        }
    }

    // ---------- клавиши и CPS ----------
    private static void keystrokes(DrawContext ctx, MinecraftClient mc, int h) {
        int x = 8, y = h - 100;
        var o = mc.options;
        if (ModuleManager.KEYS.enabled) {
            key(ctx, mc, x + 20, y, 18, 18, "W", o.forwardKey.isPressed());
            key(ctx, mc, x, y + 20, 18, 18, "A", o.leftKey.isPressed());
            key(ctx, mc, x + 20, y + 20, 18, 18, "S", o.backKey.isPressed());
            key(ctx, mc, x + 40, y + 20, 18, 18, "D", o.rightKey.isPressed());
            key(ctx, mc, x, y + 40, 58, 14, "SPACE", o.jumpKey.isPressed());
            y += 58;
        }
        if (ModuleManager.CPS.enabled) {
            ctx.drawTextWithShadow(mc.textRenderer, "CPS " + Combat.cpsL() + " | " + Combat.cpsR(), x, y, WHITE);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, int hh, String label, boolean down) {
        ctx.fill(x, y, x + w, y + hh, down ? 0xB0FFFFFF : 0x80000000);
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawText(mc.textRenderer, label, x + (w - tw) / 2, y + (hh - 8) / 2, down ? 0xFF000000 : WHITE, false);
    }

    // ---------- цель ----------
    private static void target(DrawContext ctx, MinecraftClient mc, int w, int h) {
        Entity cur = mc.targetedEntity;
        LivingEntity t = null;
        if (cur instanceof LivingEntity le) {
            t = le;
        } else if (Combat.lastTarget != null && Combat.lastTarget.isAlive()
                && System.currentTimeMillis() - Combat.lastTargetMs < 4000) {
            t = Combat.lastTarget;
        }
        if (t == null) { Combat.shownTarget = null; return; }

        float hp = t.getHealth() + t.getAbsorptionAmount();
        float max = Math.max(1f, t.getMaxHealth());
        if (Combat.shownTarget != t) { Combat.shownTarget = t; Combat.shownHp = hp; }
        Combat.shownHp = Anim.approach(Combat.shownHp, hp, 8f);

        int x = w / 2 + 30, y = h / 2 + 24;
        ctx.fill(x, y, x + 110, y + 30, 0x90000000);
        ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 4, y + 4, WHITE);
        float ratio = MathHelper.clamp(Combat.shownHp / max, 0f, 1f);
        ctx.fill(x + 4, y + 17, x + 106, y + 23, 0xFF303030);
        ctx.fill(x + 4, y + 17, x + 4 + Math.round(102 * ratio), y + 23, hpColor(Combat.shownHp));
        ctx.drawText(mc.textRenderer, Math.round(hp) + " HP", x + 4, y + 24 - 1, 0xFFC0C0C0, false);
    }

    // ---------- кулдаун удара и подсказка CRIT ----------
    private static void cooldownIndicator(DrawContext ctx, MinecraftClient mc, int w, int h) {
        PlayerEntity p = mc.player;
        float cd = p.getAttackCooldownProgress(0f);
        int x = w / 2 - 16, y = h / 2 + 10;
        ctx.fill(x, y, x + 32, y + 2, 0x90000000);
        ctx.fill(x, y, x + Math.round(32 * cd), y + 2, cd >= 0.9f ? 0xFF60FF60 : 0xFFFFC040);

        boolean falling = !p.isOnGround() && p.getVelocity().y < 0 && !p.isClimbing()
                && !p.isTouchingWater() && !p.hasVehicle();
        if (falling) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "CRIT", w / 2, y + 5,
                    cd >= 0.9f ? 0xFF60FF60 : 0xFFFFC040);
        }
    }

    // ---------- утилиты ----------
    private static int hpColor(float hp) {
        if (hp >= 14) return 0xFF60FF60;
        if (hp >= 7) return 0xFFFFD040;
        return 0xFFFF5050;
    }

    private static void line(DrawContext c, float x1, float y1, float x2, float y2, int color) {
        float dx = x2 - x1, dy = y2 - y1;
        int len = Math.round((float) Math.sqrt(dx * dx + dy * dy));
        if (len < 1) return;
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate(x1, y1);
        m.rotate((float) Math.atan2(dy, dx));
        c.fill(0, 0, len, 1, color);
        m.popMatrix();
    }
}
