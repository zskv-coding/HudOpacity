package com.zskv.hudopactity.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

// config/hudopactity.json
public final class HudOpacityConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("HudOpacity");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("hudopactity.json");

    private static HudOpacityConfig instance = new HudOpacityConfig();

    public boolean enabled = true;
    public float inactiveOpacity = 0.35f; // 0 = hidden, 1 = normal
    public float inactiveDelaySeconds = 10.0f;
    public int fadeOutMillis = 600;

    // stuff besides scrolling that brings the hud back
    public boolean wakeOnHealthChange = true;
    public boolean wakeOnHungerChange = true;
    public boolean wakeOnArmorChange = true;
    public boolean wakeOnAirChange = true;
    public boolean wakeOnXpChange = false;

    public static HudOpacityConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                HudOpacityConfig loaded = GSON.fromJson(reader, HudOpacityConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                LOGGER.error("couldn't read {}, using defaults", PATH, e);
            }
        }
        instance.clamp();
        save(); // also adds any new fields to old configs
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            LOGGER.error("couldn't save {}", PATH, e);
        }
    }

    public int inactiveOpacityPercent() {
        return Math.round(inactiveOpacity * 100f);
    }

    public void setInactiveOpacityPercent(int percent) {
        inactiveOpacity = Math.max(0, Math.min(100, percent)) / 100f;
    }

    private void clamp() {
        inactiveOpacity = Math.max(0f, Math.min(1f, inactiveOpacity));
        inactiveDelaySeconds = Math.max(0f, inactiveDelaySeconds);
        fadeOutMillis = Math.max(0, fadeOutMillis);
    }
}