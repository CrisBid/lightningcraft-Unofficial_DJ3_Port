package com.rumaruka.lc.common.compat.patchouli;

import com.rumaruka.lc.common.items.LightningGuideItem;
import net.minecraft.server.level.ServerPlayer;
import vazkii.patchouli.api.PatchouliAPI;

/** Só é carregada com o Patchouli presente. */
public final class LCPatchouli {
    private LCPatchouli() {}

    public static void open(ServerPlayer player) {
        PatchouliAPI.get().openBookGUI(player, LightningGuideItem.BOOK);
    }

    /**
     * Para o GameTest: a API é a de verdade e o livro carregou com o item do LC (o {@code getBookStack} da API sempre
     * devolve o {@code patchouli:guide_book}, por isso a conferência usa o registro interno).
     */
    public static boolean bookRegistered() {
        var book = vazkii.patchouli.common.book.BookRegistry.INSTANCE.books.get(LightningGuideItem.BOOK);
        return !PatchouliAPI.get().isStub() && book != null && book.getBookItem().getItem() instanceof LightningGuideItem;
    }
}
