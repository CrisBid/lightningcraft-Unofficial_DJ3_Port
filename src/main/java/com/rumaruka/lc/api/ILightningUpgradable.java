package com.rumaruka.lc.api;

/**
 * PORT (DJ3 1.21.1): equivalente à capability LIGHTNING_UPGRADABLE do original.
 * Blocos com isso aceitam um Lightning Upgrade (clique com o item); ao quebrar, o upgrade cai de volta.
 */
public interface ILightningUpgradable {
    boolean isUpgraded();

    /** Aplica o upgrade; devolve false se já estava aplicado. */
    boolean applyUpgrade();
}
