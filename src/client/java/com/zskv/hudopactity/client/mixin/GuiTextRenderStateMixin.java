package com.zskv.hudopactity.client.mixin;

import com.zskv.hudopactity.client.HudOpacityState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// xp level number + stack counts
// int params are x, y, color, backgroundColor so color is ordinal 2
@Mixin(GuiTextRenderState.class)
public abstract class GuiTextRenderStateMixin {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private static int hudopactity$fadeColor(int color) {
        return HudOpacityState.isFading()
                ? HudOpacityState.applyAlpha(color, HudOpacityState.fadeAlpha())
                : color;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private static int hudopactity$fadeBackground(int backgroundColor) {
        return HudOpacityState.isFading()
                ? HudOpacityState.applyAlpha(backgroundColor, HudOpacityState.fadeAlpha())
                : backgroundColor;
    }
}