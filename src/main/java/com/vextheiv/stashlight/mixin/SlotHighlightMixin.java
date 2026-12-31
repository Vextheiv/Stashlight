package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class SlotHighlightMixin {
    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void stashlight$behindSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Panel.INSTANCE.highlightSlots(new Canvas(graphics), (AbstractContainerScreen<?>) (Object) this, true);
    }

    @Inject(method = "extractSlots", at = @At("TAIL"))
    private void stashlight$aroundSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Panel.INSTANCE.highlightSlots(new Canvas(graphics), (AbstractContainerScreen<?>) (Object) this, false);
    }
}
