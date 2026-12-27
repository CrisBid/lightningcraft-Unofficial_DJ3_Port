package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.init.LCItems;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import static com.rumaruka.lc.LightningCraft.MODID;
import static com.rumaruka.lc.misc.LCUtils.rl;

/**
 * PORT (DJ3 1.21.1): materiais de ferramenta e de armadura do LCItems original e as chaves dos encantamentos.
 * Os números são os do original (nível de colheita, usos, eficiência, dano e encantabilidade).
 */
public final class LCGear {
    private LCGear() {
    }

    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);

    public static void setup(IEventBus bus) {
        ARMOR_MATERIALS.register(bus);
    }

    // ---- Ferramentas. Colheita 4, 5 e 6 do original: na 1.21 não há nível acima de netherite. ----
    private static Tier tier(TagKey<Block> incorrect, int uses, float speed, float damage, int ench, Supplier<Ingredient> repair) {
        return new SimpleTier(incorrect, uses, speed, damage, ench, repair);
    }

    public static final Tier ELECTRICIUM = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3000, 14.0f, 5.0f, 22, () -> Ingredient.of(LCItems.ELECTRICIUM_INGOT.get()));
    public static final Tier ELECTRICIUM_HAMMER = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3500, 16.0f, 9.0f, 22, () -> Ingredient.of(LCItems.ELECTRICIUM_INGOT.get()));
    public static final Tier SKYFATHER = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3500, 18.0f, 6.5f, 30, () -> Ingredient.of(LCItems.SKYFATHER_INGOT.get()));
    public static final Tier SKYFATHER_HAMMER = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3500, 18.0f, 12.0f, 30, () -> Ingredient.of(LCItems.SKYFATHER_INGOT.get()));
    public static final Tier MYSTIC = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4000, 18.0f, 8.0f, 30, () -> Ingredient.of(LCItems.MYSTIC_INGOT.get()));
    public static final Tier MYSTIC_HAMMER = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4000, 18.0f, 15.0f, 30, () -> Ingredient.of(LCItems.MYSTIC_INGOT.get()));
    /** Kinetic Shard: colheita 3 (diamante), 100 usos, eficiência 1. O dano e a velocidade vêm do LE. Sem reparo. */
    public static final Tier KINETIC = tier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 100, 1.0f, 0.0f, 1, () -> Ingredient.EMPTY);

    // ---- Espadas especiais (colheita 1, pedra) ----
    public static final Tier SOUL = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 150, 4.0f, 1.5f, 10, () -> Ingredient.of(Blocks.SOUL_SAND));
    public static final Tier ZOMBIE = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 4.0f, 1.0f, 10, () -> Ingredient.of(Items.ROTTEN_FLESH));
    public static final Tier FEATHER = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 4.0f, 1.0f, 10, () -> Ingredient.of(Items.FEATHER));
    public static final Tier ENDER = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 200, 4.0f, 1.5f, 10, () -> Ingredient.of(Items.ENDER_PEARL));
    public static final Tier BLAZE = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 150, 4.0f, 1.0f, 10, () -> Ingredient.of(Items.BLAZE_ROD));
    public static final Tier ICE = tier(BlockTags.INCORRECT_FOR_STONE_TOOL, 100, 4.0f, 0.5f, 10, () -> Ingredient.of(Blocks.PACKED_ICE));

    // ---- Armaduras. Defesa na ordem do original {botas, calças, peitoral, capacete}. ----
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> armor(String name, int[] def, int ench, float toughness, Supplier<Ingredient> repair) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
            m.put(ArmorItem.Type.BOOTS, def[0]);
            m.put(ArmorItem.Type.LEGGINGS, def[1]);
            m.put(ArmorItem.Type.CHESTPLATE, def[2]);
            m.put(ArmorItem.Type.HELMET, def[3]);
            m.put(ArmorItem.Type.BODY, def[2]);
        }), ench, SoundEvents.ARMOR_EQUIP_GOLD, repair, List.of(new ArmorMaterial.Layer(rl(name))), toughness, 0.0f));
    }

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ELECTRICIUM_ARMOR = armor("electricium", new int[]{3, 6, 8, 4}, 25, 2.0f, () -> Ingredient.of(LCItems.ELECTRICIUM_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SKYFATHER_ARMOR = armor("skyfather", new int[]{3, 7, 8, 4}, 20, 2.5f, () -> Ingredient.of(LCItems.SKYFATHER_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MYSTIC_ARMOR = armor("mystic", new int[]{4, 7, 8, 4}, 15, 3.0f, () -> Ingredient.of(LCItems.MYSTIC_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> KINETIC_ARMOR = armor("kinetic", new int[]{1, 3, 5, 2}, 1, 0.0f, () -> Ingredient.EMPTY);
    /** Multiplicador de durabilidade do original (ArmorHelper.addArmorMaterial). */
    public static final int ELECTRICIUM_DURABILITY = 40, SKYFATHER_DURABILITY = 50, MYSTIC_DURABILITY = 60, KINETIC_DURABILITY = 4;

    // ---- Encantamentos (data/lightningcraft/enchantment) ----
    public static final ResourceKey<Enchantment> HAND_OF_THOR = ResourceKey.create(Registries.ENCHANTMENT, rl("hand_of_thor"));
    public static final ResourceKey<Enchantment> ELECTROSTATIC_AURA = ResourceKey.create(Registries.ENCHANTMENT, rl("elec_aura"));
    public static final int ENCHANT_MAX_LEVEL = 3;

    /** Nível do encantamento no item (0 se o encantamento não estiver no registro). */
    public static int enchantLevel(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return level.registryAccess().lookup(Registries.ENCHANTMENT)
                .flatMap(r -> r.get(key))
                .map(h -> EnchantmentHelper.getItemEnchantmentLevel((Holder<Enchantment>) h, stack))
                .orElse(0);
    }

    /** Família do item, ou null. */
    public static GearTier gearTier(ItemStack stack) {
        return stack.getItem() instanceof GearTier.Holder h ? h.gearTier() : null;
    }
}
