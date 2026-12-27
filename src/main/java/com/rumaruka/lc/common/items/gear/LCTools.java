package com.rumaruka.lc.common.items.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemPickaxeLC, ItemAxeLC, ItemSpadeLC e ItemHoeLC com as versões Sky e Mystic.
 * A autofundição fica no loot modifier {@code lightningcraft:auto_smelt}.
 */
public final class LCTools {
    private LCTools() {
    }

    public static class Pickaxe extends PickaxeItem implements GearTier.Holder {
        private final GearTier gearTier;

        public Pickaxe(Tier tier, GearTier gearTier, Properties properties) {
            super(tier, properties.rarity(gearTier.rarity).attributes(DiggerItem.createAttributes(tier, 1.0f, -2.8f + gearTier.speedBonus)));
            this.gearTier = gearTier;
        }

        @Override
        public GearTier gearTier() {
            return gearTier;
        }

        @Override
        public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
            int base = super.getEnchantmentLevel(stack, enchantment);
            return gearTier.isMystic() ? MysticFortune.level(base, enchantment) : base;
        }

        @Override
        public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
            ItemEnchantments base = super.getAllEnchantments(stack, lookup);
            return gearTier.isMystic() ? MysticFortune.all(base, lookup) : base;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            GearLore.autoRepair(gearTier, tooltip);
            GearLore.autoSmelt(stack, gearTier, tooltip);
        }
    }

    public static class Axe extends AxeItem implements GearTier.Holder {
        private final GearTier gearTier;

        /** O original usava o ItemAxeNotStupid: dano base 5 e velocidade -3,2. */
        public Axe(Tier tier, GearTier gearTier, Properties properties) {
            super(tier, properties.rarity(gearTier.rarity).attributes(DiggerItem.createAttributes(tier, 5.0f, -3.2f + gearTier.speedBonus)));
            this.gearTier = gearTier;
        }

        @Override
        public GearTier gearTier() {
            return gearTier;
        }

        @Override
        public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
            int base = super.getEnchantmentLevel(stack, enchantment);
            return gearTier.isMystic() ? MysticFortune.level(base, enchantment) : base;
        }

        @Override
        public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
            ItemEnchantments base = super.getAllEnchantments(stack, lookup);
            return gearTier.isMystic() ? MysticFortune.all(base, lookup) : base;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            GearLore.autoRepair(gearTier, tooltip);
            GearLore.autoSmelt(stack, gearTier, tooltip);
        }
    }

    public static class Shovel extends ShovelItem implements GearTier.Holder {
        private final GearTier gearTier;

        public Shovel(Tier tier, GearTier gearTier, Properties properties) {
            super(tier, properties.rarity(gearTier.rarity).attributes(DiggerItem.createAttributes(tier, 1.5f, -3.0f + gearTier.speedBonus)));
            this.gearTier = gearTier;
        }

        @Override
        public GearTier gearTier() {
            return gearTier;
        }

        @Override
        public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
            int base = super.getEnchantmentLevel(stack, enchantment);
            return gearTier.isMystic() ? MysticFortune.level(base, enchantment) : base;
        }

        @Override
        public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
            ItemEnchantments base = super.getAllEnchantments(stack, lookup);
            return gearTier.isMystic() ? MysticFortune.all(base, lookup) : base;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            GearLore.autoRepair(gearTier, tooltip);
            GearLore.autoSmelt(stack, gearTier, tooltip);
        }
    }

    /**
     * Enxada. A Skyfather e a Mystic têm Quick Farm: lavram 3 blocos em linha na direção do olhar, ou 5×5
     * se o bloco clicado já for terra arada. Agachado, funcionam como enxada comum.
     */
    public static class Hoe extends HoeItem implements GearTier.Holder {
        private final GearTier gearTier;

        /** Na 1.12 a enxada tinha dano 1 e velocidade (dano do material - 3). */
        public Hoe(Tier tier, GearTier gearTier, Properties properties) {
            super(tier, properties.rarity(gearTier.rarity).attributes(
                    HoeItem.createAttributes(tier, -tier.getAttackDamageBonus(), tier.getAttackDamageBonus() - 3.0f)));
            this.gearTier = gearTier;
        }

        @Override
        public GearTier gearTier() {
            return gearTier;
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player player = context.getPlayer();
            if (!gearTier.isSky() || player == null || player.isShiftKeyDown()) return super.useOn(context);
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            Direction face = context.getClickedFace();
            int dir = Mth.floor(player.getYRot() * 4.0F / 360.0F + 0.5D) & 3;
            int xMode = (dir == 0 || dir == 2) ? 0 : 1;
            int zMode = 1 - xMode;
            for (int i = -1; i <= 1; i++) {
                BlockPos p = pos.offset(i * xMode, 0, i * zMode);
                if (!canFarm(level, p, face)) {
                    return i == 0 ? InteractionResult.FAIL : super.useOn(context);
                }
            }
            boolean any = false;
            if (level.getBlockState(pos).is(Blocks.FARMLAND)) {
                for (int i = -2; i <= 2; i++) {
                    for (int j = -2; j <= 2; j++) {
                        any |= tillAt(context, pos.offset(i, 0, j)).consumesAction();
                    }
                }
            } else {
                for (int i = -1; i <= 1; i++) {
                    any |= tillAt(context, pos.offset(i * xMode, 0, i * zMode)).consumesAction();
                }
            }
            return any ? InteractionResult.sidedSuccess(level.isClientSide()) : InteractionResult.FAIL;
        }

        private static boolean canFarm(Level level, BlockPos p, Direction face) {
            Block block = level.getBlockState(p).getBlock();
            return face != Direction.DOWN && level.getBlockState(p.above()).canBeReplaced()
                    && (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.FARMLAND);
        }

        private InteractionResult tillAt(UseOnContext context, BlockPos p) {
            if (context.getItemInHand().isEmpty()) return InteractionResult.PASS;
            Vec3 hit = Vec3.atCenterOf(p).relative(context.getClickedFace(), 0.5);
            UseOnContext ctx = new UseOnContext(context.getLevel(), context.getPlayer(), context.getHand(), context.getItemInHand(),
                    new BlockHitResult(hit, context.getClickedFace(), p, false));
            return super.useOn(ctx);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            GearLore.autoRepair(gearTier, tooltip);
            if (gearTier.isSky()) tooltip.add(GearLore.lore("quickfarm", ChatFormatting.DARK_GREEN));
        }
    }
}
