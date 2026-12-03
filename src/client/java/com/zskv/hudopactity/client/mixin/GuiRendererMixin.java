package com.zskv.hudopactity.client.mixin;

import com.zskv.hudopactity.client.HudOpacityState;
import com.zskv.hudopactity.client.ItemAlphaHolder;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {

    @ModifyVariable(method = "submitBlitFromItemAtlas", at = @At("HEAD"), argsOnly = true, require = 0)
    private GuiItemRenderState hudopactity$captureItemAlpha(GuiItemRenderState state) {
        HudOpacityState.pendingItemAlpha = ((ItemAlphaHolder) (Object) state).hudopactity$getAlpha();
        return state;
    }

    @Inject(method = "submitBlitFromItemAtlas", at = @At("RETURN"), require = 0)
    private void hudopactity$resetItemAlpha(CallbackInfo ci) {
        HudOpacityState.pendingItemAlpha = 1f;
    }
}