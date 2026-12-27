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


    public LCConfig(ModConfigSpec.Builder builder) {
        this.FE_PER_LE = builder.comment("Quantos FE (RF) valem 1 LE. O RF Lightning Generator cobra 10 vezes isso por LE.")
                .defineInRange("FE per LE", 50, 1, 10_000);
        this.MINER_MAX_RETRIES = builder.comment("Tentativas do Lightning Miner até achar um bloco para minerar, por operação.")
                .defineInRange("Max Miner Block Search Retries", 256, 1, 4096);
        this.AUTO_SMELT = builder.comment("A picareta, o machado e a pá de Skyfather e Mystic fundem o que quebram (agachado, não fundem).")
                .define("Enable Skyfather Autosmelting", true);
        this.AUTO_REPAIR = builder.comment("Os equipamentos Mystic se consertam sozinhos, 1 ponto a cada 5 segundos.")
                .define("Enable Mystic Auto-repair", true);
    }

    static {
        Pair<LCConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(LCConfig::new);

        //Store the resulting values
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();


    }
}
