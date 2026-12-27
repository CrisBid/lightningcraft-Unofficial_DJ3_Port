package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.client.ClientLE;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;

import java.text.DecimalFormat;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemKineticSword/Pick/Axe/Spade e ItemKineticArmor. Não têm dano de ataque próprio:
 * cada golpe tira dano extra da bateria (1/5 LE por ponto), e a velocidade de mineração cresce com a carga.
 * Consertam-se com LE (Auto-Repair II, veja {@code GearEvents}) e não aceitam reparo na bigorna.
 * <p>
 * A armadura completa dá invencibilidade enquanto houver LE. No original isso aparecia só no tooltip, sem
 * efeito; aqui cada golpe bloqueado custa 0,5 LE + dano/5.
 */
public final class KineticGear {
    public static final double PROTECTION_COST = 0.5;
    public static final double PROTECTION_DAMPER = 5.0;
    private static final DecimalFormat AF = new DecimalFormat("#.#");

    private KineticGear() {
    }

    /** Marca os itens Kinetic (o IKineticGear do original). */
    public interface Marker {
    }

    static void tooltip(List<Component> tooltip, double attackDamage, boolean sneakBonus) {
        double charge = LEUserItem.addLETooltip(tooltip);
        double damage = 0;
        if (charge > 0) {
            tooltip.add(GearLore.lore("autorepair_2", ChatFormatting.GREEN));
            damage = Math.min(charge, attackDamage);
        }
        if (attackDamage <= 0) return;
        tooltip.add(Component.empty());
        if (sneakBonus && FMLEnvironment.dist.isClient() && ClientLE.shiftDown()) {
            tooltip.add(Component.translatable("lore.lightningcraft.attack_damage_sneaking", AF.format(Math.max(charge, 0))).withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatable("lore.lightningcraft.attack_damage", AF.format(damage)).withStyle(ChatFormatting.BLUE));
        }
    }

    static void inventoryTick(ItemStack stack, Level level, Entity entity) {
        if (!level.isClientSide() && entity instanceof Player player) InventoryLE.updateToolPower(stack, player);
    }

    public static class Sword extends SwordItem implements Marker {
        public static final double ATTACK_DAMAGE = 10;

        public Sword(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            InventoryLE.hitEntity(target, attacker, ATTACK_DAMAGE, true);
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return false;
        }

        @Override
        public Component getName(ItemStack stack) {
            return LEUserItem.goldName(super.getName(stack));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            KineticGear.tooltip(tooltip, ATTACK_DAMAGE, true);
        }
    }

    /** Lógica comum às ferramentas Kinetic (picareta, machado e pá). */
    static float destroySpeed(ItemStack stack, float base) {
        return InventoryLE.getEfficiency(stack, base);
    }

    static void mined(ItemStack stack, float base, LivingEntity user) {
        if (user instanceof Player player && !user.level().isClientSide()) InventoryLE.onBlockBreak(stack, player, base);
    }

    public static class Pickaxe extends PickaxeItem implements Marker {
        public static final double ATTACK_DAMAGE = 4;

        public Pickaxe(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            return destroySpeed(stack, super.getDestroySpeed(stack, state));
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
            mined(stack, super.getDestroySpeed(stack, state), user);
            return super.mineBlock(stack, level, state, pos, user);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            InventoryLE.hitEntity(target, attacker, ATTACK_DAMAGE, false);
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            KineticGear.inventoryTick(stack, level, entity);
        }

        @Override
        public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
            return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
            return !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return false;
        }

        @Override
        public Component getName(ItemStack stack) {
            return LEUserItem.goldName(super.getName(stack));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            KineticGear.tooltip(tooltip, ATTACK_DAMAGE, false);
        }
    }

    public static class Axe extends AxeItem implements Marker {
        public static final double ATTACK_DAMAGE = 9;

        public Axe(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            return destroySpeed(stack, super.getDestroySpeed(stack, state));
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
            mined(stack, super.getDestroySpeed(stack, state), user);
            return super.mineBlock(stack, level, state, pos, user);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            InventoryLE.hitEntity(target, attacker, ATTACK_DAMAGE, false);
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            KineticGear.inventoryTick(stack, level, entity);
        }

        @Override
        public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
            return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
            return !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return false;
        }

        @Override
        public Component getName(ItemStack stack) {
            return LEUserItem.goldName(super.getName(stack));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            KineticGear.tooltip(tooltip, ATTACK_DAMAGE, false);
        }
    }

    public static class Shovel extends ShovelItem implements Marker {
        public static final double ATTACK_DAMAGE = 3;

        public Shovel(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            return destroySpeed(stack, super.getDestroySpeed(stack, state));
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
            mined(stack, super.getDestroySpeed(stack, state), user);
            return super.mineBlock(stack, level, state, pos, user);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            InventoryLE.hitEntity(target, attacker, ATTACK_DAMAGE, false);
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            KineticGear.inventoryTick(stack, level, entity);
        }

        @Override
        public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
            return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
            return !ItemStack.isSameItem(oldStack, newStack);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return false;
        }

        @Override
        public Component getName(ItemStack stack) {
            return LEUserItem.goldName(super.getName(stack));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            KineticGear.tooltip(tooltip, ATTACK_DAMAGE, false);
        }
    }

    public static class Armor extends ArmorItem implements Marker {
        public Armor(Holder<ArmorMaterial> material, Type type, Properties properties) {
            super(material, type, properties);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return false;
        }

        @Override
        public Component getName(ItemStack stack) {
            return LEUserItem.goldName(super.getName(stack));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            double charge = LEUserItem.addLETooltip(tooltip);
            if (charge > 0) {
                tooltip.add(GearLore.lore("autorepair_2", ChatFormatting.GREEN));
                tooltip.add(GearLore.lore("invincibility", ChatFormatting.WHITE));
            }
        }
    }
}
