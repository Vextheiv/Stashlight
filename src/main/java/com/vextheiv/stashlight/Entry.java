package com.vextheiv.stashlight;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class Entry {
    public final ItemStack icon;
    public final boolean shulker;
    final Tag nbt;
    public final ItemStack display;
    public final ItemStack preview;
    private final Object key;
    private final String searchText;

    Entry(ItemStack icon, Tag nbt) {
        this.icon = icon;
        this.nbt = nbt;
        this.shulker = isShulker(icon);
        this.key = keyOf(icon);
        this.display = icon.copy();
        if (shulker) display.remove(DataComponents.CONTAINER);
        this.preview = ShulkerIcon.mostOf(icon);
        StringBuilder sb = new StringBuilder();
        describe(sb, icon);
        for (ItemStack s : Contents.of(icon)) if (!s.isEmpty()) describe(sb, s);
        this.searchText = sb.toString().toLowerCase(Locale.ROOT);
    }

    public boolean matches(String[] words) {
        for (String w : words) if (!searchText.contains(w)) return false;
        return true;
    }

    public boolean contains(ItemStack stack) {
        return stack.is(icon.getItem()) && key.equals(keyOf(normalize(stack)));
    }

    private static void describe(StringBuilder sb, ItemStack s) {
        sb.append(s.getHoverName().getString()).append(' ').append(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()).append(' ');
        for (var type : List.of(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS)) {
            var ench = s.get(type);
            if (ench == null) continue;
            for (var e : ench.entrySet()) {
                sb.append(e.getKey().value().description().getString()).append(' ').append(e.getIntValue()).append(' ');
            }
        }
        sb.append('\n');
    }

    static boolean isShulker(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock() instanceof ShulkerBoxBlock;
    }

    static ItemStack normalize(ItemStack s) {
        ItemStack n = s.copyWithCount(1);
        if (!isShulker(n)) {
            n.remove(DataComponents.DAMAGE);
            n.remove(DataComponents.REPAIR_COST);
        }
        return n;
    }

    static Object keyOf(ItemStack normalized) {
        if (!isShulker(normalized)) return new LooseKey(normalized);
        Set<Item> inside = new HashSet<>();
        for (ItemStack s : Contents.of(normalized)) if (!s.isEmpty()) inside.add(s.getItem());
        return new ShulkerKey(normalized.getItem(), normalized.getHoverName().getString(), inside);
    }

    private record ShulkerKey(Item item, String name, Set<Item> inside) {}

    private record LooseKey(ItemStack stack) {
        @Override
        public boolean equals(Object o) {
            return o instanceof LooseKey k && ItemStack.isSameItemSameComponents(stack, k.stack);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(stack);
        }
    }
}
