package com.vextheiv.stashlight;

public enum Palette {
    GOLD("Gold", 0xFFBE28), AQUA("Aqua", 0x35E0FF), PINK("Pink", 0xFF5FC8), GREEN("Green", 0x4CFF5A), RED("Red", 0xFF4545),
    PURPLE("Purple", 0xA866FF), WHITE("White", 0xFFFFFF), ORANGE("Orange", 0xFF7A1A), BLUE("Blue", 0x4A7BFF), YELLOW("Yellow", 0xFFF23A);

    public final String label;
    public final int argb;
    final int fill;

    Palette(String label, int rgb) {
        this.label = label;
        this.argb = 0xFF000000 | rgb;
        this.fill = 50 << 24 | rgb;
    }

    Palette plus(int n) {
        return values()[(ordinal() + n) % values().length];
    }

    static Palette byName(String name) {
        for (Palette p : values()) if (p.name().equals(name)) return p;
        return GOLD;
    }
}
