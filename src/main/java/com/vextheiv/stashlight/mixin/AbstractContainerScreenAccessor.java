package com.vextheiv.stashlight.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int stashlight$left();

    @Accessor("topPos")
    int stashlight$top();

    @Accessor("imageWidth")
    int stashlight$width();
}
