package com.rumaruka.lc.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class LCConfig {
    public static final LCConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.IntValue PER_USE_ENERGY;
    public final ModConfigSpec.IntValue LOST_ENERGY;
    /** PORT (DJ3 1.21.1): RFtoLEConversion do original. Quantos FE valem 1 LE; o caminho FE → LE custa 10 vezes mais. */
    public final ModConfigSpec.IntValue FE_PER_LE;
    public final ModConfigSpec.IntValue MINER_MAX_RETRIES;


    public LCConfig(ModConfigSpec.Builder builder) {
        this.PER_USE_ENERGY = builder.defineInRange("Use Energy for Tools", 100, 10, 100_000);
        this.LOST_ENERGY = builder.defineInRange("Lost Energy", 1000, 100, 100_000);
        this.FE_PER_LE = builder.comment("Quantos FE (RF) valem 1 LE. O RF Lightning Generator cobra 10 vezes isso por LE.")
                .defineInRange("FE per LE", 50, 1, 10_000);
        this.MINER_MAX_RETRIES = builder.comment("Tentativas do Lightning Miner até achar um bloco para minerar, por operação.")
                .defineInRange("Max Miner Block Search Retries", 256, 1, 4096);
    }

    static {
        Pair<LCConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(LCConfig::new);

        //Store the resulting values
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();


    }
}
