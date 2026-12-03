package com.zskv.hudopactity.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

import java.util.List;

public class HudopactityClient implements ClientModInitializer {

    public static final String MOD_ID = "hudopactity";

    private static final List<Identifier> FADED_ELEMENTS = List.of(
            VanillaHudElements.HOTBAR,
            VanillaHudElements.HEALTH_BAR,
            VanillaHudElements.ARMOR_BAR,
            VanillaHudElements.FOOD_BAR,
            VanillaHudElements.AIR_BAR,
            VanillaHudElements.MOUNT_HEALTH,
            VanillaHudElements.INFO_BAR, // xp / locator / jump bar
            VanillaHudElements.EXPERIENCE_LEVEL
    );

    @Override
    public void onInitializeClient() {
        HudOpacityConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(HudOpacityState::tick);

        for (Identifier id : FADED_ELEMENTS) {
            HudElementRegistry.replaceElement(id, HudopactityClient::wrap);
        }
    }

    private static HudElement wrap(HudElement original) {
        return (graphics, deltaTracker) -> {
            float alpha = HudOpacityState.currentAlpha();

            if (alpha >= 0.999f) {
                original.extractRenderState(graphics, deltaTracker);
                return;
            }

            // basically invisible, don't bother drawing
            if (alpha <= 0.004f) {
                return;
            }

            HudOpacityState.beginFade(alpha);
            try {
                original.extractRenderState(graphics, deltaTracker);
            } finally {
                HudOpacityState.endFade();
            }
        };
    }
}