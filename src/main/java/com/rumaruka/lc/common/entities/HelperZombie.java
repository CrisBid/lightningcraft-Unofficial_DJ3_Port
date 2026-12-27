package com.rumaruka.lc.common.entities;

import com.rumaruka.lc.init.LCEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * PORT (DJ3 1.21.1): EntityLCZombie ("helper_zombie"), o zumbi chamado pela Undead Sword. Só persegue o alvo,
 * não ataca o dono, não dá XP nem drops e morre quando o alvo some. Os golpes dele contam como do dono, para o
 * alvo soltar os drops de morte por jogador (o original fazia isso pelo campo recentlyHit).
 */
public class HelperZombie extends Zombie {
    private static final int TRY_LIMIT = 32;
    @Nullable
    private UUID targetId, ownerId;
    @Nullable
    private LivingEntity target, owner;
    private int tries;

    public HelperZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public HelperZombie(Level level, LivingEntity target, LivingEntity owner) {
        this(LCEntity.HELPER_ZOMBIE.get(), level);
        this.target = target;
        this.targetId = target.getUUID();
        this.owner = owner;
        this.ownerId = owner.getUUID();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Nullable
    public UUID getOwnerId() {
        return ownerId;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (target == null && targetId != null) target = resolve(server, targetId);
        if (owner == null && ownerId != null) owner = resolve(server, ownerId);
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) target = null;
        if (target != null && target.isAlive() && !target.isRemoved()) {
            setTarget(target);
            setLastHurtByMob(target);
        } else if (target != null || targetId == null || ++tries >= TRY_LIMIT) {
            vanish();
        }
    }

    @Nullable
    private static LivingEntity resolve(ServerLevel level, UUID id) {
        Entity e = level.getEntity(id);
        if (e == null) e = level.getPlayerByUUID(id);
        return e instanceof LivingEntity living ? living : null;
    }

    /** O soldado cumpriu o dever. */
    private void vanish() {
        if (getHealth() > 0) playSound(SoundEvents.ZOMBIE_DEATH, 1.0F, 1.0F);
        discard();
    }

    @Override
    public boolean doHurtTarget(Entity victim) {
        if (victim instanceof LivingEntity living && owner instanceof Player player) living.setLastHurtByPlayer(player);
        return super.doHurtTarget(victim);
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) tag.putUUID("LCTarget", targetId);
        if (ownerId != null) tag.putUUID("LCOwner", ownerId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.hasUUID("LCTarget") ? tag.getUUID("LCTarget") : null;
        ownerId = tag.hasUUID("LCOwner") ? tag.getUUID("LCOwner") : null;
        target = null;
        owner = null;
        tries = 0;
    }
}
