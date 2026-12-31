package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Stashlight;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void stashlight$tick(CallbackInfo ci) {
        Stashlight.INSTANCE.tick();
    }
}
