package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class SlotHighlightMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", shift = At.Shift.AFTER))
    private void stashlight$behindSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
        Panel.INSTANCE.highlightSlots(new Canvas(graphics), (AbstractContainerScreen<?>) (Object) this, true);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void stashlight$aroundSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
        Panel.INSTANCE.highlightSlots(new Canvas(graphics), (AbstractContainerScreen<?>) (Object) this, false);
    }
}
