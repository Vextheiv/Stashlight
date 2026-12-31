package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Typed;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(InventoryScreen.class)
public abstract class PanelScrollMixin extends AbstractRecipeBookScreen<InventoryMenu> {
    private PanelScrollMixin() {
        super(null, null, null, null);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return Panel.INSTANCE.mouseScrolled(x, y, vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return Panel.INSTANCE.charTyped(new Typed(event)) || super.charTyped(event);
    }
}
