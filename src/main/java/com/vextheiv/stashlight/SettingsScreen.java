package com.vextheiv.stashlight;

import com.mojang.blaze3d.platform.InputConstants;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.CycleButtons;
import com.vextheiv.stashlight.platform.Key;
import com.vextheiv.stashlight.platform.PaintedScreen;
import com.vextheiv.stashlight.platform.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

public final class SettingsScreen extends PaintedScreen {
    private static final int W = 110, H = 20, FIELD_W = 50, GAP = 4;
    private static final Component ON = Component.literal("ON").withStyle(ChatFormatting.GREEN);
    private static final Component OFF = Component.literal("OFF").withStyle(ChatFormatting.RED);

    private final Screen parent;
    private SettingsList list;
    private CycleButton<Distance> distance;
    private EditBox blocks;
    private Button enableButton, openButton, waiting;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Stashlight"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        double scroll = list == null ? 0 : list.scroll();
        HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        layout.addToFooter(Button.builder(Component.translatable("gui.done"), b -> onClose()).width(200).build());
        list = addRenderableWidget(new SettingsList(minecraft, width, layout));
        addIndexing();
        addHighlights();
        addPanel();
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
        list.setScrollAmount(scroll);
    }

    private void addIndexing() {
        list.section("Indexing");
        toggle("Index new chests", Config.enabled, "Record chests and other containers when you open them.", v -> Config.enabled = v);

        waiting = null;
        enableButton = keyButton();
        openButton = keyButton();
        updateKeys();
        list.row("Toggle key", "Turns indexing on and off. Click, then press a key. Escape removes it.", enableButton);

        distance = cycle(Distance.values(), Config.distance, d -> Component.literal(d.label), v -> {
            applyBlocks();
            Config.distance = v;
            updateBlocks();
            Stashlight.INSTANCE.markDirty();
        });
        blocks = new EditBox(font, FIELD_W, H, Component.literal("Distance in blocks"));
        blocks.setMaxLength(8);
        blocks.setResponder(t -> blocks.setTextColor(validBlocks(t) ? 0xFFE0E0E0 : 0xFFFF5555));
        updateBlocks();
        list.row("Distance", "How close you have to be to your chests for their items to show. Short is 32 blocks, Medium 96, Far 256.", distance, blocks);

        int n = Stashlight.INSTANCE.size();
        Button clear = Button.builder(Component.literal("Clear..."), b -> confirmClear()).size(W, H).build();
        clear.active = n > 0;
        list.row("Saved on this server: " + n, "Forget every container indexed on this server.", clear);
    }

    private void addHighlights() {
        list.section("Selected items");
        toggle("Tracers", Config.tracer, "Draw a line to every chest that has a selected item.", v -> Config.tracer = v);
        toggle("Chest boxes", Config.boxes, "Draw a box around every chest that has a selected item.", v -> Config.boxes = v);
        toggle("Slots in open chests", Config.markSlots, "Color the slots of selected items inside an open chest.", v -> Config.markSlots = v);
        list.row("Color", "Used for tracers, boxes and slots.",
            cycle(Palette.values(), Config.color, c -> Component.literal(c.label).withColor(c.argb & 0xFFFFFF), v -> Config.color = v));
        toggle("Different color per item", Config.itemColors, "Every selected item gets its own color, starting with the one above.", v -> Config.itemColors = v);
    }

    private void addPanel() {
        list.section("Inventory panel");
        list.row("Sort by", "Order of the items. Shulkers always come first.",
            cycle(new Boolean[]{false, true}, Config.sortByName, v -> Component.literal(v ? "Name" : "Amount"), v -> {
                Config.sortByName = v;
                Stashlight.INSTANCE.markDirty();
            }));
        list.row("Open shulker", "Key or mouse button that opens the shulker under your mouse, to look inside. Click, then press it. Escape removes it.", openButton);
        toggle("Shulker icons", Config.shulkerIcons, "Show what is most in a shulker in its corner.", v -> Config.shulkerIcons = v);
        toggle("Summary", Config.summary, "Show the chest and shulker counts under the items. Off gives one more row.", v -> Config.summary = v);
    }

    private void toggle(String name, boolean value, String help, Consumer<Boolean> set) {
        list.row(name, help, cycle(new Boolean[]{true, false}, value, v -> v ? ON : OFF, set));
    }

    private <T> CycleButton<T> cycle(T[] values, T value, Function<T, Component> label, Consumer<T> set) {
        return CycleButtons.create(W, H, values, value, label, v -> {
            set.accept(v);
            Config.save();
        });
    }

    private Button keyButton() {
        return Button.builder(Component.empty(), b -> {
            waiting = b;
            updateKeys();
        }).size(W, H).build();
    }

    private void updateKeys() {
        enableButton.setMessage(keyText(enableButton, Config.enableKey));
        openButton.setMessage(keyText(openButton, Config.openKey));
    }

    private Component keyText(Button button, InputConstants.Key key) {
        if (waiting == button) return Component.literal("> Press a key <").withStyle(ChatFormatting.YELLOW);
        return key.equals(InputConstants.UNKNOWN) ? Component.literal("None") : key.getDisplayName();
    }

    private void keyDone() {
        waiting = null;
        Config.save();
        updateKeys();
    }

    @Override
    protected boolean clicked(Click click) {
        if (waiting != null) {
            boolean free = click.button() != InputConstants.MOUSE_BUTTON_LEFT && click.button() != InputConstants.MOUSE_BUTTON_RIGHT;
            boolean bind = waiting == openButton && free;
            if (bind) Config.openKey = InputConstants.Type.MOUSE.getOrCreate(click.button());
            keyDone();
            if (bind) return true;
        }
        return false;
    }

    private void updateBlocks() {
        boolean custom = Config.distance == Distance.CUSTOM;
        blocks.setVisible(custom);
        blocks.setFocused(false);
        blocks.setValue(String.valueOf(Config.customDistance));
        distance.setWidth(custom ? W - FIELD_W - GAP : W);
    }

    private static boolean validBlocks(String text) {
        return text.matches("[0-9]{1,8}") && Integer.parseInt(text) > 0;
    }

    private void applyBlocks() {
        if (Config.distance != Distance.CUSTOM) return;
        String text = blocks.getValue();
        if (validBlocks(text) && Integer.parseInt(text) != Config.customDistance) {
            Config.customDistance = Integer.parseInt(text);
            Config.save();
            Stashlight.INSTANCE.markDirty();
        }
        String current = String.valueOf(Config.customDistance);
        if (!text.equals(current)) blocks.setValue(current);
    }

    @Override
    public void tick() {
        if (!blocks.isFocused()) applyBlocks();
    }

    @Override
    public void removed() {
        applyBlocks();
    }

    @Override
    protected boolean pressed(Key input) {
        if (waiting != null) {
            InputConstants.Key key = input.isEscape() ? InputConstants.UNKNOWN : input.bind();
            if (waiting == openButton) Config.openKey = key;
            else Config.enableKey = key;
            keyDone();
            return true;
        }
        if (input.isEnter() && blocks.isFocused()) {
            blocks.setFocused(false);
            setFocused(null);
            return true;
        }
        return false;
    }

    private void confirmClear() {
        int n = Stashlight.INSTANCE.size();
        Screens.open(new ConfirmScreen(yes -> {
            if (yes) Stashlight.INSTANCE.clear();
            Screens.open(this);
        }, Component.literal("Clear the index?"), Component.literal(n + (n == 1 ? " container" : " containers") + " on this server will be forgotten.")));
    }

    @Override
    public void onClose() {
        Screens.open(parent);
    }
}
