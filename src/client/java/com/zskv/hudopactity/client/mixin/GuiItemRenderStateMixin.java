package com.zskv.hudopactity.client.mixin;

import com.zskv.hudopactity.client.ItemAlphaHolder;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiItemRenderState.class)
public abstract class GuiItemRenderStateMixin implements ItemAlphaHolder {

    @Unique
    private float hudopactity$alpha = 1f;

    @Override
    public float hudopactity$getAlpha() {
        return hudopactity$alpha;
    }

    @Override
    public void hudopactity$setAlpha(float alpha) {
        hudopactity$alpha = alpha;
    }
}