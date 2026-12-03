package com.zskv.hudopactity.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class HudOpacityState {

    private HudOpacityState() {}

    private static long lastActivityMs = nowMs();

    private static int lastSlot = -1;
    private static float lastHealth = -1f;
    private static int lastFood = -1;
    private static int lastArmor = -1;
    private static int lastAir = -1;
    private static int lastXpLevel = -1;
    private static float lastXpProgress = -1f;

    // only set while one of the wrapped hud elements is drawing
    private static float fadeAlpha = 1f;
    private static boolean fading = false;

    // items get drawn later from the item atlas so this carries their alpha over
    public static float pendingItemAlpha = 1f;

    private static long nowMs() {
        return System.nanoTime() / 1_000_000L;
    }

    public static void wake() {
        lastActivityMs = nowMs();
    }

    // skip straight to faded so you can see the slider value while dragging it
    public static void previewInactive() {
        HudOpacityConfig cfg = HudOpacityConfig.get();
        long fullyFaded = (long) (cfg.inactiveDelaySeconds * 1000f) + cfg.fadeOutMillis + 1;
        lastActivityMs = nowMs() - fullyFaded;
    }

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            lastSlot = -1;
            wake();
            return;
        }

        HudOpacityConfig cfg = HudOpacityConfig.get();

        int slot = player.getInventory().getSelectedSlot();
        if (slot != lastSlot) {
            lastSlot = slot;
            wake();
        }

        float health = player.getHealth();
        if (health != lastHealth) {
            if (cfg.wakeOnHealthChange && lastHealth >= 0f) wake();
            lastHealth = health;
        }

        int food = player.getFoodData().getFoodLevel();
        if (food != lastFood) {
            if (cfg.wakeOnHungerChange && lastFood >= 0) wake();
            lastFood = food;
        }

        int armor = player.getArmorValue();
        if (armor != lastArmor) {
            if (cfg.wakeOnArmorChange && lastArmor >= 0) wake();
            lastArmor = armor;
        }

        int air = player.getAirSupply();
        if (air != lastAir) {
            // only when the bubbles are actually showing
            if (cfg.wakeOnAirChange && lastAir >= 0 && air < player.getMaxAirSupply()) wake();
            lastAir = air;
        }

        int xpLevel = player.experienceLevel;
        float xpProgress = player.experienceProgress;
        if (xpLevel != lastXpLevel || xpProgress != lastXpProgress) {
            if (cfg.wakeOnXpChange && lastXpLevel >= 0) wake();
            lastXpLevel = xpLevel;
            lastXpProgress = xpProgress;
        }
    }

    public static float currentAlpha() {
        HudOpacityConfig cfg = HudOpacityConfig.get();
        if (!cfg.enabled) return 1f;

        long elapsed = nowMs() - lastActivityMs;
        long delay = (long) (cfg.inactiveDelaySeconds * 1000f);
        if (elapsed <= delay) return 1f;

        float t = cfg.fadeOutMillis <= 0
                ? 1f
                : Math.min(1f, (elapsed - delay) / (float) cfg.fadeOutMillis);

        t = t * t * (3f - 2f * t); // smoothstep
        return 1f + (cfg.inactiveOpacity - 1f) * t;
    }

    public static void beginFade(float alpha) {
        fadeAlpha = alpha;
        fading = true;
    }

    public static void endFade() {
        fadeAlpha = 1f;
        fading = false;
    }

    public static boolean isFading() {
        return fading;
    }

    public static float fadeAlpha() {
        return fadeAlpha;
    }

    public static int applyAlpha(int argb, float alpha) {
        int a = (argb >>> 24) & 0xFF;
        int newA = Math.round(a * alpha);
        return (argb & 0x00FFFFFF) | (newA << 24);
    }
}