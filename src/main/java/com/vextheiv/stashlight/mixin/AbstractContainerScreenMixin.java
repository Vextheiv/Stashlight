package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void stashlight$init(CallbackInfo ci) {
        if ((Object) this instanceof InventoryScreen screen) Panel.INSTANCE.init(screen);
    }
}
