package com.zskv.hudopactity.client.compat;

import com.zskv.hudopactity.client.HudOpacityConfig;
import com.zskv.hudopactity.client.HudOpacityState;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// sodium replaces the video settings screen so the slider goes on its own page here
public class SodiumCompat implements ConfigEntryPoint {

    private static final Identifier INACTIVE_OPACITY =
            Identifier.fromNamespaceAndPath("hudopactity", "inactive_opacity");

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
                .addPage(builder.createOptionPage()
                        .setName(Component.translatable("hudopactity.sodium.page"))
                        .addOptionGroup(builder.createOptionGroup()
                                .addOption(builder.createIntegerOption(INACTIVE_OPACITY)
                                        .setName(Component.translatable("options.hudopactity.inactive_opacity"))
                                        .setTooltip(Component.translatable("options.hudopactity.inactive_opacity.tooltip"))
                                        .setRange(0, 100, 5)
                                        .setValueFormatter(value -> Component.literal(value + "%"))
                                        .setDefaultValue(35)
                                        .setBinding(
                                                value -> {
                                                    HudOpacityConfig.get().setInactiveOpacityPercent(value);
                                                    HudOpacityState.previewInactive();
                                                },
                                                () -> HudOpacityConfig.get().inactiveOpacityPercent()
                                        )
                                        .setStorageHandler(HudOpacityConfig::save)
                                )
                        )
                );
    }
}