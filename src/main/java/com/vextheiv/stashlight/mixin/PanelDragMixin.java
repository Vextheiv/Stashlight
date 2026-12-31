package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public class PanelDragMixin {
    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void stashlight$dragged(double x, double y, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.mouseDragged(y)) cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void stashlight$released(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.mouseReleased()) cir.setReturnValue(true);
    }
}
