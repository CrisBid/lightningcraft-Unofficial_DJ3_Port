package com.rumaruka.lc.common.entities;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.events.UnderworldEvents;
import com.rumaruka.lc.init.LCEffects;
import com.rumaruka.lc.init.LCItems;
import com.rumaruka.lc.init.LCWorld;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): EntityDemonSoldier do original.
 * <ul>
 *   <li>Ataca quem está na Underworld sem Demon Warding (a 16 blocos, se o vir), avisando no chat.</li>
 *   <li>Quem o ataca vira o alvo ("What a fool.").</li>
 *   <li>Com Demon Warding nele mesmo, perde o alvo e toma 0,5 de dano a cada 2 s.</li>
 *   <li>Forte (60 de vida, 0,4 de velocidade, 7 de dano) só na Underworld ou com "Classic Demon Soldiers";
 *       fora dela, 40 / 0,2 / 5. 1% nasce "tough", com espada Skyfather e cota de malha.</li>
 *   <li>Armadura natural +8, imune a fogo, espada especial com Aspecto Flamejante II.</li>
 * </ul>
 */
public class DemonSoldier extends Monster {
    private boolean tough;

    public DemonSoldier(EntityType<? extends DemonSoldier> type, Level level) {
        super(type, level);
        this.tough = random.nextDouble() <= 0.01;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.ARMOR, 8.0).add(Attributes.FOLLOW_RANGE, 35.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    public boolean isTough() {
        return tough;
    }

    private static void say(Player p, String text) {
        p.sendSystemMessage(Component.literal("[Demon Soldier] ").append(Component.literal(text).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC)));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (getTarget() == null) {
            Player p = findPlayerToAttack();
            if (p != null) {
                setTarget(p);
                say(p, "You will pay for your insolence.");
            }
        } else if (getTarget() instanceof Player p && p.getAbilities().invulnerable) {
            setTarget(null);
        }
        if (tickCount % 40 == 0 && hasEffect(LCEffects.DEMON_WARDING)) {
            setTarget(null);
            hurt(damageSources().magic(), 0.5f);
        }
    }

    @Nullable
    protected Player findPlayerToAttack() {
        Player p = level().getNearestPlayer(this, 16.0);
        return p != null && !LCConfig.CONFIG.DEMONS_ALWAYS_NEUTRAL.get() && !p.getAbilities().invulnerable && !p.isSpectator()
                && hasLineOfSight(p) && UnderworldEvents.isInsolent(p) ? p : null;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (!level().isClientSide && getHealth() > 0 && source.getDirectEntity() instanceof ServerPlayer p
                && getTarget() != p && !p.getAbilities().invulnerable) {
            say(p, "What a fool.");
            setTarget(p);
        }
        return hurt;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, data);
        if (!LCWorld.isUnderworld(level.getLevel()) && !LCConfig.CONFIG.CLASSIC_DEMONS.get()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.0);
            setHealth(getMaxHealth());
        }
        armDemon(level.getLevel(), random);
        return out;
    }

    protected void armDemon(ServerLevel level, RandomSource rand) {
        List<Item> swords = List.of(LCItems.SOUL_SWORD.get(), LCItems.ZOMBIE_SWORD.get(), LCItems.FEATHER_SWORD.get(),
                LCItems.ENDER_SWORD.get(), LCItems.BLAZE_SWORD.get(), LCItems.ICE_SWORD.get());
        ItemStack sword = new ItemStack(tough ? LCItems.SKYFATHER.sword.get() : swords.get(rand.nextInt(swords.size())));
        sword.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_ASPECT), 2);
        setItemInHand(InteractionHand.MAIN_HAND, sword);
        if (tough) {
            setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
            setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.CHAINMAIL_LEGGINGS));
            setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.CHAINMAIL_BOOTS));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LCWorld.DEMON_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return LCWorld.DEMON_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LCWorld.DEMON_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isTough", tough);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        tough = tag.getBoolean("isTough");
    }
}
