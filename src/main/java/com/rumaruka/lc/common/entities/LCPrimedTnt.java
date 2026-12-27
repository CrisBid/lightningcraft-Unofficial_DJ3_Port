package com.rumaruka.lc.common.entities;

import com.rumaruka.lc.common.blocks.UnderTntBlock;
import com.rumaruka.lc.init.LCEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): EntityLCTNTPrimed. Pavio de 1 s e explosão de força 22; a Mystic TNT faz 12 explosões
 * de força 22 num cubo de 6 blocos. Sobre a PrimedTnt do vanilla, que já desenha o bloco (block_state) e pisca.
 */
public class LCPrimedTnt extends PrimedTnt {
    public static final float POWER = 22f;
    private UnderTntBlock.Kind kind = UnderTntBlock.Kind.LIGHTNING;

    public LCPrimedTnt(EntityType<? extends PrimedTnt> type, Level level) {
        super(type, level);
    }

    public static LCPrimedTnt create(Level level, UnderTntBlock block, double x, double y, double z, @Nullable LivingEntity igniter) {
        LCPrimedTnt tnt = new LCPrimedTnt(LCEntity.LC_TNT.get(), level);
        tnt.setPos(x, y, z);
        double a = level.random.nextDouble() * Math.PI * 2;
        tnt.setDeltaMovement(-Math.sin(a) * 0.02, 0.2, -Math.cos(a) * 0.02);
        tnt.xo = x;
        tnt.yo = y;
        tnt.zo = z;
        tnt.owner = igniter;
        tnt.kind = block.kind;
        tnt.setBlockState(block.defaultBlockState());
        tnt.setFuse(20);
        return tnt;
    }

    public UnderTntBlock.Kind kind() {
        return kind;
    }

    @Override
    protected void explode() {
        Level level = level();
        if (kind == UnderTntBlock.Kind.MYSTIC) {
            int i = 3;
            for (int j = -i; j <= i; j += i) {
                level.explode(this, getX() - i, getY() + j, getZ() - i, POWER, Level.ExplosionInteraction.TNT);
                level.explode(this, getX() + i, getY() + j, getZ() - i, POWER, Level.ExplosionInteraction.TNT);
                level.explode(this, getX() + i, getY() + j, getZ() + i, POWER, Level.ExplosionInteraction.TNT);
                level.explode(this, getX() - i, getY() + j, getZ() + i, POWER, Level.ExplosionInteraction.TNT);
            }
        } else {
            level.explode(this, getX(), getY(), getZ(), POWER, Level.ExplosionInteraction.TNT);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Variant", kind.name());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        try {
            kind = UnderTntBlock.Kind.valueOf(tag.getString("Variant"));
        } catch (IllegalArgumentException e) {
            kind = UnderTntBlock.Kind.LIGHTNING;
        }
    }
}
