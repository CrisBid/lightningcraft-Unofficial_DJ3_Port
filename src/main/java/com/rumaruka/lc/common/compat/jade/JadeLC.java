package com.rumaruka.lc.common.compat.jade;

import com.rumaruka.lc.api.ILightningUpgradable;
import com.rumaruka.lc.common.blocks.LCEntityBlock;
import com.rumaruka.lc.common.tiles.LightningCellBE;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * PORT (DJ3 1.21.1), fase 5b: Jade no lugar do {@code WailaTileHandler} do original, que mostrava a capacidade da
 * Lightning Cell e "(Upgraded)" nos blocos com o Lightning Upgrade. Aqui a cell mostra também a carga atual.
 * Os dados vêm do servidor, porque a carga e o upgrade não são sincronizados com o cliente.
 */
@WailaPlugin
public class JadeLC implements IWailaPlugin {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("lightningcraft", "lightning_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(Provider.INSTANCE, LightningCellBE.class);
        registration.registerBlockDataProvider(Provider.INSTANCE, com.rumaruka.lc.common.tiles.LightningMachineBE.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Provider.INSTANCE, LCEntityBlock.class);
    }

    /** Grava a carga da cell e o upgrade; devolve false quando o bloco não tem nada a mostrar. */
    public static boolean writeData(CompoundTag data, BlockEntity be) {
        boolean any = false;
        if (be instanceof LightningCellBE cell) {
            data.putDouble("lcStored", cell.getStoredPower());
            data.putDouble("lcMax", cell.getMaxPower());
            data.putBoolean("lcCreative", cell.isCreative());
            any = true;
        }
        if (be instanceof ILightningUpgradable up) {
            data.putBoolean("lcUpgraded", up.isUpgraded());
            any = true;
        }
        return any;
    }

    /** As linhas do tooltip a partir dos dados do servidor. */
    public static java.util.List<Component> lines(CompoundTag data) {
        java.util.List<Component> out = new java.util.ArrayList<>();
        if (data.contains("lcMax")) {
            if (data.getBoolean("lcCreative")) out.add(Component.translatable("jade.lightningcraft.creative_power"));
            else out.add(Component.translatable("jade.lightningcraft.power",
                    String.format("%.0f", data.getDouble("lcStored")), String.format("%.0f", data.getDouble("lcMax"))));
        }
        if (data.getBoolean("lcUpgraded")) out.add(Component.translatable("jade.lightningcraft.upgraded"));
        return out;
    }

    enum Provider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            for (Component line : lines(accessor.getServerData())) tooltip.add(line);
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            writeData(data, accessor.getBlockEntity());
        }

        @Override
        public boolean shouldRequestData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof LightningCellBE || accessor.getBlockEntity() instanceof ILightningUpgradable;
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
