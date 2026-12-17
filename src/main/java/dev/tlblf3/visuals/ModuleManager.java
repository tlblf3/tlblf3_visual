package dev.tlblf3.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public final class ModuleManager {
    // Визуал
    public static final Module ESP = new Module("esp", "ESP", true);
    public static final Module ESP_ITEMS = new Module("esp_items", "ESP: предметы", true);
    public static final Module TRACERS = new Module("tracers", "Tracers", true);
    public static final Module NAMETAGS = new Module("nametags", "Nametags", true);
    public static final Module FULLBRIGHT = new Module("fullbright", "Fullbright", false);
    public static final Module DAMAGE = new Module("damage", "Индикаторы урона", true);
    public static final Module SWING = new Module("swing", "Быстрый взмах", false);
    // HUD / PvP
    public static final Module ARMOR = new Module("armor", "Armor HUD", true);
    public static final Module EFFECTS = new Module("effects", "Эффекты", true);
    public static final Module CPS = new Module("cps", "CPS", true);
    public static final Module KEYS = new Module("keys", "Keystrokes", true);
    public static final Module COMBO = new Module("combo", "Combo / Reach", true);
    public static final Module TARGET = new Module("target", "Target HUD", true);
    public static final Module COUNTERS = new Module("counters", "Счётчики предметов", true);
    public static final Module CD_INDICATOR = new Module("cd_indicator", "Кулдаун удара / CRIT", true);
    public static final Module INFO = new Module("info", "Инфо: FPS/пинг/XYZ", true);
    public static final Module COOLDOWNS = new Module("cooldowns", "Кулдауны предметов", true);
    public static final Module MARKERS = new Module("markers", "Метки событий", true);
    public static final Module HUD_ANIM = new Module("hud_anim", "Анимации HUD", true);

    public static final List<Module> ALL = List.of(
            ESP, ESP_ITEMS, TRACERS, NAMETAGS, FULLBRIGHT, DAMAGE, SWING,
            ARMOR, EFFECTS, CPS, KEYS, COMBO, TARGET, COUNTERS,
            CD_INDICATOR, INFO, COOLDOWNS, MARKERS, HUD_ANIM);

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tlblf3visuals.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f)) {
            p.load(r);
            for (Module m : ALL) {
                String v = p.getProperty(m.id);
                if (v != null) m.enabled = Boolean.parseBoolean(v);
            }
        } catch (IOException ignored) {}
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : ALL) p.setProperty(m.id, Boolean.toString(m.enabled));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "tlblf3 visuals");
        } catch (IOException ignored) {}
    }
}
