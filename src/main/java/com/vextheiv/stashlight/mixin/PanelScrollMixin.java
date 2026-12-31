package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(InventoryScreen.class)
public abstract class PanelScrollMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
    private PanelScrollMixin() {
        super(null, null, null);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return Panel.INSTANCE.mouseScrolled(x, y, vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }
}
