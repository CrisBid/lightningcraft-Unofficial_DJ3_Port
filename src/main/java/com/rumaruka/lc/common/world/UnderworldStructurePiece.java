package com.rumaruka.lc.common.world;

import com.rumaruka.lc.init.LCWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** PORT (DJ3 1.21.1): a peça única de cada estrutura da Underworld (os Feature do original), colocada de um template. */
public class UnderworldStructurePiece extends TemplateStructurePiece {

    public UnderworldStructurePiece(StructureTemplateManager manager, UnderworldStructure.Kind kind, BlockPos origin, Rotation rotation) {
        super(LCWorld.UNDERWORLD_PIECE.get(), 0, manager, kind.template(), kind.template().toString(), settings(kind, rotation), origin);
    }

    public UnderworldStructurePiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(LCWorld.UNDERWORLD_PIECE.get(), tag, ctx.structureTemplateManager(), id -> settings(kindOf(tag.getString("Template")),
                rotationOf(tag.getString("Rot"))));
    }

    private static UnderworldStructure.Kind kindOf(String template) {
        for (var k : UnderworldStructure.Kind.values()) if (k.template().toString().equals(template)) return k;
        return UnderworldStructure.Kind.TOWER;
    }

    private static Rotation rotationOf(String name) {
        try {
            return Rotation.valueOf(name);
        } catch (IllegalArgumentException e) {
            return Rotation.NONE;
        }
    }

    /** A Tower gira em volta do centro, para ocupar sempre o mesmo quadrado do chunk. */
    public static StructurePlaceSettings settings(UnderworldStructure.Kind kind, Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation)
                .setRotationPivot(new BlockPos(kind.sizeX / 2, 0, kind.sizeZ / 2))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super.addAdditionalSaveData(ctx, tag);
        tag.putString("Rot", placeSettings.getRotation().name());
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
    }
}
