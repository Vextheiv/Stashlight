package com.vextheiv.stashlight;

import com.mojang.blaze3d.platform.InputConstants;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.Key;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("stashlight");
    private static final Path FILE = DIR.resolve("settings.properties");

    public static boolean enabled = false;
    public static boolean tracer = false;
    public static boolean panelOpen = true;
    public static Palette color = Palette.GOLD;
    public static boolean itemColors = true;
    public static boolean summary = true;
    public static boolean boxes = true;
    public static boolean markSlots = true;
    public static boolean shulkerIcons = true;
    public static boolean sortByName = false;
    public static Distance distance = Distance.MEDIUM;
    public static int customDistance = 500;
    public static InputConstants.Key enableKey = InputConstants.UNKNOWN;
    public static InputConstants.Key openKey = InputConstants.Type.MOUSE.getOrCreate(InputConstants.MOUSE_BUTTON_MIDDLE);

    private Config() {}

    static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException e) {
            StashlightMod.LOG.error("Could not read settings", e);
            return;
        }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", "false"));
        tracer = Boolean.parseBoolean(p.getProperty("tracer", "false"));
        panelOpen = Boolean.parseBoolean(p.getProperty("panelOpen", "true"));
        color = Palette.byName(p.getProperty("color", "GOLD"));
        itemColors = Boolean.parseBoolean(p.getProperty("itemColors", "true"));
        summary = Boolean.parseBoolean(p.getProperty("summary", "true"));
        boxes = Boolean.parseBoolean(p.getProperty("boxes", "true"));
        markSlots = Boolean.parseBoolean(p.getProperty("markSlots", "true"));
        shulkerIcons = Boolean.parseBoolean(p.getProperty("shulkerIcons", "true"));
        sortByName = Boolean.parseBoolean(p.getProperty("sortByName", "false"));
        distance = Distance.byName(p.getProperty("distance", "MEDIUM"));
        customDistance = Math.max(1, number(p, "customDistance", 500));
        enableKey = key(p, "enableKey", enableKey);
        openKey = key(p, "openKey", openKey);
    }

    static boolean isOpenKey(Click click) {
        return openKey.getType() == InputConstants.Type.MOUSE && openKey.getValue() == click.button();
    }

    static boolean isOpenKey(Key key) {
        return !openKey.equals(InputConstants.UNKNOWN) && openKey.equals(key.bind());
    }

    private static InputConstants.Key key(Properties p, String name, InputConstants.Key fallback) {
        try {
            return InputConstants.getKey(p.getProperty(name, fallback.getName()));
        } catch (IllegalArgumentException e) {
            StashlightMod.LOG.warn("Ignored a bad {} in {}", name, FILE);
            return fallback;
        }
    }

    private static int number(Properties p, String name, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(name, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            StashlightMod.LOG.warn("Ignored a bad {} in {}", name, FILE);
            return fallback;
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("tracer", String.valueOf(tracer));
        p.setProperty("panelOpen", String.valueOf(panelOpen));
        p.setProperty("color", color.name());
        p.setProperty("itemColors", String.valueOf(itemColors));
        p.setProperty("summary", String.valueOf(summary));
        p.setProperty("boxes", String.valueOf(boxes));
        p.setProperty("markSlots", String.valueOf(markSlots));
        p.setProperty("shulkerIcons", String.valueOf(shulkerIcons));
        p.setProperty("sortByName", String.valueOf(sortByName));
        p.setProperty("distance", distance.name());
        p.setProperty("customDistance", String.valueOf(customDistance));
        p.setProperty("enableKey", enableKey.getName());
        p.setProperty("openKey", openKey.getName());
        try {
            Files.createDirectories(DIR);
            try (Writer w = Files.newBufferedWriter(FILE)) {
                p.store(w, null);
            }
        } catch (IOException e) {
            StashlightMod.LOG.error("Could not save settings", e);
        }
    }
}
