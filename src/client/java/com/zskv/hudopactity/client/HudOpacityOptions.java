package com.zskv.hudopactity.client;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

public final class HudOpacityOptions {

    private HudOpacityOptions() {}

    private static OptionInstance<Integer> inactiveOpacity;

    // lazy so it picks up whatever was loaded from the config
    public static OptionInstance<Integer> inactiveOpacity() {
        if (inactiveOpacity == null) {
            inactiveOpacity = new OptionInstance<>(
                    "options.hudopactity.inactive_opacity",
                    OptionInstance.cachedConstantTooltip(
                            Component.translatable("options.hudopactity.inactive_opacity.tooltip")),
                    (caption, value) -> Options.genericValueLabel(caption, Component.literal(value + "%")),
                    new OptionInstance.IntRange(0, 100),
                    HudOpacityConfig.get().inactiveOpacityPercent(),
                    value -> {
                        HudOpacityConfig.get().setInactiveOpacityPercent(value);
                        HudOpacityConfig.save();
                        HudOpacityState.previewInactive();
                    }
            );
        }
        return inactiveOpacity;
    }
}