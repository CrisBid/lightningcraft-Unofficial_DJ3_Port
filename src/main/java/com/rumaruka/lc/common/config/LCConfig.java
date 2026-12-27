package com.rumaruka.lc.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class LCConfig {
    public static final LCConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    /** PORT (DJ3 1.21.1): RFtoLEConversion do original. Quantos FE valem 1 LE; o caminho FE → LE custa 10 vezes mais. */
    public final ModConfigSpec.IntValue FE_PER_LE;
    public final ModConfigSpec.IntValue MINER_MAX_RETRIES;
    /** PORT (DJ3 1.21.1): autoSmelt e autoRepair do original. */
    public final ModConfigSpec.BooleanValue AUTO_SMELT;
    public final ModConfigSpec.BooleanValue AUTO_REPAIR;
    /** PORT (DJ3 1.21.1): portalEnabled e portalCooldown do original. */
    public final ModConfigSpec.BooleanValue PORTAL_ENABLED;
    public final ModConfigSpec.IntValue PORTAL_COOLDOWN;
    /** PORT (DJ3 1.21.1): demonsAlwaysNeutral, demonSoldiersInNether, classicDemons e vanillaGhastSounds do original. */
    public final ModConfigSpec.BooleanValue DEMONS_ALWAYS_NEUTRAL;
    public final ModConfigSpec.BooleanValue DEMONS_IN_NETHER;
    public final ModConfigSpec.BooleanValue CLASSIC_DEMONS;
    public final ModConfigSpec.BooleanValue VANILLA_GHAST_SOUNDS;


    public LCConfig(ModConfigSpec.Builder builder) {
        this.FE_PER_LE = builder.comment("Quantos FE (RF) valem 1 LE. O RF Lightning Generator cobra 10 vezes isso por LE.")
                .defineInRange("FE per LE", 50, 1, 10_000);
        this.MINER_MAX_RETRIES = builder.comment("Tentativas do Lightning Miner até achar um bloco para minerar, por operação.")
                .defineInRange("Max Miner Block Search Retries", 256, 1, 4096);
        this.AUTO_SMELT = builder.comment("A picareta, o machado e a pá de Skyfather e Mystic fundem o que quebram (agachado, não fundem).")
                .define("Enable Skyfather Autosmelting", true);
        this.AUTO_REPAIR = builder.comment("Os equipamentos Mystic se consertam sozinhos, 1 ponto a cada 5 segundos.")
                .define("Enable Mystic Auto-repair", true);
        this.PORTAL_ENABLED = builder.comment("Se falso, a Underworld Charge não acende mais o portal da Underworld.")
                .define("Portal Enabled", true);
        this.PORTAL_COOLDOWN = builder.comment("Ticks de espera depois de atravessar o portal da Underworld. Aumente se o jogador ficar indo e voltando.")
                .defineInRange("Portal Cooldown Time", 200, 0, 72000);
        this.DEMONS_ALWAYS_NEUTRAL = builder.comment("Se verdadeiro, os Demon Soldiers só atacam quem bater neles.")
                .define("Wuss Mode", false);
        this.DEMONS_IN_NETHER = builder.comment("Se falso, os Demon Soldiers não nascem mais no Nether.")
                .define("Demon Soldiers Spawn in Nether", true);
        this.CLASSIC_DEMONS = builder.comment("Se verdadeiro, os Demon Soldiers fora da Underworld são tão fortes quanto os de lá.")
                .define("Classic Demon Soldiers", false);
        this.VANILLA_GHAST_SOUNDS = builder.comment("Se verdadeiro, o Underghast usa os sons do Ghast comum.")
                .define("Use Vanilla Ghast Sounds", false);
    }

    static {
        Pair<LCConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(LCConfig::new);

        //Store the resulting values
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();


    }
}
