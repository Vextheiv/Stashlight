package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.Nbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.*;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Store {
    private static final long SAVE_DELAY_MS = 5000;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Stashlight IO");
        t.setDaemon(true);
        return t;
    });

    private final Path file;
    private final RegistryOps<Tag> ops;
    private final Map<Object, Entry> entries = new HashMap<>();
    private final Map<String, Map<Object, Container>> dims = new HashMap<>();
    private long changedAt;

    private Store(Path file, RegistryAccess registries) {
        this.file = file;
        this.ops = registries.createSerializationContext(NbtOps.INSTANCE);
    }

    Map<Object, Container> dim(String name) {
        return dims.computeIfAbsent(name, k -> new HashMap<>());
    }

    Entry entry(ItemStack stack) {
        ItemStack icon = Entry.normalize(stack);
        return entries.computeIfAbsent(Entry.keyOf(icon), k -> new Entry(icon, encode(icon)));
    }

    private Tag encode(ItemStack icon) {
        return ItemStack.CODEC.encodeStart(ops, icon).result()
            .orElseGet(() -> ItemStack.CODEC.encodeStart(ops, new ItemStack(icon.getItem())).getOrThrow());
    }

    int size() {
        return dims.values().stream().mapToInt(Map::size).sum();
    }

    void clear() {
        dims.clear();
        markChanged();
    }

    void markChanged() {
        if (changedAt == 0) changedAt = System.currentTimeMillis();
    }

    void saveIfDue() {
        if (changedAt == 0 || System.currentTimeMillis() - changedAt < SAVE_DELAY_MS) return;
        changedAt = 0;
        CompoundTag root = write();
        IO.execute(() -> writeFile(root));
    }

    void saveNow() {
        CompoundTag root = changedAt == 0 ? null : write();
        changedAt = 0;
        try {
            IO.submit(() -> {
                if (root != null) writeFile(root);
            }).get();
        } catch (Exception e) {
            StashlightMod.LOG.error("Could not save {}", file, e);
        }
    }

    private void writeFile(CompoundTag root) {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            NbtIo.writeCompressed(root, tmp);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            StashlightMod.LOG.error("Could not save {}", file, e);
        }
    }

    private CompoundTag write() {
        Map<Entry, Integer> ids = new HashMap<>();
        ListTag items = new ListTag();
        CompoundTag dimsNbt = new CompoundTag();
        dims.forEach((name, containers) -> {
            ListTag list = new ListTag();
            for (Container c : containers.values()) {
                CompoundTag o = new CompoundTag();
                o.putLong("pos", c.pos.asLong());
                if (c.other != null) o.putLong("other", c.other.asLong());
                if (c.entity != null) o.putString("entity", c.entity.toString());
                o.putString("kind", c.kind.name());
                o.putInt("packed", c.packed);
                int[] flat = new int[c.items.size() * 2];
                int i = 0;
                for (var e : c.items.entrySet()) {
                    Integer id = ids.get(e.getKey());
                    if (id == null) {
                        id = items.size();
                        ids.put(e.getKey(), id);
                        CompoundTag wrap = new CompoundTag();
                        wrap.put("item", e.getKey().nbt);
                        items.add(wrap);
                    }
                    flat[i++] = id;
                    flat[i++] = e.getValue();
                }
                o.putIntArray("items", flat);
                list.add(o);
            }
            dimsNbt.put(name, list);
        });
        CompoundTag root = new CompoundTag();
        root.putInt("version", 1);
        root.put("items", items);
        root.put("dims", dimsNbt);
        return root;
    }

    static Store load(String server, RegistryAccess registries) {
        Store store = new Store(Config.DIR.resolve(server + ".dat"), registries);
        if (!Files.exists(store.file)) return store;
        try {
            store.read(NbtIo.readCompressed(store.file, NbtAccounter.unlimitedHeap()));
        } catch (Exception e) {
            StashlightMod.LOG.error("Could not read {}, keeping it as .bad and starting empty", store.file, e);
            store.dims.clear();
            try {
                Files.move(store.file, store.file.resolveSibling(store.file.getFileName() + ".bad"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
            }
        }
        return store;
    }

    private void read(CompoundTag root) {
        List<Entry> table = new ArrayList<>();
        ListTag items = Nbt.list(root, "items");
        for (int i = 0; i < items.size(); i++) {
            Tag nbt = ((CompoundTag) items.get(i)).get("item");
            ItemStack icon = nbt == null ? null : ItemStack.CODEC.parse(ops, nbt).resultOrPartial().orElse(null);
            if (icon == null || icon.isEmpty()) {
                StashlightMod.LOG.warn("Skipped an indexed item this server does not know: {}", nbt);
                table.add(null);
            } else {
                table.add(entries.computeIfAbsent(Entry.keyOf(icon), k -> new Entry(icon, nbt)));
            }
        }
        CompoundTag dimsNbt = Nbt.compound(root, "dims");
        for (String name : Nbt.keys(dimsNbt)) {
            ListTag list = Nbt.list(dimsNbt, name);
            Map<Object, Container> dim = dim(name);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag o = (CompoundTag) list.get(i);
                Container c = new Container(Container.Kind.valueOf(Nbt.string(o, "kind")), BlockPos.of(Nbt.longValue(o, "pos")),
                    o.contains("other") ? BlockPos.of(Nbt.longValue(o, "other")) : null,
                    o.contains("entity") ? UUID.fromString(Nbt.string(o, "entity")) : null);
                c.packed = Nbt.integer(o, "packed");
                int[] flat = Nbt.ints(o, "items");
                for (int j = 0; j + 1 < flat.length; j += 2) {
                    Entry e = table.get(flat[j]);
                    if (e != null) c.items.merge(e, flat[j + 1], Integer::sum);
                }
                dim.put(c.key(), c);
            }
        }
    }
}
