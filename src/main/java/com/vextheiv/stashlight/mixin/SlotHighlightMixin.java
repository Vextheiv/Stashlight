package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class SlotHighlightMixin {
    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void stashlight$behindSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Canvas canvas = new Canvas(graphics);
        canvas.push(leftPos, topPos, 1);
        Panel.INSTANCE.highlightSlots(canvas, (AbstractContainerScreen<?>) (Object) this, true);
        canvas.pop();
    }

    @Inject(method = "extractSlots", at = @At("TAIL"))
    private void stashlight$aroundSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Canvas canvas = new Canvas(graphics);
        canvas.push(leftPos, topPos, 1);
        Panel.INSTANCE.highlightSlots(canvas, (AbstractContainerScreen<?>) (Object) this, false);
        canvas.pop();
    }
}
