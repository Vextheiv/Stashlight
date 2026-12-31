package com.vextheiv.stashlight;

import com.mojang.blaze3d.platform.InputConstants;
import com.vextheiv.stashlight.mixin.AbstractContainerScreenAccessor;
import com.vextheiv.stashlight.platform.Canvas;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.Key;
import com.vextheiv.stashlight.platform.Screens;
import com.vextheiv.stashlight.platform.Typed;
import com.vextheiv.stashlight.platform.Widgets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class Panel {
    public static final Panel INSTANCE = new Panel();

    private static final String BACKGROUND = "textures/gui/container/inventory.png";
    private static final Style HINT = Style.EMPTY.applyFormats(ChatFormatting.GRAY, ChatFormatting.ITALIC);

    private static final int GAP = 2, HEIGHT = 166, MAX_COLS = 5, MIN_COLS = 3, CELL = 18;
    private static final int GRID_Y = 21, BUTTON_H = 12, INFO_Y = 146;
    private static final int DARK = 0xFF404040, GREEN = 0xFF55FF55, WHITE = 0xFFFFFFFF;

    private final Minecraft mc = Minecraft.getInstance();
    private EditBox search;
    private String query = "";

    private int iconX, iconY, x, y, cols;
    private int scroll;
    private int mouseX, mouseY;
    private boolean draggingBar;
    private boolean ownsMouse;

    private List<Stashlight.Row> shown = List.of();
    private int shownVersion = -1;
    private String shownQuery = "";

    private Panel() {}

    public void init(AbstractContainerScreen<?> screen) {
        search = new EditBox(mc.font, 0, 0, 90, 12, Component.literal("Search"));
        search.setMaxLength(50);
        search.setHint(Component.literal("Search...").withStyle(HINT));
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            scroll = 0;
        });
        ownsMouse = draggingBar = false;
        layout(screen);
    }

    private void layout(AbstractContainerScreen<?> screen) {
        AbstractContainerScreenAccessor pos = (AbstractContainerScreenAccessor) screen;
        int right = pos.stashlight$left() + pos.stashlight$width();
        iconX = right - 18;
        iconY = pos.stashlight$top() + 5;
        x = right + GAP;
        y = pos.stashlight$top();
        cols = Math.min(MAX_COLS, (screen.width - x - 20) / CELL);
        search.setPosition(x + 7, y + 6);
        search.setWidth(innerWidth());
    }

    private int innerWidth() {
        return cols * CELL + 6;
    }

    private int width() {
        return innerWidth() + 14;
    }

    private boolean visible() {
        return Config.panelOpen && search != null && cols >= MIN_COLS;
    }

    public int extraWidth(AbstractContainerScreen<?> screen) {
        if (search == null) return 0;
        layout(screen);
        return visible() ? GAP + width() : 0;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private boolean overIcon(double mx, double my) {
        return in(mx, my, iconX, iconY, 12, 12);
    }

    private boolean overPanel(double mx, double my) {
        return visible() && in(mx, my, x, y, width(), HEIGHT);
    }

    private int buttonWidth() {
        return (innerWidth() - 2) / 2;
    }

    private int tracerX() {
        return x + 7 + innerWidth() - buttonWidth();
    }

    private static int rows() {
        return Config.summary ? 6 : 7;
    }

    private static int buttonY() {
        return Config.summary ? 131 : 149;
    }

    private int maxScroll() {
        return Math.max(0, (shown.size() + cols - 1) / cols - rows());
    }

    private void updateShown() {
        Stashlight index = Stashlight.INSTANCE;
        if (shownVersion != index.version() || !shownQuery.equals(query)) {
            shownVersion = index.version();
            shownQuery = query;
            String[] words = query.toLowerCase(Locale.ROOT).trim().split("\\s+");
            shown = index.rows().stream().filter(r -> r.entry().matches(words)).toList();
        }
        scroll = Math.clamp(scroll, 0, maxScroll());
    }

    private Stashlight.Row rowAt(double mx, double my) {
        if (!in(mx, my, x + 7, y + GRID_Y, cols * CELL, rows() * CELL)) return null;
        int i = ((int) (my - y - GRID_Y) / CELL + scroll) * cols + (int) (mx - x - 7) / CELL;
        return i < shown.size() ? shown.get(i) : null;
    }

    public void render(Canvas canvas, AbstractContainerScreen<?> screen, int mx, int my) {
        if (search == null) init(screen);
        layout(screen);
        mouseX = mx;
        mouseY = my;
        if (overIcon(mx, my)) canvas.fill(iconX - 1, iconY - 1, iconX + 13, iconY + 13, 0x60FFFFFF);
        canvas.sprite("icon/search", iconX, iconY, 12, 12);
        if (!visible()) return;
        updateShown();

        background(canvas);
        Widgets.draw(canvas, search, mx, my);

        Stashlight index = Stashlight.INSTANCE;
        for (int i = 0; i < rows() * cols; i++) {
            int sx = x + 7 + i % cols * CELL, sy = y + GRID_Y + i / cols * CELL;
            canvas.sprite("container/slot", sx, sy, CELL, CELL);
            int n = i + scroll * cols;
            if (n >= shown.size()) continue;
            Stashlight.Row row = shown.get(n);
            Entry entry = row.entry();
            boolean on = index.selected().contains(entry);
            int color = index.colorOf(entry).argb;
            if (on) canvas.fill(sx + 1, sy + 1, sx + 17, sy + 17, color);
            canvas.item(entry.display, sx + 1, sy + 1);
            ShulkerIcon.draw(canvas, entry.preview, sx + 1, sy + 1);
            canvas.itemCount(entry.display, sx + 1, sy + 1, row.count() == 1 ? null : shortCount(row.count()));
            if (on) canvas.outline(sx + 1, sy + 1, 16, 16, color);
        }
        if (shown.isEmpty()) {
            boolean searching = !query.isBlank() && !index.rows().isEmpty();
            String a = searching ? "Nothing found" : Config.enabled ? "Open chests" : "No index here";
            String b = searching ? "" : Config.enabled ? "to index them" : "Click Enable";
            int cx = x + 7 + cols * CELL / 2, cy = y + GRID_Y + 3 * CELL;
            fitted(canvas, a, cx, cy - 10, cols * CELL - 4, WHITE, 1f, true);
            fitted(canvas, b, cx, cy + 1, cols * CELL - 4, WHITE, 1f, true);
        }
        scrollbar(canvas);

        button(canvas, x + 7, Config.enabled ? "Enabled" : "Enable", Config.enabled, mx, my);
        button(canvas, tracerX(), "Tracer", Config.tracer, mx, my);
        if (Config.summary) {
            Info info = new Info(index);
            fitted(canvas, info.line1(), x + 7, y + INFO_Y, innerWidth(), DARK, 0.75f, false);
            fitted(canvas, info.line2(), x + 7, y + INFO_Y + 8, innerWidth(), DARK, 0.75f, false);
        }
    }

    public void renderTooltip(Canvas canvas, AbstractContainerScreen<?> screen, int mx, int my) {
        if (!visible() || !screen.getMenu().getCarried().isEmpty()) return;
        Stashlight.Row row = rowAt(mx, my);
        if (row != null) {
            Entry entry = row.entry();
            var image = entry.preview.isEmpty() ? entry.icon.getTooltipImage() : Optional.<TooltipComponent>of(new ItemGrid(Contents.of(entry.icon)));
            canvas.tooltip(describe(row), image, entry.icon, mx, my);
        } else if (Config.summary && in(mx, my, x + 7, y + INFO_Y - 1, innerWidth(), 17)) {
            canvas.tooltip(new Info(Stashlight.INSTANCE).tooltip(), Optional.empty(), ItemStack.EMPTY, mx, my);
        }
    }

    private List<Component> describe(Stashlight.Row row) {
        List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(mc, row.entry().display));
        lines.add(Component.literal(String.format(Locale.ROOT, "%,d in %,d %s", row.count(), row.containers(),
            row.containers() == 1 ? "chest" : "chests")).withStyle(ChatFormatting.GOLD));
        if (!row.entry().preview.isEmpty() && !Config.openKey.equals(InputConstants.UNKNOWN)) {
            lines.add(Config.openKey.getDisplayName().copy().append(" to open").withStyle(ChatFormatting.GRAY));
        }
        if (Stashlight.INSTANCE.selected().size() > 1) lines.add(Component.literal("Right-click to unselect all").withStyle(ChatFormatting.GRAY));
        return lines;
    }

    public void highlightSlots(Canvas canvas, AbstractContainerScreen<?> screen, boolean behind) {
        Stashlight index = Stashlight.INSTANCE;
        AbstractContainerMenu menu = screen.getMenu();
        if (!Config.markSlots || index.selected().isEmpty() || !Container.isMenu(menu)) return;
        for (Slot slot : menu.slots) {
            if (!Container.isContent(slot) || slot.getItem().isEmpty()) continue;
            for (Entry e : index.selected()) {
                if (!e.contains(slot.getItem())) continue;
                int color = index.colorOf(e).argb;
                if (behind) canvas.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, color);
                else canvas.outline(slot.x - 1, slot.y - 1, 18, 18, color);
                break;
            }
        }
    }

    private void background(Canvas canvas) {
        int w = width();
        part(canvas, x, y, 0, 0, 5, HEIGHT, 5);
        part(canvas, x + w - 5, y, 171, 0, 5, HEIGHT, 5);
        part(canvas, x + 5, y, 5, 0, w - 10, 5, w - 10);
        part(canvas, x + 5, y + HEIGHT - 5, 5, 161, w - 10, 5, w - 10);
        canvas.texture(BACKGROUND, x + 5, y + 5, w - 10, HEIGHT - 10, 5, 5, 1, 1);
    }

    private void part(Canvas canvas, int px, int py, int u, int v, int w, int h, int regionW) {
        canvas.texture(BACKGROUND, px, py, w, h, u, v, regionW, h);
    }

    private void scrollbar(Canvas canvas) {
        int bx = x + 7 + cols * CELL + 2, by = y + GRID_Y, h = rows() * CELL;
        canvas.fill(bx, by, bx + 4, by + h, 0xFF8B8B8B);
        int max = maxScroll();
        int knob = max == 0 ? h : Math.max(10, h * rows() / (rows() + max));
        int ky = max == 0 ? by : by + (h - knob) * scroll / max;
        canvas.fill(bx, ky, bx + 4, ky + knob, 0xFF555555);
        canvas.fill(bx, ky, bx + 3, ky + knob - 1, max == 0 ? 0xFFA0A0A0 : 0xFFE0E0E0);
    }

    private void button(Canvas canvas, int bx, String label, boolean on, int mx, int my) {
        int by = y + buttonY(), w = buttonWidth();
        boolean hover = in(mx, my, bx, by, w, BUTTON_H);
        canvas.sprite(hover ? "widget/button_highlighted" : "widget/button", bx, by, w, BUTTON_H);
        fitted(canvas, label, bx + w / 2, by + 2, w - 4, on ? GREEN : WHITE, 1f, true);
    }

    private void fitted(Canvas canvas, String text, int tx, int ty, int maxWidth, int color, float scale, boolean centered) {
        int w = mc.font.width(text);
        if (w == 0) return;
        float s = Math.min(scale, (float) maxWidth / w);
        canvas.push(centered ? tx - w * s / 2 : tx, ty + 4 * (scale - s), s);
        canvas.text(Component.literal(text), 0, 0, color, centered);
        canvas.pop();
    }

    static String shortCount(int n) {
        if (n < 1000) return String.valueOf(n);
        if (n < 1_000_000) return n / 1000 + "k";
        return n / 1_000_000 + "m";
    }

    public boolean mouseClicked(Click click) {
        ownsMouse = false;
        if (search == null) return false;
        double mx = click.x(), my = click.y();
        if (overIcon(mx, my) && click.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            clicked();
            Screens.open(new SettingsScreen(Screens.current()));
            return true;
        }
        if (overIcon(mx, my)) {
            Config.panelOpen = !Config.panelOpen;
            Config.save();
            search.setFocused(false);
            return clicked();
        }
        if (!overPanel(mx, my)) {
            search.setFocused(false);
            return false;
        }
        ownsMouse = true;
        updateShown();

        boolean onSearch = search.isMouseOver(mx, my);
        search.setFocused(onSearch);
        if (onSearch) {
            if (click.button() == InputConstants.MOUSE_BUTTON_RIGHT) search.setValue("");
            else click.sendTo(search);
            return true;
        }
        if (Config.isOpenKey(click) && openShulker(mx, my)) return true;
        if (click.button() == InputConstants.MOUSE_BUTTON_RIGHT && in(mx, my, x + 7, y + GRID_Y, cols * CELL, rows() * CELL) && !Stashlight.INSTANCE.selected().isEmpty()) {
            Stashlight.INSTANCE.clearSelected();
            return clicked();
        }
        if (click.button() != InputConstants.MOUSE_BUTTON_LEFT) return true;
        if (in(mx, my, x + 7, y + buttonY(), buttonWidth(), BUTTON_H)) {
            Config.enabled = !Config.enabled;
            Config.save();
            return clicked();
        }
        if (in(mx, my, tracerX(), y + buttonY(), buttonWidth(), BUTTON_H)) {
            Config.tracer = !Config.tracer;
            Config.save();
            return clicked();
        }
        if (in(mx, my, x + 7 + cols * CELL, y + GRID_Y, 7, rows() * CELL)) {
            draggingBar = true;
            dragBar(my);
            return true;
        }
        Stashlight.Row row = rowAt(mx, my);
        if (row != null) {
            Stashlight.INSTANCE.toggleSelected(row.entry());
            return clicked();
        }
        return true;
    }

    private boolean openShulker(double mx, double my) {
        Stashlight.Row row = rowAt(mx, my);
        if (row == null || row.entry().preview.isEmpty() || !mc.player.containerMenu.getCarried().isEmpty()) return false;
        Screens.open(new ShulkerScreen(Screens.current(), row.entry().icon));
        return true;
    }

    private boolean clicked() {
        ownsMouse = true;
        Widgets.clickSound();
        return true;
    }

    private void dragBar(double my) {
        scroll = Math.clamp(Math.round((my - y - GRID_Y) / (rows() * CELL) * maxScroll()), 0, maxScroll());
    }

    public boolean mouseDragged(double my) {
        if (!ownsMouse) return false;
        if (draggingBar) dragBar(my);
        return true;
    }

    public boolean mouseReleased() {
        boolean owned = ownsMouse;
        ownsMouse = draggingBar = false;
        return owned;
    }

    public boolean mouseScrolled(double mx, double my, double amount) {
        if (!overPanel(mx, my)) return false;
        scroll = Math.clamp(scroll - (int) Math.signum(amount), 0, maxScroll());
        return true;
    }

    public boolean keyPressed(Key input) {
        if (!visible()) return false;
        if (Config.isOpenKey(input) && !(search.isFocused() && input.isText()) && openShulker(mouseX, mouseY)) return true;
        if (!search.isFocused() || input.isEscape()) return false;
        input.sendTo(search);
        return true;
    }

    public boolean charTyped(Typed input) {
        return visible() && search.isFocused() && input.sendTo(search);
    }

    private static final class Info {
        private final Map<Container.Kind, Integer> kinds = new EnumMap<>(Container.Kind.class);
        private int empty;
        private long shulkers, loose, packed;

        Info(Stashlight index) {
            for (Container c : index.active()) {
                kinds.merge(c.kind, 1, Integer::sum);
                if (c.items.isEmpty()) empty++;
                packed += c.packed;
            }
            for (Stashlight.Row r : index.rows()) {
                if (r.entry().shulker) shulkers += r.count();
                else loose += r.count();
            }
        }

        private static String n(long n, String one, String many) {
            return String.format(Locale.ROOT, "%,d %s", n, n == 1 ? one : many);
        }

        private int count(Container.Kind kind) {
            return kinds.getOrDefault(kind, 0);
        }

        String line1() {
            int barrels = count(Container.Kind.BARREL);
            String s = n(count(Container.Kind.DOUBLE), "dub", "dubs") + ", " + n(count(Container.Kind.SINGLE), "single", "singles");
            return barrels == 0 ? s : s + ", " + n(barrels, "barrel", "barrels");
        }

        String line2() {
            return n(shulkers, "shulker", "shulkers") + ", " + n(loose, "loose", "loose");
        }

        List<Component> tooltip() {
            List<Component> t = new ArrayList<>();
            t.add(Component.literal("Indexed in this area").withStyle(ChatFormatting.GOLD));
            for (Container.Kind kind : Container.Kind.values()) {
                int count = count(kind);
                if (count > 0 || kind.alwaysListed) t.add(Component.literal(n(count, kind.label, kind.label + "s")));
            }
            t.add(Component.literal(n(empty, "empty container", "empty containers")));
            t.add(Component.literal(n(shulkers, "shulker in chests", "shulkers in chests")));
            t.add(Component.literal(n(packed, "item inside those shulkers", "items inside those shulkers")));
            t.add(Component.literal(n(loose, "loose item", "loose items")));
            return t;
        }
    }
}
