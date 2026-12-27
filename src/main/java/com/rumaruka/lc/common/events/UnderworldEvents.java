package com.rumaruka.lc.common.events;

import com.rumaruka.lc.init.LCEffects;
import com.rumaruka.lc.init.LCWorld;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static com.rumaruka.lc.LightningCraft.MODID;

/** PORT (DJ3 1.21.1): a parte da Underworld do PlayerEvents e o SkyUtils.isPlayerInsolent do original. */
@EventBusSubscriber(modid = MODID)
public class UnderworldEvents {

    /** A Visão Noturna não funciona na Underworld (no original, removida no servidor e no cliente). */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (LCWorld.isUnderworld(player.level()) && player.hasEffect(MobEffects.NIGHT_VISION)) {
            if (player.level().isClientSide) player.removeEffectNoUpdate(MobEffects.NIGHT_VISION);
            else player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    /** Os demônios atacam quem está na Underworld sem Demon Warding. */
    public static boolean isInsolent(Player player) {
        return LCWorld.isUnderworld(player.level()) && !player.hasEffect(LCEffects.DEMON_WARDING);
    }
}
