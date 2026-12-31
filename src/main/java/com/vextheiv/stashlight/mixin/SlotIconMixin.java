package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.ShulkerIcon;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractContainerScreen.class, priority = 2000)
public class SlotIconMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void stashlight$beforeSlot(CallbackInfo ci) {
        ShulkerIcon.beforeSlot();
    }

    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void stashlight$afterSlot(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics, @Local(argsOnly = true) Slot slot) {
        ShulkerIcon.afterSlot(new Canvas(graphics), slot.getItem(), slot.x, slot.y);
    }
}
