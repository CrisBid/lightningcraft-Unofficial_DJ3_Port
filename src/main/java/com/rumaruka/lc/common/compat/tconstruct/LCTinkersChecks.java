package com.rumaruka.lc.common.compat.tconstruct;

import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Conferências dos dados do Tinkers, usadas pelo GameTest (só é carregada com o Tinkers presente). */
public final class LCTinkersChecks {
    private LCTinkersChecks() {}

    /** Devolve os problemas encontrados; vazio quando os materiais e modificadores carregaram como o datapack diz. */
    public static List<String> check() {
        List<String> problems = new ArrayList<>();
        // material → (durabilidade da cabeça, traits esperados)
        Map<String, List<String>> expected = Map.of(
                "electricium", List.of("lightningcraft:lightning"),
                "skyfather", List.of("lightningcraft:lightning", "tconstruct:autosmelt"),
                "mystic", List.of("lightningcraft:lightning", "tconstruct:autosmelt", "lightningcraft:repair"));
        Map<String, Integer> durability = Map.of("electricium", 800, "skyfather", 1000, "mystic", 1200);
        var registry = MaterialRegistry.getInstance();
        for (var e : expected.entrySet()) {
            MaterialId id = new MaterialId("lightningcraft", e.getKey());
            IMaterial material = MaterialRegistry.getMaterial(id);
            if (material == IMaterial.UNKNOWN || !material.getIdentifier().equals(id)) {
                problems.add("material não carregou: " + id);
                continue;
            }
            var head = registry.<HeadMaterialStats>getMaterialStats(id, HeadMaterialStats.ID);
            if (head.isEmpty()) problems.add("sem stats de cabeça: " + id);
            else if (head.get().durability() != durability.get(e.getKey()))
                problems.add("durabilidade de " + id + ": " + head.get().durability());
            List<String> traits = registry.getDefaultTraits(id).stream().map(ModifierEntry::getId).map(Object::toString).toList();
            if (!traits.equals(e.getValue())) problems.add("traits de " + id + ": " + traits);
        }
        for (String m : List.of("lightning", "repair")) {
            ModifierId id = new ModifierId("lightningcraft", m);
            if (!ModifierManager.getValue(id).getId().equals(id)) problems.add("modificador não carregou: " + id);
        }
        return problems;
    }
}
