package com.rumaruka.lc.common.entities;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.Level;

/** PORT (DJ3 1.21.1): EntityUnderworldSilverfish (Demonfish): o dobro do tamanho, 20 de vida, 5 de dano. */
public class UnderworldSilverfish extends Silverfish {
    public UnderworldSilverfish(EntityType<? extends Silverfish> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Silverfish.createAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 5.0);
    }
}
