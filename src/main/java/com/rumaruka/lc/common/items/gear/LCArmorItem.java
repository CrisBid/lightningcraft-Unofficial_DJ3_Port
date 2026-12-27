package com.rumaruka.lc.common.items.gear;

import com.google.common.base.Suppliers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

import static com.rumaruka.lc.misc.LCUtils.rl;

/**
 * PORT (DJ3 1.21.1): ItemElecArmor, ItemSkyArmor e ItemMysticArmor.
 * <p>
 * Vestidas, as peças Skyfather e Mystic dão um efeito por segundo (o IPotionEffectProvider do original):
 * <ul>
 *   <li>Capacete: Visão Noturna (Mystic: também Respiração Aquática).</li>
 *   <li>Peitoral: Resistência I (Mystic: II).</li>
 *   <li>Calças: Resistência ao Fogo (Mystic: também Saturação).</li>
 *   <li>Botas: Salto II (Mystic: III), +35% de velocidade (Mystic: +55%) e passo de 1 bloco (Mystic: 2).</li>
 * </ul>
 * Na 1.12 o passo e a velocidade eram aplicados por evento e o passo voltava ao normal agachado; aqui são
 * atributos da bota.
 */
public class LCArmorItem extends ArmorItem implements GearTier.Holder {
    private static final float WALK_SKY = 0.35123F, WALK_MYSTIC = 0.55123F;
    /** Passo do original (1,01789 e o dobro) menos o passo padrão da 1.21 (0,6). */
    private static final float STEP_SKY = 1.01789F - 0.6F, STEP_MYSTIC = 2.03578F - 0.6F;

    private final GearTier gearTier;
    private final Supplier<ItemAttributeModifiers> modifiers;

    public LCArmorItem(Holder<ArmorMaterial> material, Type type, GearTier gearTier, Properties properties) {
        super(material, type, properties.rarity(gearTier.rarity));
        this.gearTier = gearTier;
        this.modifiers = Suppliers.memoize(() -> {
            ItemAttributeModifiers base = super.getDefaultAttributeModifiers();
            if (type != Type.BOOTS || !gearTier.isSky()) return base;
            boolean mystic = gearTier.isMystic();
            return base.withModifierAdded(Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(rl("boots_speed"), mystic ? WALK_MYSTIC : WALK_SKY, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                            EquipmentSlotGroup.FEET)
                    .withModifierAdded(Attributes.STEP_HEIGHT,
                            new AttributeModifier(rl("boots_step"), mystic ? STEP_MYSTIC : STEP_SKY, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.FEET);
        });
    }

    @Override
    public GearTier gearTier() {
        return gearTier;
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return modifiers.get();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !gearTier.isSky() || !(entity instanceof Player player)) return;
        if (level.getGameTime() % 20 != 0 || player.getItemBySlot(getEquipmentSlot()) != stack) return;
        boolean mystic = gearTier.isMystic();
        switch (getType()) {
            case HELMET -> {
                give(player, MobEffects.NIGHT_VISION, 300, 0);
                if (mystic) give(player, MobEffects.WATER_BREATHING, 60, 0);
            }
            case CHESTPLATE -> give(player, MobEffects.DAMAGE_RESISTANCE, 30, mystic ? 1 : 0);
            case LEGGINGS -> {
                give(player, MobEffects.FIRE_RESISTANCE, 30, 0);
                if (mystic) give(player, MobEffects.SATURATION, 30, 0);
            }
            case BOOTS -> give(player, MobEffects.JUMP, 30, mystic ? 3 : 2);
            default -> {
            }
        }
    }

    private static void give(Player player, Holder<MobEffect> effect, int ticks, int amp) {
        player.addEffect(new MobEffectInstance(effect, ticks, amp, true, false));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GearLore.autoRepair(gearTier, tooltip);
        if (!gearTier.isSky()) return;
        boolean mystic = gearTier.isMystic();
        switch (getType()) {
            case HELMET -> {
                tooltip.add(GearLore.lore("skyhelm", ChatFormatting.WHITE));
                if (mystic) tooltip.add(GearLore.lore("mystichelm", ChatFormatting.AQUA));
            }
            case CHESTPLATE -> tooltip.add(GearLore.lore(mystic ? "mysticchest" : "skychest", ChatFormatting.DARK_RED));
            case LEGGINGS -> {
                tooltip.add(GearLore.lore("skylegs", ChatFormatting.GOLD));
                if (mystic) tooltip.add(GearLore.lore("mysticlegs", ChatFormatting.DARK_GREEN));
            }
            case BOOTS -> tooltip.add(GearLore.lore(mystic ? "mysticboots" : "skyboots", ChatFormatting.YELLOW));
            default -> {
            }
        }
    }
}
