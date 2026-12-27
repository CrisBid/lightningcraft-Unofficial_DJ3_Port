package com.rumaruka.lc.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/**
 * PORT (DJ3 1.21.1), fase 5d: o {@code ItemLightningGuide} do original. O texto do {@code GuiLightningGuide} virou
 * o livro Patchouli {@code lightningcraft:guide}; este item só o abre.
 * <p>
 * As 3 edições do original (base, Skyfather e Underworld) voltam a funcionar: no 1.12 final o desbloqueio estava
 * comentado e o livro ficava sempre na edição base. Aqui as edições seguem os advancements
 * {@code lightningcraft:skyfather} e {@code lightningcraft:underworld}, que também destravam as categorias do livro.
 * O item muda de textura e de raridade como no original.
 */
public class LightningGuideItem extends Item {
    public static final ResourceLocation BOOK = ResourceLocation.fromNamespaceAndPath("lightningcraft", "guide");
    public static final ResourceLocation SKYFATHER = ResourceLocation.fromNamespaceAndPath("lightningcraft", "skyfather");
    public static final ResourceLocation UNDERWORLD = ResourceLocation.fromNamespaceAndPath("lightningcraft", "underworld");

    public LightningGuideItem(Properties props) {
        super(props.stacksTo(1));
    }

    /** 0 = base, 1 = Skyfather Edition, 2 = Underworld Edition. */
    public static int edition(ServerPlayer player) {
        if (done(player, UNDERWORLD)) return 2;
        return done(player, SKYFATHER) ? 1 : 0;
    }

    private static boolean done(ServerPlayer player, ResourceLocation id) {
        var holder = player.server.getAdvancements().get(id);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** Ajusta textura (custom_model_data) e raridade à edição; devolve true se mudou algo. */
    public static boolean applyEdition(ItemStack stack, int edition) {
        Integer current = stack.has(DataComponents.CUSTOM_MODEL_DATA) ? stack.get(DataComponents.CUSTOM_MODEL_DATA).value() : 0;
        if (current == edition) return false;
        if (edition == 0) {
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
            stack.remove(DataComponents.RARITY);
        } else {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(edition));
            stack.set(DataComponents.RARITY, edition == 1 ? Rarity.UNCOMMON : Rarity.RARE);
        }
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof ServerPlayer player && player.tickCount % 10 == 0) {
            applyEdition(stack, edition(player));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            applyEdition(stack, edition(sp));
            if (ModList.get().isLoaded("patchouli")) com.rumaruka.lc.common.compat.patchouli.LCPatchouli.open(sp);
            else sp.displayClientMessage(Component.translatable("item.lightningcraft.guide.no_patchouli").withStyle(ChatFormatting.RED), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
