package com.rumaruka.lc.common.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * PORT (DJ3 1.21.1): equivalente ao EntityLCItem do original. É um item no chão
 * "virtualmente invencível" (vida 500) e que ignora raios, para que o resultado
 * de uma transformação por raio não seja destruído pelo mesmo raio.
 * Salva como minecraft:item, como no original.
 */
public class LCItemEntity extends ItemEntity {
    public LCItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(level, x, y, z, stack);
        this.health = 500;
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
    }
}
