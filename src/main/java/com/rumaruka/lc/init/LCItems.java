package com.rumaruka.lc.init;

import com.rumaruka.lc.common.items.gear.BatteryItem;
import com.rumaruka.lc.common.items.gear.ChargedSwordItem;
import com.rumaruka.lc.common.items.gear.GearTier;
import com.rumaruka.lc.common.items.gear.GolfClubItem;
import com.rumaruka.lc.common.items.gear.HammerItem;
import com.rumaruka.lc.common.items.gear.KineticGear;
import com.rumaruka.lc.common.items.gear.LCArmorItem;
import com.rumaruka.lc.common.items.gear.LCGear;
import com.rumaruka.lc.common.items.gear.LCTools;
import com.rumaruka.lc.common.items.gear.MagnetItem;
import com.rumaruka.lc.common.items.gear.SpecialSwordItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.rumaruka.lc.LightningCraft.MODID;

/**
 * PORT (DJ3 1.21.1): itens do LightningCraft com IDs "flattened"
 * (ingot:1 → skyfather_ingot, material:12 → underpowder etc.).
 */
public class LCItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    /** Itens na ordem da aba criativa (os blocos vêm antes, por {@link LCBlocks#blocksWithItem()}). */
    private static final List<DeferredItem<? extends Item>> CREATIVE = new ArrayList<>();

    public static void setup(IEventBus bus) {
        for (DeferredBlock<? extends Block> block : LCBlocks.blocksWithItem()) {
            ITEMS.registerSimpleBlockItem(block);
        }
        ITEMS.register(bus);
    }

    private static <T extends Item> DeferredItem<T> register(String name, Supplier<T> item) {
        DeferredItem<T> holder = ITEMS.register(name, item);
        CREATIVE.add(holder);
        return holder;
    }

    private static DeferredItem<Item> simple(String name) {
        return register(name, () -> new Item(new Item.Properties()));
    }

    private static DeferredItem<Item> simple(String name, Rarity rarity, boolean foil) {
        return register(name, () -> {
            Item.Properties props = new Item.Properties().rarity(rarity);
            if (foil) props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            return new Item(props);
        });
    }

    // ---- Lingotes, nuggets e pós (ingot/nugget/dust:0..2) ----
    public static final DeferredItem<Item> ELECTRICIUM_INGOT = simple("electricium_ingot");
    public static final DeferredItem<Item> SKYFATHER_INGOT = simple("skyfather_ingot");
    public static final DeferredItem<Item> MYSTIC_INGOT = simple("mystic_ingot");
    public static final DeferredItem<Item> ELECTRICIUM_NUGGET = simple("electricium_nugget");
    public static final DeferredItem<Item> SKYFATHER_NUGGET = simple("skyfather_nugget");
    public static final DeferredItem<Item> MYSTIC_NUGGET = simple("mystic_nugget");
    public static final DeferredItem<Item> ELECTRICIUM_DUST = simple("electricium_dust");
    public static final DeferredItem<Item> SKYFATHER_DUST = simple("skyfather_dust");
    public static final DeferredItem<Item> MYSTIC_DUST = simple("mystic_dust");

    // ---- Barras e placas (rod/plate:0..9) ----
    public static final String[] ROD_METALS = {"iron", "steel", "lead", "tin", "aluminum", "gold", "copper", "electricium", "skyfather", "mystic"};
    public static final List<DeferredItem<Item>> RODS = new ArrayList<>();
    public static final List<DeferredItem<Item>> PLATES = new ArrayList<>();
    static {
        for (String metal : ROD_METALS) RODS.add(simple(metal + "_rod"));
        for (String metal : ROD_METALS) PLATES.add(simple(metal + "_plate"));
    }

    // ---- Materiais (material:0..14) ----
    public static final DeferredItem<Item> NETHER_STAR_NUGGET = simple("nether_star_nugget", Rarity.COMMON, true);
    public static final DeferredItem<Item> DIAMOND_DUST = simple("diamond_dust");
    public static final DeferredItem<Item> EMERALD_DUST = simple("emerald_dust");
    public static final DeferredItem<Item> QUARTZ_DUST = simple("quartz_dust");
    public static final DeferredItem<com.rumaruka.lc.common.items.LightningUpgradeItem> LIGHTNING_UPGRADE = register("lightning_upgrade", () -> new com.rumaruka.lc.common.items.LightningUpgradeItem(new Item.Properties()));
    public static final DeferredItem<Item> DEMON_BLOOD = register("demon_blood", () -> new Item(new Item.Properties().rarity(Rarity.RARE)) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            tooltip.add(net.minecraft.network.chat.Component.translatable(getDescriptionId() + ".desc")
                    .withStyle(net.minecraft.ChatFormatting.DARK_RED, net.minecraft.ChatFormatting.ITALIC));
        }
    });
    public static final DeferredItem<com.rumaruka.lc.common.items.UnderworldChargeItem> UNDERWORLD_CHARGE = register("underworld_charge",
            () -> new com.rumaruka.lc.common.items.UnderworldChargeItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<Item> GUARDS_BONE = simple("guards_bone", Rarity.RARE, false);
    public static final DeferredItem<Item> GUARDS_BONEMEAL = simple("guards_bonemeal", Rarity.RARE, false);
    public static final DeferredItem<Item> ENSORCELLED_CORE = simple("ensorcelled_core", Rarity.RARE, true);
    public static final DeferredItem<Item> CANNON_CORE = simple("cannon_core", Rarity.RARE, false);
    public static final DeferredItem<Item> ICHOR = simple("ichor", Rarity.EPIC, true);
    public static final DeferredItem<Item> UNDERPOWDER = simple("underpowder", Rarity.RARE, false);
    public static final DeferredItem<Item> EMPOWERED_UNDERPOWDER = simple("empowered_underpowder", Rarity.RARE, false);
    public static final DeferredItem<Item> DIVINE_UNDERPOWDER = simple("divine_underpowder", Rarity.EPIC, true);

    // ---- Fase 3: ferramentas, armas e armaduras (LCItems original) ----
    public static final DeferredItem<GolfClubItem> GOLF_CLUB = register("golf_club", () -> new GolfClubItem(6, () -> RODS.get(0).get(), new Item.Properties()));
    public static final DeferredItem<GolfClubItem> GOLDEN_GOLF_CLUB = register("golden_golf_club", () -> new GolfClubItem(18, () -> RODS.get(5).get(), new Item.Properties()));
    public static final List<DeferredItem<BatteryItem>> BATTERIES = new ArrayList<>();
    public static final List<DeferredItem<MagnetItem>> MAGNETS = new ArrayList<>();
    static {
        for (int t = 1; t <= 3; t++) {
            int tier = t;
            BATTERIES.add(register("battery_" + t, () -> new BatteryItem(tier, new Item.Properties())));
        }
        for (int t = 1; t <= 4; t++) {
            int tier = t;
            MAGNETS.add(register("item_magnet_" + t, () -> new MagnetItem(tier, new Item.Properties())));
        }
    }

    /** Espada, martelo, picareta, machado, pá, enxada e as 4 peças de armadura de uma família. */
    public static final class GearSet {
        public final DeferredItem<ChargedSwordItem> sword;
        public final DeferredItem<HammerItem> hammer;
        public final DeferredItem<LCTools.Pickaxe> pickaxe;
        public final DeferredItem<LCTools.Axe> axe;
        public final DeferredItem<LCTools.Shovel> shovel;
        public final DeferredItem<LCTools.Hoe> hoe;
        public final DeferredItem<LCArmorItem> helmet, chestplate, leggings, boots;

        GearSet(String n, GearTier g, Tier tool, Tier hammerTier, Holder<ArmorMaterial> armor, int durability) {
            hammer = register(n + "_hammer", () -> new HammerItem(hammerTier, g, new Item.Properties()));
            sword = register(n + "_sword", () -> new ChargedSwordItem(tool, g, new Item.Properties()));
            pickaxe = register(n + "_pickaxe", () -> new LCTools.Pickaxe(tool, g, new Item.Properties()));
            axe = register(n + "_axe", () -> new LCTools.Axe(tool, g, new Item.Properties()));
            shovel = register(n + "_shovel", () -> new LCTools.Shovel(tool, g, new Item.Properties()));
            hoe = register(n + "_hoe", () -> new LCTools.Hoe(tool, g, new Item.Properties()));
            helmet = armor(n + "_helmet", armor, ArmorItem.Type.HELMET, g, durability);
            chestplate = armor(n + "_chestplate", armor, ArmorItem.Type.CHESTPLATE, g, durability);
            leggings = armor(n + "_leggings", armor, ArmorItem.Type.LEGGINGS, g, durability);
            boots = armor(n + "_boots", armor, ArmorItem.Type.BOOTS, g, durability);
        }

        private static DeferredItem<LCArmorItem> armor(String name, Holder<ArmorMaterial> mat, ArmorItem.Type type, GearTier g, int durability) {
            return register(name, () -> new LCArmorItem(mat, type, g, new Item.Properties().durability(type.getDurability(durability))));
        }
    }

    public static final GearSet ELECTRICIUM = new GearSet("electricium", GearTier.ELECTRICIUM, LCGear.ELECTRICIUM, LCGear.ELECTRICIUM_HAMMER,
            LCGear.ELECTRICIUM_ARMOR, LCGear.ELECTRICIUM_DURABILITY);

    public static final DeferredItem<SpecialSwordItem> SOUL_SWORD = register("soul_sword", () -> new SpecialSwordItem(LCGear.SOUL, SpecialSwordItem.Kind.SOUL, new Item.Properties()));
    public static final DeferredItem<SpecialSwordItem> ZOMBIE_SWORD = register("zombie_sword", () -> new SpecialSwordItem(LCGear.ZOMBIE, SpecialSwordItem.Kind.ZOMBIE, new Item.Properties()));
    public static final DeferredItem<SpecialSwordItem> FEATHER_SWORD = register("feather_sword", () -> new SpecialSwordItem(LCGear.FEATHER, SpecialSwordItem.Kind.FEATHER, new Item.Properties()));
    public static final DeferredItem<SpecialSwordItem> ENDER_SWORD = register("ender_sword", () -> new SpecialSwordItem(LCGear.ENDER, SpecialSwordItem.Kind.ENDER, new Item.Properties()));
    public static final DeferredItem<SpecialSwordItem> BLAZE_SWORD = register("blaze_sword", () -> new SpecialSwordItem(LCGear.BLAZE, SpecialSwordItem.Kind.BLAZE, new Item.Properties()));
    public static final DeferredItem<SpecialSwordItem> ICE_SWORD = register("ice_sword", () -> new SpecialSwordItem(LCGear.ICE, SpecialSwordItem.Kind.ICE, new Item.Properties()));

    public static final GearSet SKYFATHER = new GearSet("skyfather", GearTier.SKYFATHER, LCGear.SKYFATHER, LCGear.SKYFATHER_HAMMER,
            LCGear.SKYFATHER_ARMOR, LCGear.SKYFATHER_DURABILITY);

    public static final DeferredItem<KineticGear.Sword> KINETIC_SWORD = register("kinetic_sword", () -> new KineticGear.Sword(LCGear.KINETIC, new Item.Properties()));
    public static final DeferredItem<KineticGear.Pickaxe> KINETIC_PICKAXE = register("kinetic_pickaxe", () -> new KineticGear.Pickaxe(LCGear.KINETIC, new Item.Properties()));
    public static final DeferredItem<KineticGear.Axe> KINETIC_AXE = register("kinetic_axe", () -> new KineticGear.Axe(LCGear.KINETIC, new Item.Properties()));
    public static final DeferredItem<KineticGear.Shovel> KINETIC_SHOVEL = register("kinetic_shovel", () -> new KineticGear.Shovel(LCGear.KINETIC, new Item.Properties()));
    public static final List<DeferredItem<KineticGear.Armor>> KINETIC_ARMOR = new ArrayList<>();
    static {
        for (ArmorItem.Type type : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
            KINETIC_ARMOR.add(register("kinetic_" + type.getName(), () -> new KineticGear.Armor(LCGear.KINETIC_ARMOR, type,
                    new Item.Properties().durability(type.getDurability(LCGear.KINETIC_DURABILITY)))));
        }
    }

    public static final GearSet MYSTIC = new GearSet("mystic", GearTier.MYSTIC, LCGear.MYSTIC, LCGear.MYSTIC_HAMMER,
            LCGear.MYSTIC_ARMOR, LCGear.MYSTIC_DURABILITY);

    // ---- Fase 5d: Lightning Guide (livro Patchouli) ----
    public static final DeferredItem<com.rumaruka.lc.common.items.LightningGuideItem> GUIDE = register("guide",
            () -> new com.rumaruka.lc.common.items.LightningGuideItem(new Item.Properties()));

    /** Só usado como ícone (aba criativa e JEI). */
    public static final DeferredItem<com.rumaruka.lc.common.items.WirelessMarkerItem> WIRELESS_MARKER = register("wireless_marker",
            () -> new com.rumaruka.lc.common.items.WirelessMarkerItem(new Item.Properties()));

    // ---- Fase 4b: ovos dos mobs da Underworld (cores do original) ----
    public static final List<DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem>> SPAWN_EGGS = new ArrayList<>();
    private static DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> egg(String name,
            java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, int bg, int fg) {
        var e = register(name + "_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(type, bg, fg, new Item.Properties()));
        SPAWN_EGGS.add(e);
        return e;
    }
    static {
        egg("demon_soldier", LCEntity.DEMON_SOLDIER, 0x282828, 0xE07220);
        egg("underworld_slime", LCEntity.UNDERWORLD_SLIME, 0x002040, 0x20A0D3);
        egg("underworld_skeleton", LCEntity.UNDERWORLD_SKELETON, 0x006161, 0x40D3D3);
        egg("underworld_silverfish", LCEntity.UNDERWORLD_SILVERFISH, 0x400000, 0xC02020);
        egg("underworld_ghast", LCEntity.UNDERWORLD_GHAST, 0x282828, 0xC0C0C0);
        egg("underworld_creeper", LCEntity.UNDERWORLD_CREEPER, 0x003C50, 0x40A0AF);
    }

    public static final DeferredItem<Item> LIGHTNING = ITEMS.register("lightning", () -> new Item(new Item.Properties()));

    /** Conteúdo da aba criativa: blocos, materiais e ferramentas. As baterias aparecem vazias e carregadas. */
    public static List<ItemStack> creativeTabItems() {
        List<ItemStack> list = new ArrayList<>();
        for (DeferredBlock<? extends Block> block : LCBlocks.blocksWithItem()) {
            list.add(new ItemStack(block.get()));
        }
        for (DeferredItem<? extends Item> item : CREATIVE) {
            list.add(new ItemStack(item.get()));
            if (item.get() instanceof BatteryItem battery) list.add(battery.charged());
        }
        for (LCFluids.Molten m : LCFluids.ALL) list.add(new ItemStack(m.bucket.get()));
        return list;
    }
}
