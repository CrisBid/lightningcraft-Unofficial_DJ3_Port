package com.rumaruka.lc.init;

import com.rumaruka.lc.common.menu.LightningCellMenu;
import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCMenu {

    private static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(BuiltInRegistries.MENU, MODID);

    public static void setup(IEventBus bus) {
        CONTAINERS.register(bus);
    }

    public static final DeferredHolder<MenuType<?>, MenuType<LightningCellMenu>> LIGHTNING_CELL = CONTAINERS.register("lightning_cell",
            () -> IMenuTypeExtension.create(LightningCellMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<LightningMachineMenu>> LIGHTNING_FURNACE = CONTAINERS.register("lightning_furnace",
            () -> IMenuTypeExtension.create((id, inv, buf) -> LightningMachineMenu.client(MachineLayout.FURNACE, id, inv, buf)));
    public static final DeferredHolder<MenuType<?>, MenuType<LightningMachineMenu>> LIGHTNING_CRUSHER = CONTAINERS.register("lightning_crusher",
            () -> IMenuTypeExtension.create((id, inv, buf) -> LightningMachineMenu.client(MachineLayout.CRUSHER, id, inv, buf)));
    public static final DeferredHolder<MenuType<?>, MenuType<LightningMachineMenu>> LIGHTNING_INFUSER = CONTAINERS.register("lightning_infuser",
            () -> IMenuTypeExtension.create((id, inv, buf) -> LightningMachineMenu.client(MachineLayout.INFUSER, id, inv, buf)));
}
