package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public class PanelScrollMixin {
    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void stashlight$scrolled(double x, double y, double horizontal, double vertical, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.mouseScrolled(x, y, vertical)) cir.setReturnValue(true);
    }
}
