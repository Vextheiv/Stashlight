package com.vextheiv.stashlight;

public enum Distance {
    SHORT("Short", 32), MEDIUM("Medium", 96), FAR("Far", 256), INFINITE("Infinite", -1), CUSTOM("Custom", -1);

    public final String label;
    private final int blocks;

    Distance(String label, int blocks) {
        this.label = label;
        this.blocks = blocks;
    }

    public double blocks() {
        return switch (this) {
            case INFINITE -> Double.POSITIVE_INFINITY;
            case CUSTOM -> Config.customDistance;
            default -> blocks;
        };
    }

    static Distance byName(String name) {
        for (Distance d : values()) if (d.name().equals(name)) return d;
        return MEDIUM;
    }
}
