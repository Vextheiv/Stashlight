package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.Key;
import com.vextheiv.stashlight.platform.Typed;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRecipeBookScreen.class)
public class PanelInputMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void stashlight$clicked(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.mouseClicked(new Click(x, y, button))) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void stashlight$pressed(int code, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.keyPressed(new Key(code, scancode, modifiers))) cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void stashlight$typed(char character, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.charTyped(new Typed(character, modifiers))) cir.setReturnValue(true);
    }
}
