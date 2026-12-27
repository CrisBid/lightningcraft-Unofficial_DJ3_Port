package com.rumaruka.lc.init;

import com.rumaruka.lc.common.items.tools.LightningWand;
import com.rumaruka.lc.common.items.tools.electro.*;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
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
    public static final DeferredItem<Item> DEMON_BLOOD = simple("demon_blood", Rarity.RARE, false);
    public static final DeferredItem<Item> UNDERWORLD_CHARGE = simple("underworld_charge", Rarity.RARE, false);
    public static final DeferredItem<Item> GUARDS_BONE = simple("guards_bone", Rarity.RARE, false);
    public static final DeferredItem<Item> GUARDS_BONEMEAL = simple("guards_bonemeal", Rarity.RARE, false);
    public static final DeferredItem<Item> ENSORCELLED_CORE = simple("ensorcelled_core", Rarity.RARE, true);
    public static final DeferredItem<Item> CANNON_CORE = simple("cannon_core", Rarity.RARE, false);
    public static final DeferredItem<Item> ICHOR = simple("ichor", Rarity.EPIC, true);
    public static final DeferredItem<Item> UNDERPOWDER = simple("underpowder", Rarity.RARE, false);
    public static final DeferredItem<Item> EMPOWERED_UNDERPOWDER = simple("empowered_underpowder", Rarity.RARE, false);
    public static final DeferredItem<Item> DIVINE_UNDERPOWDER = simple("divine_underpowder", Rarity.EPIC, true);

    // ---- Ferramentas da base do Rumaruka (revistas na fase 3) ----
    public static final DeferredItem<LightningWand> LIGHTNING_WAND = register("lightning_wand", () -> new LightningWand(new Item.Properties().durability(100)));
    public static final DeferredItem<LCItemPickaxe> ELECTRICIUM_PICKAXE = register("electricium_pickaxe", () -> new LCItemPickaxe(Tiers.NETHERITE, 3, 3));
    public static final DeferredItem<LCItemAxe> ELECTRICIUM_AXE = register("electricium_axe", () -> new LCItemAxe(Tiers.NETHERITE, 3, 3));
    public static final DeferredItem<LCItemHoe> ELECTRICIUM_HOE = register("electricium_hoe", () -> new LCItemHoe(Tiers.NETHERITE, 3, 3));
    public static final DeferredItem<LCItemShovel> ELECTRICIUM_SHOVEL = register("electricium_shovel", () -> new LCItemShovel(Tiers.NETHERITE, 3, 3));
    public static final DeferredItem<LCItemMagnet> ITEM_MAGNET_1 = register("item_magnet_1", () -> new LCItemMagnet(8));
    public static final DeferredItem<LCItemMagnet> ITEM_MAGNET_2 = register("item_magnet_2", () -> new LCItemMagnet(16));
    public static final DeferredItem<LCItemMagnet> ITEM_MAGNET_3 = register("item_magnet_3", () -> new LCItemMagnet(24));
    public static final DeferredItem<LCItemMagnet> ITEM_MAGNET_4 = register("item_magnet_4", () -> new LCItemMagnet(32));
    /** Só usado como ícone (aba criativa e JEI). */
    public static final DeferredItem<com.rumaruka.lc.common.items.WirelessMarkerItem> WIRELESS_MARKER = register("wireless_marker",
            () -> new com.rumaruka.lc.common.items.WirelessMarkerItem(new Item.Properties()));

    public static final DeferredItem<Item> LIGHTNING = ITEMS.register("lightning", () -> new Item(new Item.Properties()));

    /** Conteúdo da aba criativa: blocos, materiais e ferramentas (as com LE já vêm carregadas). */
    public static List<ItemStack> creativeTabItems() {
        List<ItemStack> list = new ArrayList<>();
        for (DeferredBlock<? extends Block> block : LCBlocks.blocksWithItem()) {
            list.add(new ItemStack(block.get()));
        }
        for (DeferredItem<? extends Item> item : CREATIVE) {
            ItemStack stack = new ItemStack(item.get());
            if (stack.getItem() instanceof LCItemMagnet magnet) {
                magnet.setLE(stack, magnet.getMaxEnergy());
            } else if (stack.getItem() instanceof IElectro electro) {
                electro.setLE(stack, LCUtils.getMaxEnergyTools());
            }
            list.add(stack);
        }
        return list;
    }
}
