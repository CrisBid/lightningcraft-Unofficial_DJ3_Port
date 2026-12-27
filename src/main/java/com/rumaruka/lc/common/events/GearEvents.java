package com.rumaruka.lc.common.events;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.entities.HelperZombie;
import com.rumaruka.lc.common.items.gear.ChargedSwordItem;
import com.rumaruka.lc.common.items.gear.GearTier;
import com.rumaruka.lc.common.items.gear.HammerItem;
import com.rumaruka.lc.common.items.gear.InventoryLE;
import com.rumaruka.lc.common.items.gear.KineticGear;
import com.rumaruka.lc.common.items.gear.LCEffect;
import com.rumaruka.lc.common.items.gear.LCGear;
import com.rumaruka.lc.common.items.gear.SpecialSwordItem;
import com.rumaruka.lc.init.LCEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static com.rumaruka.lc.LightningCraft.MODID;

/**
 * PORT (DJ3 1.21.1): CombatEvents e a parte de conserto do PlayerEvents do original.
 */
@EventBusSubscriber(modid = MODID)
public class GearEvents {
    /** A cada 5 s (PlayerEvents.repairTime). */
    public static final int REPAIR_TIME = 5 * 20;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    // ------------------------------------------------------------------ dano

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level) || event.getNewDamage() <= 0) return;
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof LivingEntity user && user != target) {
            ItemStack weapon = user.getMainHandItem();
            if (!weapon.isEmpty()) {
                lightningStrike(level, target, user, weapon);
                if (weapon.getItem() instanceof SpecialSwordItem sword) specialStrike(level, target, user, sword.kind());
            }
        }
        if (target instanceof Player player && direct instanceof LivingEntity attacker && attacker != player) {
            electrostaticAura(level, player, attacker);
        }
    }

    /**
     * Hand of Thor e armas carregadas. Martelos: 50% de chance, até 100% com Hand of Thor III.
     * Espadas carregadas: 15%, até 45%. Outras armas: 0%, até 10%. Agachado não sai raio.
     */
    private static void lightningStrike(ServerLevel level, LivingEntity target, LivingEntity user, ItemStack weapon) {
        int j = LCGear.enchantLevel(level, LCGear.HAND_OF_THOR, weapon);
        Item w = weapon.getItem();
        double init = w instanceof ChargedSwordItem ? (w instanceof HammerItem ? 0.5 : 0.15) : 0;
        double var = w instanceof ChargedSwordItem ? (w instanceof HammerItem ? 0.5 : 0.3) : 0.1;
        if (j == 0 && init == 0) return;
        if (!user.isShiftKeyDown() && level.getRandom().nextDouble() < init + var * j / LCGear.ENCHANT_MAX_LEVEL) {
            LCEffect.lightning(target, false, user);
            weapon.hurtAndBreak(2, user, EquipmentSlot.MAINHAND);
        }
    }

    /** Electrostatic Aura: 2% de chance por nível somado nas 4 peças de raio no atacante; cada peça gasta 4 × nível. */
    private static void electrostaticAura(ServerLevel level, Player player, LivingEntity attacker) {
        int[] lv = new int[ARMOR.length];
        int total = 0;
        for (int i = 0; i < ARMOR.length; i++) {
            lv[i] = LCGear.enchantLevel(level, LCGear.ELECTROSTATIC_AURA, player.getItemBySlot(ARMOR[i]));
            total += lv[i];
        }
        if (total > 0 && level.getRandom().nextDouble() <= total * 2 / 100D) {
            LCEffect.lightning(attacker, false, player);
            for (int i = 0; i < ARMOR.length; i++) {
                if (lv[i] > 0) player.getItemBySlot(ARMOR[i]).hurtAndBreak(4 * lv[i], player, ARMOR[i]);
            }
        }
    }

    /** Efeitos das espadas especiais (CombatEvents.handleSpecialStrike). */
    private static void specialStrike(ServerLevel level, LivingEntity target, LivingEntity user, SpecialSwordItem.Kind kind) {
        RandomSource random = level.getRandom();
        switch (kind) {
            case SOUL -> {
                // rouba 15% da vida do alvo (atravessa a armadura) e cura até 8% para o atacante
                float health = target.getHealth();
                float steal = health * 0.15F;
                target.setHealth(health - steal);
                user.heal(steal * 0.2515F * (random.nextFloat() + 1F));
            }
            case ZOMBIE -> {
                // não chama zumbi contra os próprios ajudantes
                if (target instanceof HelperZombie z && user.getUUID().equals(z.getOwnerId())) return;
                HelperZombie zombie = new HelperZombie(level, target, user);
                zombie.moveTo(target.getX() + random.nextFloat() - 0.5F, target.getY(), target.getZ() + random.nextFloat() - 0.5F,
                        random.nextFloat() * 360F, 0);
                level.addFreshEntity(zombie);
                zombie.playAmbientSound();
            }
            case FEATHER -> {
                float k = 10F;
                float yaw = user.getYRot() * Mth.DEG_TO_RAD;
                target.push(-Mth.sin(yaw) * k * 0.5F, 0.1D, Mth.cos(yaw) * k * 0.5F);
                target.setDeltaMovement(target.getDeltaMovement().multiply(0.6, 1, 0.6));
                target.hurtMarked = true;
            }
            case ENDER -> {
                float distance = 2.5F + random.nextFloat();
                float yaw = target.getYHeadRot() * Mth.DEG_TO_RAD;
                double x = target.getX() + Mth.sin(yaw) * distance;
                double z = target.getZ() - Mth.cos(yaw) * distance;
                Integer y = LCEffect.openSurface(level, Mth.floor(x), Mth.floor(z), Mth.floor(target.getY()), 6);
                if (y == null) return;
                LCEffect.ender(level, user.getX(), user.getY(), user.getZ(), x, y, z);
                float rot = target.getYHeadRot();
                if (user instanceof ServerPlayer sp) {
                    sp.teleportTo(level, x, y, z, rot, sp.getXRot());
                } else {
                    user.teleportTo(x, y, z);
                    user.setYRot(rot);
                    user.setYHeadRot(rot);
                }
            }
            case BLAZE -> target.igniteForSeconds(3600);
            case ICE -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5));
                target.addEffect(new MobEffectInstance(LCEffects.FROZEN, 60, 0));
            }
        }
        LCEffect.specialSword(kind, level, target.getX(), target.getY(), target.getZ());
    }

    /**
     * Armadura Kinetic completa: invencível enquanto houver LE. Cada golpe bloqueado custa 0,5 LE + dano/5.
     * Não bloqueia o que ignora invulnerabilidade (void, /kill).
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getAmount() <= 0) return;
        for (EquipmentSlot slot : ARMOR) {
            if (!(player.getItemBySlot(slot).getItem() instanceof KineticGear.Armor)) return;
        }
        double cost = KineticGear.PROTECTION_COST + event.getAmount() / KineticGear.PROTECTION_DAMPER;
        if (InventoryLE.drain(player, cost)) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ raios chamados por itens

    /** O raio de um item do mod não acerta quem o chamou (no original, acertava). */
    @SubscribeEvent
    public static void onStruck(EntityStruckByLightningEvent event) {
        LightningBolt bolt = event.getLightning();
        if (LCEffect.isSummoner(bolt, event.getEntity())) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ conserto

    /** Mystic: 1 de durabilidade a cada 5 s. Kinetic: a cada 2,2 s, por 1/50 LE da bateria. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        var inv = player.getInventory();
        boolean mysticTick = LCConfig.CONFIG.AUTO_REPAIR.get() && player.tickCount % REPAIR_TIME == 0;
        boolean kineticTick = player.tickCount % Mth.floor(REPAIR_TIME / InventoryLE.REPAIR_SPEED) == 0;
        if (!mysticTick && !kineticTick) return;
        for (var list : java.util.List.of(inv.items, inv.armor, inv.offhand)) {
            for (ItemStack stack : list) {
                if (stack.isEmpty() || !stack.isDamaged() || !canWrite(stack, player)) continue;
                GearTier tier = LCGear.gearTier(stack);
                if (mysticTick && tier != null && tier.isMystic()) {
                    stack.setDamageValue(stack.getDamageValue() - 1);
                } else if (kineticTick && stack.getItem() instanceof KineticGear.Marker
                        && InventoryLE.drain(player, InventoryLE.ENERGY_USAGE)) {
                    stack.setDamageValue(stack.getDamageValue() - 1);
                }
            }
        }
    }

    /** SkyUtils.canWriteItemNBT: não mexe no item enquanto ele está sendo brandido. */
    private static boolean canWrite(ItemStack stack, Player player) {
        return !(player.swinging && (player.getMainHandItem() == stack || player.getOffhandItem() == stack));
    }
}
