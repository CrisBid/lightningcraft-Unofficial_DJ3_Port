package com.rumaruka.lc.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

import static com.rumaruka.lc.LightningCraft.MODID;

/**
 * PORT (DJ3 1.21.1): LCFluids do original — Electricium, Skyfather e Mystic fundidos, com balde e bloco.
 * No original eram registrados para a smeltery do Tinkers e para o Crucible do Thermal; aqui as receitas
 * do Tinkers vêm em JSON condicional (fase 5a).
 */
public class LCFluids {
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, MODID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final class Molten {
        public final String metal;
        /** Cor ARGB do original (createFluid). */
        public final int color;
        public final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        public final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;
        public final DeferredBlock<LiquidBlock> block;
        public final DeferredItem<BucketItem> bucket;

        Molten(String metal, int temperature, int color) {
            this.metal = metal;
            this.color = color;
            String id = "molten_" + metal;
            // createFluid(name, 2000, 10000, temperatura, 12, cor): densidade, viscosidade e luz do original.
            type = TYPES.register(id, () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid." + MODID + "." + id)
                    .density(2000).viscosity(10000).temperature(temperature).lightLevel(12)
                    .canSwim(false).canDrown(false).pathType(PathType.LAVA).adjacentPathType(null)
                    .motionScale(0.0023333333333333335D).fallDistanceModifier(0f).canExtinguish(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)));
            source = FLUIDS.register(id, () -> new BaseFlowingFluid.Source(properties()));
            flowing = FLUIDS.register("flowing_" + id, () -> new BaseFlowingFluid.Flowing(properties()));
            block = BLOCKS.register(id, () -> new LiquidBlock(source.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.FIRE).replaceable().noCollission().strength(100f).lightLevel(s -> 12)
                    .pushReaction(PushReaction.DESTROY).noLootTable().liquid()));
            bucket = ITEMS.register(id + "_bucket", () -> new BucketItem(source.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).rarity(Rarity.UNCOMMON)));
        }

        private BaseFlowingFluid.Properties properties() {
            return new BaseFlowingFluid.Properties(type, source, flowing).bucket(bucket).block(block)
                    .slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30).explosionResistance(100f);
        }

        public FlowingFluid fluid() {
            return source.get();
        }
    }

    public static final List<Molten> ALL = new ArrayList<>();
    public static final Molten ELECTRICIUM = add(new Molten("electricium", 800, 0xFF20FAFA));
    public static final Molten SKYFATHER = add(new Molten("skyfather", 900, 0xFF343434));
    public static final Molten MYSTIC = add(new Molten("mystic", 1000, 0xFFB40000));

    private static Molten add(Molten m) {
        ALL.add(m);
        return m;
    }

    public static void setup(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
