package com.rumaruka.lc.common.items.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemSpecialSword e as seis espadas de pedra infundidas. O efeito de cada uma fica em
 * {@code GearEvents}.
 */
public class SpecialSwordItem extends SwordItem {
    public enum Kind {
        /** Soul Fracture: rouba 15% da vida do alvo e cura parte disso. */
        SOUL(-0.3, "soulsword", ChatFormatting.GOLD),
        /** Grave Uprising: chama um zumbi que ataca o alvo. */
        ZOMBIE(-0.2, "zombiesword", ChatFormatting.DARK_RED),
        /** In the Wind: joga o alvo longe. */
        FEATHER(0.5, "feathersword", ChatFormatting.YELLOW),
        /** Void Step: teleporta o jogador para trás do alvo. */
        ENDER(0.3, "endersword", ChatFormatting.DARK_PURPLE),
        /** Eternal Flame: põe fogo no alvo por uma hora. */
        BLAZE(0, "blazesword", ChatFormatting.RED),
        /** Frozen Solid: o alvo fica quase parado e sem pular por 3 s. */
        ICE(-0.5, "icesword", ChatFormatting.BLUE);

        final double speedOffset;
        final String lore;
        final ChatFormatting color;

        Kind(double speedOffset, String lore, ChatFormatting color) {
            this.speedOffset = speedOffset;
            this.lore = lore;
            this.color = color;
        }
    }

    private final Kind kind;

    public SpecialSwordItem(Tier tier, Kind kind, Properties properties) {
        super(tier, properties.rarity(Rarity.RARE)
                .attributes(SwordItem.createAttributes(tier, 3, (float) (-2.4 + kind.speedOffset))));
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(GearLore.lore(kind.lore, kind.color));
    }
}
