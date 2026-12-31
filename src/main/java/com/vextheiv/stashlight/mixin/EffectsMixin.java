package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EffectRenderingInventoryScreen.class)
public class EffectsMixin {
    @ModifyExpressionValue(
        method = {"renderEffects", "canSeeEffects"},
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/EffectRenderingInventoryScreen;imageWidth:I")
    )
    private int stashlight$makeRoom(int width) {
        return (Object) this instanceof InventoryScreen screen ? width + Panel.INSTANCE.extraWidth(screen) : width;
    }
}
