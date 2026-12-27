package com.rumaruka.lc.init;

import com.google.common.collect.ImmutableSet;
import com.rumaruka.lc.common.world.IceShrubFeature;
import com.rumaruka.lc.common.world.UnderworldLightFeature;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

import static com.rumaruka.lc.LightningCraft.MODID;
import static com.rumaruka.lc.misc.LCUtils.rl;

/**
 * PORT (DJ3 1.21.1): LCDimensions, LCBiomes e LCSoundEvents do original.
 * A dimensão, o bioma e o worldgen são datapack (data/lightningcraft/dimension, worldgen/...);
 * aqui ficam as chaves e o que precisa de código: POI do portal, features, partícula e sons.
 */
public class LCWorld {
    private static final DeferredRegister<PoiType> POI = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MODID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    private static final DeferredRegister<net.minecraft.world.level.levelgen.structure.StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    private static final DeferredRegister<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    /** Fase 4c: Tower, Water Temple e Rampart (o "kind" de cada uma vem do JSON da estrutura). */
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>,
            net.minecraft.world.level.levelgen.structure.StructureType<com.rumaruka.lc.common.world.UnderworldStructure>> UNDERWORLD_STRUCTURE =
            STRUCTURE_TYPES.register("underworld_structure", () -> () -> com.rumaruka.lc.common.world.UnderworldStructure.CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType,
            net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> UNDERWORLD_PIECE =
            STRUCTURE_PIECES.register("underworld_piece", () -> com.rumaruka.lc.common.world.UnderworldStructurePiece::new);

    public static final ResourceKey<Level> UNDERWORLD = ResourceKey.create(Registries.DIMENSION, rl("underworld"));
    public static final ResourceKey<DimensionType> UNDERWORLD_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, rl("underworld"));
    public static final ResourceKey<Biome> UNDERWORLD_BIOME = ResourceKey.create(Registries.BIOME, rl("underworld"));

    public static final DeferredHolder<PoiType, PoiType> UNDERWORLD_PORTAL_POI = POI.register("underworld_portal",
            () -> new PoiType(ImmutableSet.copyOf(LCBlocks.UNDER_PORTAL.get().getStateDefinition().getPossibleStates()), 0, 1));

    public static final DeferredHolder<Feature<?>, UnderworldLightFeature> UNDERWORLD_LIGHT = FEATURES.register("underworld_light",
            () -> new UnderworldLightFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, IceShrubFeature> ICE_SHRUB = FEATURES.register("ice_shrub",
            () -> new IceShrubFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> UNDER_PORTAL_PARTICLE = PARTICLES.register("under_portal",
            () -> new SimpleParticleType(false));

    /** Os nomes seguem o sounds.json do original (mob.demon_soldier.idle etc.). */
    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> SOUND_EVENTS = new LinkedHashMap<>();
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_SOUND = sound("portal.underworld");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEMON_IDLE = sound("mob.demon_soldier.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEMON_HURT = sound("mob.demon_soldier.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEMON_DEATH = sound("mob.demon_soldier.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHAST_MOAN = sound("mob.underworld_ghast.moan");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHAST_WARN = sound("mob.underworld_ghast.warn");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHAST_HURT = sound("mob.underworld_ghast.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHAST_DEATH = sound("mob.underworld_ghast.death");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        DeferredHolder<SoundEvent, SoundEvent> h = SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(rl(name)));
        SOUND_EVENTS.put(name, h);
        return h;
    }

    public static boolean isUnderworld(Level level) {
        return level.dimension() == UNDERWORLD;
    }

    public static void setup(IEventBus bus) {
        POI.register(bus);
        FEATURES.register(bus);
        PARTICLES.register(bus);
        SOUNDS.register(bus);
        STRUCTURE_TYPES.register(bus);
        STRUCTURE_PIECES.register(bus);
    }
}
