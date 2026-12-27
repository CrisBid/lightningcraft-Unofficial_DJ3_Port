package com.rumaruka.lc.init;

import com.rumaruka.lc.common.entities.HelperZombie;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCEntity {

    private static final DeferredRegister<EntityType<?>> ENTITYS = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MODID);

    /** PORT (DJ3 1.21.1): o zumbi da Undead Sword (helper_zombie no original). */
    public static final DeferredHolder<EntityType<?>, EntityType<HelperZombie>> HELPER_ZOMBIE = ENTITYS.register("helper_zombie",
            () -> EntityType.Builder.<HelperZombie>of(HelperZombie::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8).build("helper_zombie"));

    public static void setup(IEventBus bus) {
        ENTITYS.register(bus);
        bus.addListener(LCEntity::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HELPER_ZOMBIE.get(), Zombie.createAttributes().build());
    }
}
