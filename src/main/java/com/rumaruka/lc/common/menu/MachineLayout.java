package com.rumaruka.lc.common.menu;

/** Posições dos slots de cada máquina, iguais às dos Container* do original. */
public enum MachineLayout {
    FURNACE("lpfurnace", 166, 0, 1, new int[][]{{56, 17}, {116, 35}}),
    CRUSHER("lpfurnace", 166, 0, 1, new int[][]{{56, 17}, {116, 35}}),
    INFUSER("lpinfuser", 178, 12, 5, new int[][]{{34, 41}, {34, 21}, {54, 41}, {34, 61}, {14, 41}, {111, 36}}),
    STATIC_GENERATOR("lpstaticgenerator", 166, 0, -1, new int[][]{{56, 17}}),
    MINER("lpminer", 198, 32, -1, new int[][]{{8, 20}, {26, 20}, {44, 20}, {62, 20}, {80, 20}, {98, 20}, {116, 20}, {134, 20}, {152, 20}}),
    REALLOCATOR("lpenchantmentreallocator", 198, 32, -1, new int[][]{{35, 17}, {35, 53}});

    public final String texture;
    public final int imageHeight;
    /** Deslocamento em y do inventário do jogador. */
    public final int playerOffset;
    /** Slot que só sai, ou -1. */
    public final int outputSlot;
    public final int[][] slots;

    MachineLayout(String texture, int imageHeight, int playerOffset, int outputSlot, int[][] slots) {
        this.texture = texture;
        this.imageHeight = imageHeight;
        this.playerOffset = playerOffset;
        this.outputSlot = outputSlot;
        this.slots = slots;
    }

    public int slotCount() {
        return slots.length;
    }
}
