package com.zskv.hudopactity.client.mixin;

import com.zskv.hudopactity.client.HudOpacityState;
import com.zskv.hudopactity.client.ItemAlphaHolder;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {

    // sprites + filled rects (durability bars)
    @ModifyVariable(method = "addGuiElement", at = @At("HEAD"), argsOnly = true)
    private GuiElementRenderState hudopactity$fadeElement(GuiElementRenderState state) {
        if (!HudOpacityState.isFading()) return state;
        float alpha = HudOpacityState.fadeAlpha();

        if (state instanceof BlitRenderState blit) {
            return hudopactity$withAlpha(blit, alpha);
        }

        if (state instanceof ColoredRectangleRenderState rect) {
            return new ColoredRectangleRenderState(
                    rect.pipeline(), rect.textureSetup(), rect.pose(),
                    rect.x0(), rect.y0(), rect.x1(), rect.y1(),
                    HudOpacityState.applyAlpha(rect.col1(), alpha),
                    HudOpacityState.applyAlpha(rect.col2(), alpha),
                    rect.scissorArea(), rect.bounds()
            );
        }

        return state;
    }

    @Inject(method = "addItem", at = @At("HEAD"), require = 0)
    private void hudopactity$stampItem(GuiItemRenderState state, CallbackInfo ci) {
        ((ItemAlphaHolder) (Object) state).hudopactity$setAlpha(
                HudOpacityState.isFading() ? HudOpacityState.fadeAlpha() : 1f
        );
    }

    // item icons come through here when they get blitted from the atlas
    @ModifyVariable(method = "addBlitToCurrentLayer", at = @At("HEAD"), argsOnly = true, require = 0)
    private BlitRenderState hudopactity$fadeItemBlit(BlitRenderState blit) {
        float alpha = HudOpacityState.pendingItemAlpha;
        if (alpha >= 0.999f) return blit;
        return hudopactity$withAlpha(blit, alpha);
    }

    private static BlitRenderState hudopactity$withAlpha(BlitRenderState blit, float alpha) {
        return new BlitRenderState(
                blit.pipeline(), blit.textureSetup(), blit.pose(),
                blit.x0(), blit.y0(), blit.x1(), blit.y1(),
                blit.u0(), blit.u1(), blit.v0(), blit.v1(),
                HudOpacityState.applyAlpha(blit.color(), alpha),
                blit.scissorArea(), blit.bounds()
        );
    }
}