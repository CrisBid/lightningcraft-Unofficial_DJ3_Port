package com.rumaruka.lc.init;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.entities.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCEntity {

    private static final DeferredRegister<EntityType<?>> ENTITYS = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MODID);

    /** PORT (DJ3 1.21.1): o zumbi da Undead Sword (helper_zombie no original). */
    public static final DeferredHolder<EntityType<?>, EntityType<HelperZombie>> HELPER_ZOMBIE = ENTITYS.register("helper_zombie",
            () -> EntityType.Builder.<HelperZombie>of(HelperZombie::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8).build("helper_zombie"));

    // ---- Fase 4b: mobs da Underworld ----
    public static final DeferredHolder<EntityType<?>, EntityType<DemonSoldier>> DEMON_SOLDIER = ENTITYS.register("demon_soldier",
            () -> EntityType.Builder.<DemonSoldier>of(DemonSoldier::new, MobCategory.MONSTER).fireImmune()
                    .sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(8).build("demon_soldier"));
    public static final DeferredHolder<EntityType<?>, EntityType<UnderworldCreeper>> UNDERWORLD_CREEPER = ENTITYS.register("underworld_creeper",
            () -> EntityType.Builder.<UnderworldCreeper>of(UnderworldCreeper::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.7F).clientTrackingRange(8).build("underworld_creeper"));
    public static final DeferredHolder<EntityType<?>, EntityType<UnderworldSkeleton>> UNDERWORLD_SKELETON = ENTITYS.register("underworld_skeleton",
            () -> EntityType.Builder.<UnderworldSkeleton>of(UnderworldSkeleton::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.99F).eyeHeight(1.74F).ridingOffset(-0.7F).clientTrackingRange(8).build("underworld_skeleton"));
    public static final DeferredHolder<EntityType<?>, EntityType<UnderworldSilverfish>> UNDERWORLD_SILVERFISH = ENTITYS.register("underworld_silverfish",
            () -> EntityType.Builder.<UnderworldSilverfish>of(UnderworldSilverfish::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F).eyeHeight(0.26F).clientTrackingRange(8).build("underworld_silverfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<UnderworldSlime>> UNDERWORLD_SLIME = ENTITYS.register("underworld_slime",
            () -> EntityType.Builder.<UnderworldSlime>of(UnderworldSlime::new, MobCategory.MONSTER)
                    .sized(0.52F, 0.52F).eyeHeight(0.325F).spawnDimensionsScale(4.0F).clientTrackingRange(8).build("underworld_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<UnderworldGhast>> UNDERWORLD_GHAST = ENTITYS.register("underworld_ghast",
            () -> EntityType.Builder.<UnderworldGhast>of(UnderworldGhast::new, MobCategory.MONSTER).fireImmune()
                    .sized(3.0F, 3.0F).eyeHeight(1.95F).clientTrackingRange(10).build("underworld_ghast"));

    // ---- Fase 4b: TNTs e o tiro do canhão ----
    public static final DeferredHolder<EntityType<?>, EntityType<LCPrimedTnt>> LC_TNT = ENTITYS.register("lc_tnt_primed",
            () -> EntityType.Builder.<LCPrimedTnt>of(LCPrimedTnt::new, MobCategory.MISC).fireImmune()
                    .sized(0.98F, 0.98F).eyeHeight(0.15F).clientTrackingRange(10).updateInterval(10).build("lc_tnt_primed"));
    public static final DeferredHolder<EntityType<?>, EntityType<ElectricAttack>> ELECTRIC_ATTACK = ENTITYS.register("lc_electric_attack",
            () -> EntityType.Builder.<ElectricAttack>of(ElectricAttack::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build("lc_electric_attack"));

    public static void setup(IEventBus bus) {
        ENTITYS.register(bus);
        bus.addListener(LCEntity::attributes);
        bus.addListener(LCEntity::spawnPlacements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HELPER_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(DEMON_SOLDIER.get(), DemonSoldier.createAttributes().build());
        event.put(UNDERWORLD_CREEPER.get(), UnderworldCreeper.createAttributes().build());
        event.put(UNDERWORLD_SKELETON.get(), UnderworldSkeleton.createAttributes().build());
        event.put(UNDERWORLD_SILVERFISH.get(), UnderworldSilverfish.createAttributes().build());
        event.put(UNDERWORLD_SLIME.get(), UnderworldSlime.createAttributes().build());
        event.put(UNDERWORLD_GHAST.get(), UnderworldGhast.createAttributes().build());
    }

    /** O Demon Soldier nasce em qualquer luz, como os mobs do Nether; lá ele respeita a config "Demon Soldiers Spawn in Nether". */
    static boolean demonSpawn(EntityType<? extends Monster> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (reason == MobSpawnType.NATURAL && level.getLevel().dimension() == Level.NETHER && !LCConfig.CONFIG.DEMONS_IN_NETHER.get()) return false;
        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** As regras do vanilla pedem o EntityType exato (Silverfish, MagmaCube, Ghast); nossos mobs são subclasses. */
    @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> cast(EntityType<?> type) {
        return (EntityType<T>) type;
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var ground = SpawnPlacementTypes.ON_GROUND;
        var hm = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var op = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(DEMON_SOLDIER.get(), ground, hm, LCEntity::demonSpawn, op);
        event.register(UNDERWORLD_CREEPER.get(), ground, hm, Monster::checkMonsterSpawnRules, op);
        event.register(UNDERWORLD_SKELETON.get(), ground, hm, Monster::checkMonsterSpawnRules, op);
        event.register(UNDERWORLD_SILVERFISH.get(), ground, hm, (t, l, r, p, rnd) -> Silverfish.checkSilverfishSpawnRules(cast(t), l, r, p, rnd), op);
        event.register(UNDERWORLD_SLIME.get(), ground, hm, (t, l, r, p, rnd) -> MagmaCube.checkMagmaCubeSpawnRules(cast(t), l, r, p, rnd), op);
        event.register(UNDERWORLD_GHAST.get(), ground, hm, (t, l, r, p, rnd) -> Ghast.checkGhastSpawnRules(cast(t), l, r, p, rnd), op);
    }
}
