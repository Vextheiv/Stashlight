package com.vextheiv.stashlight;

import com.mojang.blaze3d.platform.InputConstants;
import com.vextheiv.stashlight.platform.Screens;
import com.vextheiv.stashlight.platform.Worlds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public final class Stashlight {
    public static final Stashlight INSTANCE = new Stashlight();

    private static final int CELL = 32;
    private static final int OPEN_TIMEOUT = 100;
    private static final int ENTITY_RANGE = 16, ENTITY_CHECKS = 5;

    public record Row(Entry entry, int count, int containers) {}

    private final Minecraft mc = Minecraft.getInstance();
    private Store store;

    private Container pending;
    private int sinceClick;
    private Container open;
    private String openDim;
    private AbstractContainerMenu openMenu;

    private Set<Long> activeCells = Set.of();
    private List<Container> active = List.of();
    private List<Row> rows = List.of();
    private String activeDim;
    private boolean dirty;
    private int ticks;
    private int version;

    private final Map<Entry, Integer> selected = new LinkedHashMap<>();

    private Stashlight() {}

    public List<Row> rows() {
        return rows;
    }

    public List<Container> active() {
        return active;
    }

    public boolean isActiveHere() {
        return dim().equals(activeDim);
    }

    public int version() {
        return version;
    }

    public Set<Entry> selected() {
        return selected.keySet();
    }

    public void toggleSelected(Entry e) {
        if (selected.remove(e) != null) return;
        int n = 0;
        while (selected.containsValue(n)) n++;
        selected.put(e, n);
    }

    public void clearSelected() {
        selected.clear();
    }

    public void markDirty() {
        dirty = true;
    }

    public int size() {
        return store == null ? 0 : store.size();
    }

    public void clear() {
        if (store == null) return;
        store.clear();
        selected.clear();
        dirty = true;
        refresh();
    }

    public Palette colorOf(Entry e) {
        return Config.itemColors ? Config.color.plus(selected.getOrDefault(e, 0)) : Config.color;
    }

    public void joined() {
        close();
        if (mc.level != null) store = Store.load(serverName(), mc.level.registryAccess());
        dirty = true;
        refresh();
    }

    public void left() {
        close();
    }

    private void close() {
        finishOpen();
        if (store != null) store.saveNow();
        store = null;
        pending = null;
        selected.clear();
        activeCells = Set.of();
        active = List.of();
        rows = List.of();
        activeDim = null;
        version++;
    }

    private String serverName() {
        String name;
        if (mc.getSingleplayerServer() != null) name = "singleplayer_" + mc.getSingleplayerServer().getWorldData().getLevelName();
        else if (mc.getCurrentServer() != null) name = mc.getCurrentServer().ip;
        else name = "unknown";
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
    }

    private String dim() {
        return Worlds.dimension(mc.level);
    }

    public void keyPressed(InputConstants.Key key) {
        if (key.equals(InputConstants.UNKNOWN) || !key.equals(Config.enableKey) || mc.player == null || Screens.current() != null) return;
        Config.enabled = !Config.enabled;
        Config.save();
        Screens.overlay(Component.literal("Stashlight: ").append(Config.enabled
            ? Component.literal("ON").withStyle(ChatFormatting.GREEN)
            : Component.literal("OFF").withStyle(ChatFormatting.RED)));
    }

    public void clicked(BlockPos pos) {
        if (mc.level != null) clicked(Container.at(mc.level, pos));
    }

    public void clicked(Entity entity) {
        clicked(Container.of(entity));
    }

    private void clicked(Container c) {
        pending = c;
        sinceClick = 0;
    }

    public void onContents(int id) {
        if (store == null || mc.player == null || mc.level == null) return;
        AbstractContainerMenu menu = mc.player.containerMenu;
        if (menu == mc.player.inventoryMenu || menu.containerId != id) return;

        Container target = pending;
        if (target == null && sinceClick > OPEN_TIMEOUT) target = Container.of(mc.player.getVehicle());
        pending = null;
        if (target == null || !target.fits(menu)) return;
        sinceClick = OPEN_TIMEOUT + 1;

        finishOpen();
        String dim = dim();
        if (!Config.enabled && !target.sameAs(store.dim(dim).get(target.key()))) return;
        open = target;
        openDim = dim;
        openMenu = menu;
        record();
    }

    private void finishOpen() {
        if (openMenu != null) record();
        open = null;
        openDim = null;
        openMenu = null;
    }

    private void record() {
        if (store == null) return;
        Container c = open.empty();
        for (Slot slot : openMenu.slots) {
            if (!Container.isContent(slot)) continue;
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            c.items.merge(store.entry(stack), stack.getCount(), Integer::sum);
            if (Entry.isShulker(stack)) for (ItemStack s : Contents.of(stack)) c.packed += s.getCount() * stack.getCount();
        }
        Map<Object, Container> dim = store.dim(openDim);
        Container old = dim.get(c.key());
        if (old != null && old.sameAs(c) && old.items.equals(c.items) && old.packed == c.packed) return;
        dim.values().removeIf(c::overlaps);
        dim.put(c.key(), c);
        store.markChanged();
        dirty = true;
    }

    public void tick() {
        if (mc.player == null || mc.level == null || store == null) return;
        if (++sinceClick > OPEN_TIMEOUT) pending = null;
        if (openMenu != null && mc.player.containerMenu != openMenu) finishOpen();
        ticks++;
        if (ticks % 20 == 0) forgetBroken();
        if (ticks % 10 == 0) followEntities();
        if (dirty || ticks % 10 == 0) refresh();
        store.saveIfDue();
    }

    private static long cell(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    private static long cellOf(BlockPos p) {
        return cell(Math.floorDiv(p.getX(), CELL), Math.floorDiv(p.getZ(), CELL));
    }

    private void refresh() {
        if (mc.player == null || mc.level == null || store == null) return;
        String dim = dim();
        Collection<Container> all = store.dim(dim).values();

        Set<Long> occupied = new HashSet<>();
        for (Container c : all) occupied.add(cellOf(c.pos));

        Set<Long> cells = new HashSet<>();
        ArrayDeque<Long> queue = new ArrayDeque<>();
        double px = mc.player.getX(), pz = mc.player.getZ();
        double range = Config.distance.blocks();
        for (Container c : all) {
            double dx = c.pos.getX() + 0.5 - px, dz = c.pos.getZ() + 0.5 - pz;
            long k = cellOf(c.pos);
            if (dx * dx + dz * dz <= range * range && cells.add(k)) queue.add(k);
        }
        while (!queue.isEmpty()) {
            long k = queue.poll();
            int cx = (int) (k >> 32), cz = (int) k;
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                long n = cell(cx + x, cz + z);
                if (occupied.contains(n) && cells.add(n)) queue.add(n);
            }
        }

        if (!dirty && dim.equals(activeDim) && cells.equals(activeCells)) return;
        dirty = false;
        activeDim = dim;
        activeCells = cells;

        List<Container> near = new ArrayList<>();
        Map<Entry, int[]> sums = new HashMap<>();
        for (Container c : all) {
            if (!cells.contains(cellOf(c.pos))) continue;
            near.add(c);
            c.items.forEach((e, n) -> {
                int[] s = sums.computeIfAbsent(e, k -> new int[2]);
                s[0] += n;
                s[1]++;
            });
        }
        List<Row> list = new ArrayList<>();
        sums.forEach((e, s) -> list.add(new Row(e, s[0], s[1])));
        Comparator<Row> amount = Comparator.comparing(r -> -r.count);
        Comparator<Row> name = Comparator.comparing(r -> r.entry.icon.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
        list.sort(Comparator.comparing((Row r) -> !r.entry.shulker)
            .thenComparing(Config.sortByName ? name : amount)
            .thenComparing(Config.sortByName ? amount : name));
        active = near;
        rows = list;
        selected.keySet().retainAll(sums.keySet());
        version++;
    }

    private void followEntities() {
        Map<Object, Container> dim = store.dim(dim());
        for (Entity e : mc.level.entitiesForRendering()) {
            Container c = e instanceof ContainerEntity ? dim.get(e.getUUID()) : null;
            if (c == null) continue;
            c.missing = 0;
            if (c.pos.equals(e.blockPosition())) continue;
            c.pos = e.blockPosition();
            store.markChanged();
            dirty = true;
        }
    }

    private void forgetBroken() {
        if (!dim().equals(activeDim)) return;
        Map<Object, Container> dim = store.dim(activeDim);
        for (Container c : active) {
            if (!gone(c) || !dim.remove(c.key(), c)) continue;
            store.markChanged();
            dirty = true;
        }
    }

    private boolean gone(Container c) {
        if (!loaded(c.pos) || (c.other != null && !loaded(c.other))) return false;
        if (c.entity == null) return !c.sameAs(Container.at(mc.level, c.pos));
        return c.pos.closerThan(mc.player.blockPosition(), ENTITY_RANGE) && ++c.missing > ENTITY_CHECKS;
    }

    private boolean loaded(BlockPos p) {
        return mc.level.getChunkSource().hasChunk(p.getX() >> 4, p.getZ() >> 4);
    }
}
