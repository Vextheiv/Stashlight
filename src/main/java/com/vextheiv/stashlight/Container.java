package com.vextheiv.stashlight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.NonInteractiveResultSlot;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class Container {
    public enum Kind {
        DOUBLE("double chest", 54, ChestMenu.class, true),
        SINGLE("single chest", 27, ChestMenu.class, true),
        BARREL("barrel", 27, ChestMenu.class, true),
        SHULKER("placed shulker", 27, ShulkerBoxMenu.class, true),
        HOPPER("hopper", 5, HopperMenu.class, false),
        DROPPER("dropper", 9, DispenserMenu.class, false),
        DISPENSER("dispenser", 9, DispenserMenu.class, false),
        CRAFTER("crafter", 9, CrafterMenu.class, false),
        CHEST_MINECART("chest minecart", 27, ChestMenu.class, false),
        HOPPER_MINECART("hopper minecart", 5, HopperMenu.class, false),
        CHEST_BOAT("chest boat", 27, ChestMenu.class, false);

        final String label;
        final boolean alwaysListed;
        private final int slots;
        private final Class<? extends AbstractContainerMenu> menu;

        Kind(String label, int slots, Class<? extends AbstractContainerMenu> menu, boolean alwaysListed) {
            this.label = label;
            this.slots = slots;
            this.menu = menu;
            this.alwaysListed = alwaysListed;
        }
    }

    public final Kind kind;
    public final BlockPos other;
    public final UUID entity;
    public final Map<Entry, Integer> items = new HashMap<>();
    public int packed;
    BlockPos pos;
    int missing;

    Container(Kind kind, BlockPos pos, BlockPos other, UUID entity) {
        this.kind = kind;
        this.pos = pos;
        this.other = other;
        this.entity = entity;
    }

    public BlockPos pos() {
        return pos;
    }

    Object key() {
        return entity == null ? pos : entity;
    }

    Container empty() {
        return new Container(kind, pos, other, entity);
    }

    boolean fits(AbstractContainerMenu menu) {
        return kind.menu.isInstance(menu) && menu.slots.stream().filter(Container::isContent).count() == kind.slots;
    }

    boolean sameAs(Container c) {
        return c != null && kind == c.kind && key().equals(c.key()) && Objects.equals(other, c.other);
    }

    boolean overlaps(Container c) {
        if (entity != null || c.entity != null) return key().equals(c.key());
        return pos.equals(c.pos) || pos.equals(c.other) || c.pos.equals(other);
    }

    static boolean isContent(Slot slot) {
        return !(slot.container instanceof Inventory) && !(slot instanceof NonInteractiveResultSlot);
    }

    static boolean isMenu(AbstractContainerMenu menu) {
        for (Kind kind : Kind.values()) if (kind.menu.isInstance(menu)) return true;
        return false;
    }

    static Container at(Level level, BlockPos p) {
        BlockPos pos = p.immutable();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof ChestBlock) {
            if (state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return new Container(Kind.SINGLE, pos, null, null);
            BlockPos second = pos.relative(ChestBlock.getConnectedDirection(state));
            return pos.asLong() < second.asLong()
                ? new Container(Kind.DOUBLE, pos, second, null)
                : new Container(Kind.DOUBLE, second, pos, null);
        }
        Kind kind = block instanceof BarrelBlock ? Kind.BARREL
            : block instanceof ShulkerBoxBlock ? Kind.SHULKER
            : block instanceof HopperBlock ? Kind.HOPPER
            : block instanceof CrafterBlock ? Kind.CRAFTER
            : block instanceof DropperBlock ? Kind.DROPPER
            : block instanceof DispenserBlock ? Kind.DISPENSER
            : null;
        return kind == null ? null : new Container(kind, pos, null, null);
    }

    static Container of(Entity e) {
        if (!(e instanceof ContainerEntity)) return null;
        Kind kind = e instanceof Hopper ? Kind.HOPPER_MINECART
            : e instanceof HasCustomInventoryScreen ? Kind.CHEST_BOAT
            : Kind.CHEST_MINECART;
        return new Container(kind, e.blockPosition(), null, e.getUUID());
    }
}
