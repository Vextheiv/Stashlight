package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Stashlight;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void stashlight$block(CallbackInfoReturnable<InteractionResult> cir, @Local(argsOnly = true) BlockHitResult hit) {
        Stashlight.INSTANCE.clicked(hit.getBlockPos());
    }

    @Inject(method = "interact", at = @At("HEAD"))
    private void stashlight$entity(CallbackInfoReturnable<InteractionResult> cir, @Local(argsOnly = true) Entity entity) {
        Stashlight.INSTANCE.clicked(entity);
    }
}
