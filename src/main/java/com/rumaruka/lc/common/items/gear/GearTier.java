package com.rumaruka.lc.common.items.gear;

import net.minecraft.world.item.Rarity;

/**
 * PORT (DJ3 1.21.1): a família de cada ferramenta ou armadura. No original isso vinha da hierarquia de classes
 * (ItemSky* e IMysticGear) e da raridade calculada pelo lingote de reparo.
 * <ul>
 *   <li>Skyfather e Mystic: +0,3 e +0,6 de velocidade de ataque, autofundição (picareta, machado e pá)
 *   e Quick Farm (enxada).</li>
 *   <li>Mystic: conserto automático e +2 de Fortuna nas ferramentas.</li>
 * </ul>
 */
public enum GearTier {
    ELECTRICIUM(Rarity.UNCOMMON, 0),
    SKYFATHER(Rarity.RARE, 0.3f),
    MYSTIC(Rarity.EPIC, 0.6f);

    public final Rarity rarity;
    public final float speedBonus;

    GearTier(Rarity rarity, float speedBonus) {
        this.rarity = rarity;
        this.speedBonus = speedBonus;
    }

    public boolean isSky() {
        return this != ELECTRICIUM;
    }

    public boolean isMystic() {
        return this == MYSTIC;
    }

    /** Itens que têm uma família (ferramentas e armaduras Electricium, Skyfather e Mystic). */
    public interface Holder {
        GearTier gearTier();
    }
}
