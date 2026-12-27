package com.rumaruka.lc.common.entities;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/** PORT (DJ3 1.21.1): EntityUnderworldCreeper (Undercreep): explosão de raio 6, 30 de vida, mais rápido. */
public class UnderworldCreeper extends Creeper {
    public UnderworldCreeper(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
        this.explosionRadius = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Creeper.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, 30.0);
    }
}
