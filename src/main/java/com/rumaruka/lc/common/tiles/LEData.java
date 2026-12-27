package com.rumaruka.lc.common.tiles;

/**
 * PORT (DJ3 1.21.1): o ContainerData manda cada valor como short, então inteiros grandes
 * vão em duas metades (o ShortSender do original).
 */
public final class LEData {
    private LEData() {}

    /** Metade 0 (16 bits baixos) ou 1 (16 bits altos) do valor. */
    public static int half(int value, int which) {
        return which == 0 ? value & 0xFFFF : (value >>> 16) & 0xFFFF;
    }

    public static int join(int low, int high) {
        return (low & 0xFFFF) | ((high & 0xFFFF) << 16);
    }
}
