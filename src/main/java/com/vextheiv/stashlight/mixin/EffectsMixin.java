package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EffectsInInventory.class)
public class EffectsMixin {
    @Shadow
    @Final
    private AbstractContainerScreen<?> screen;

    @ModifyExpressionValue(
        method = {"extractRenderState", "canSeeEffects"},
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;imageWidth:I")
    )
    private int stashlight$makeRoom(int width) {
        return screen instanceof InventoryScreen ? width + Panel.INSTANCE.extraWidth(screen) : width;
    }
}
