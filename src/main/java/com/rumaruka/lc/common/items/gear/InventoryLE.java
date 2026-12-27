package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.init.LCDataComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * PORT (DJ3 1.21.1): util/InventoryLE. Os itens Kinetic e o ímã tiram LE da bateria mais carregada do inventário
 * principal (hotbar incluída).
 */
public final class InventoryLE {
    public static final double REPAIR_SPEED = 2.25;
    public static final double BREAK_USAGE = 1 / 5D;
    public static final double ENERGY_USAGE = 1 / 50D;
    public static final double STRIKE_USAGE = 1 / 5D;
    /** Eficiência da Mystic menos 2: o teto da velocidade das ferramentas Kinetic carregadas. */
    public static final float PEAK_EFFICIENCY = 18.0f - 2;

    private InventoryLE() {
    }

    public static boolean hasLESource(Player player) {
        if (player == null) return false;
        for (ItemStack s : player.getInventory().items) {
            if (s.getItem() instanceof BatteryItem) return true;
        }
        return false;
    }

    /** A maior carga entre as baterias (o original não somava as baterias). */
    public static double getAvailablePower(Player player) {
        double power = 0;
        if (player == null) return 0;
        for (ItemStack s : player.getInventory().items) {
            if (s.getItem() instanceof BatteryItem) power = Math.max(power, BatteryItem.getStored(s));
        }
        return power;
    }

    /** A primeira bateria com pelo menos {@code needed} LE, ou vazio. */
    public static ItemStack getLESource(Player player, double needed) {
        if (player == null) return ItemStack.EMPTY;
        for (ItemStack s : player.getInventory().items) {
            if (s.getItem() instanceof BatteryItem && BatteryItem.getStored(s) >= needed) return s;
        }
        return ItemStack.EMPTY;
    }

    /** Tira {@code amount} LE de uma bateria que tenha essa carga. */
    public static boolean drain(Player player, double amount) {
        ItemStack battery = getLESource(player, amount);
        if (battery.isEmpty()) return false;
        BatteryItem.addStored(battery, -amount);
        return true;
    }

    /**
     * Golpe das armas Kinetic: até {@code normalDamage} de dano (até 50 agachado, se {@code maxDamage}),
     * limitado pela carga, ao custo de 1/5 LE por ponto de dano.
     */
    public static void hitEntity(LivingEntity target, LivingEntity user, double normalDamage, boolean maxDamage) {
        if (!(user instanceof Player player)) return;
        double charge = getAvailablePower(player);
        boolean sneaking = player.isShiftKeyDown() && maxDamage;
        float damage = (float) Math.min(charge, sneaking ? 50 : normalDamage);
        if (damage > 0) {
            drain(player, damage * STRIKE_USAGE);
            DamageSource source = player.damageSources().playerAttack(player);
            target.hurt(source, damage);
        }
    }

    /** Velocidade de mineração das ferramentas Kinetic: cresce com a carga, até {@link #PEAK_EFFICIENCY}. */
    public static float getEfficiency(ItemStack tool, float baseEff) {
        double charge = tool.getOrDefault(LCDataComponent.AVAILABLE_LE.get(), 0.0);
        if (charge <= 0) return baseEff;
        double multiplier = PEAK_EFFICIENCY / baseEff;
        return baseEff * (float) Math.min(charge / BREAK_USAGE, multiplier);
    }

    /** Copia a carga disponível para a ferramenta (o cliente precisa dela para a velocidade). */
    public static void updateToolPower(ItemStack tool, Player player) {
        double power = getAvailablePower(player);
        if (tool.getOrDefault(LCDataComponent.AVAILABLE_LE.get(), -1.0) != power) {
            tool.set(LCDataComponent.AVAILABLE_LE.get(), power);
        }
    }

    /** Custo de quebrar um bloco com uma ferramenta Kinetic. */
    public static void onBlockBreak(ItemStack tool, Player player, float baseEff) {
        double charge = getAvailablePower(player);
        double take = Math.min(charge, PEAK_EFFICIENCY / baseEff) * ENERGY_USAGE;
        if (take > 0) drain(player, take);
        updateToolPower(tool, player);
    }
}
