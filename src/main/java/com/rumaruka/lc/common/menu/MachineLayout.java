package com.rumaruka.lc.common.menu;

/** Posições dos slots de cada máquina, iguais às dos Container* do original. O último slot é a saída. */
public enum MachineLayout {
    FURNACE("lpfurnace", 166, 0, new int[][]{{56, 17}, {116, 35}}),
    CRUSHER("lpfurnace", 166, 0, new int[][]{{56, 17}, {116, 35}}),
    INFUSER("lpinfuser", 178, 12, new int[][]{{34, 41}, {34, 21}, {54, 41}, {34, 61}, {14, 41}, {111, 36}});

    public final String texture;
    public final int imageHeight;
    /** Deslocamento em y do inventário do jogador. */
    public final int playerOffset;
    public final int[][] slots;

    MachineLayout(String texture, int imageHeight, int playerOffset, int[][] slots) {
        this.texture = texture;
        this.imageHeight = imageHeight;
        this.playerOffset = playerOffset;
        this.slots = slots;
    }

    public int slotCount() {
        return slots.length;
    }

    public int outputSlot() {
        return slots.length - 1;
    }
}
