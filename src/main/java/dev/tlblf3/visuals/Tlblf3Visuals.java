package dev.tlblf3.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Tlblf3Visuals implements ClientModInitializer {
    public static final String ID = "tlblf3visuals";

    private static KeyBinding openGui, markerAdd, markerClear;

    @Override
    public void onInitializeClient() {
        ModuleManager.load();

        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of(ID, "main"));
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tlblf3visuals.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        markerAdd = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tlblf3visuals.marker_add", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        markerClear = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tlblf3visuals.marker_clear", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, cat));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) Combat.onAttack(entity);
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) mc.setScreen(new ClickGuiScreen());
            while (markerAdd.wasPressed()) {
                if (mc.player != null) Markers.add(new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            }
            while (markerClear.wasPressed()) Markers.clear();
            Fullbright.tick(mc);
            Combat.tick(mc);
            DamageIndicators.tick(mc);
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(ID, "hud"),
                HudRenderer::render);
    }
}
