package com.rumaruka.lc.common.world;

import com.rumaruka.lc.LightningCraft;
import com.rumaruka.lc.common.blocks.UnderworldPortalBlock;
import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.init.LCWorld;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.Optional;

/**
 * PORT (DJ3 1.21.1): TeleporterLC do original, reescrito sobre o PortalForcer do vanilla.
 * A escala é 1:1 (o original não dividia por 8), a busca vai até 128 blocos em volta, e o
 * portal criado tem moldura de Demonstone, com plataforma se não houver chão.
 */
public final class UnderworldPortalForcer {
    public static final int SEARCH_RADIUS = 128;

    private UnderworldPortalForcer() {
    }

    @Nullable
    public static DimensionTransition transition(ServerLevel from, ServerLevel dest, Entity entity, BlockPos portalPos) {
        WorldBorder border = dest.getWorldBorder();
        BlockPos exit = border.clampToBounds(entity.getX(), Mth.clamp(entity.getY(), dest.getMinBuildHeight() + 1, dest.getMaxBuildHeight() - 2), entity.getZ());
        BlockUtil.FoundRectangle rect;
        DimensionTransition.PostDimensionTransition post;
        Optional<BlockPos> found = findClosest(dest, exit);
        if (found.isPresent()) {
            BlockPos p = found.get();
            BlockState st = dest.getBlockState(p);
            rect = BlockUtil.getLargestRectangleAround(p, st.getValue(UnderworldPortalBlock.AXIS), 21, Direction.Axis.Y, 21, q -> dest.getBlockState(q) == st);
            post = DimensionTransition.PLAY_PORTAL_SOUND.then(e -> e.placePortalTicket(p));
        } else {
            Direction.Axis axis = from.getBlockState(portalPos).getOptionalValue(UnderworldPortalBlock.AXIS).orElse(Direction.Axis.X);
            Optional<BlockUtil.FoundRectangle> made = createPortal(dest, exit, axis);
            if (made.isEmpty()) {
                LightningCraft.logger.error("Unable to create an Underworld portal at {}", exit);
                return null;
            }
            rect = made.get();
            post = DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET);
        }
        int cooldown = LCConfig.CONFIG.PORTAL_COOLDOWN.get();
        post = post.then(e -> e.setPortalCooldown(Math.max(cooldown, e.getDimensionChangingDelay())));
        return fromRectangle(from, dest, entity, portalPos, rect, post);
    }

    public static Optional<BlockPos> findClosest(ServerLevel level, BlockPos exit) {
        PoiManager poi = level.getPoiManager();
        poi.ensureLoadedAndValid(level, exit, SEARCH_RADIUS);
        WorldBorder border = level.getWorldBorder();
        return poi.getInSquare(h -> h.is(LCWorld.UNDERWORLD_PORTAL_POI.getKey()), exit, SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(border::isWithinBounds)
                .filter(p -> level.getBlockState(p).hasProperty(UnderworldPortalBlock.AXIS))
                .min(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(exit)).thenComparingInt(Vec3i::getY));
    }

    private static DimensionTransition fromRectangle(ServerLevel from, ServerLevel dest, Entity entity, BlockPos portalPos,
                                                     BlockUtil.FoundRectangle rect, DimensionTransition.PostDimensionTransition post) {
        BlockState inState = from.getBlockState(portalPos);
        Direction.Axis axis;
        Vec3 offset;
        if (inState.hasProperty(UnderworldPortalBlock.AXIS)) {
            axis = inState.getValue(UnderworldPortalBlock.AXIS);
            BlockUtil.FoundRectangle inRect = BlockUtil.getLargestRectangleAround(portalPos, axis, 21, Direction.Axis.Y, 21, q -> from.getBlockState(q) == inState);
            offset = entity.getRelativePortalPosition(axis, inRect);
        } else {
            axis = Direction.Axis.X;
            offset = new Vec3(0.5, 0.0, 0.0);
        }
        BlockPos min = rect.minCorner;
        Direction.Axis outAxis = dest.getBlockState(min).getOptionalValue(UnderworldPortalBlock.AXIS).orElse(Direction.Axis.X);
        EntityDimensions dims = entity.getDimensions(entity.getPose());
        int rot = axis == outAxis ? 0 : 90;
        Vec3 speed = entity.getDeltaMovement();
        Vec3 newSpeed = axis == outAxis ? speed : new Vec3(speed.z, speed.y, -speed.x);
        double a = dims.width() / 2.0 + (rect.axis1Size - dims.width()) * offset.x();
        double b = (rect.axis2Size - dims.height()) * offset.y();
        double c = 0.5 + offset.z();
        boolean xAxis = outAxis == Direction.Axis.X;
        Vec3 pos = new Vec3(min.getX() + (xAxis ? a : c), min.getY() + b, min.getZ() + (xAxis ? c : a));
        Vec3 free = PortalShape.findCollisionFreePosition(pos, dest, entity, dims);
        return new DimensionTransition(dest, free, newSpeed, entity.getYRot() + rot, entity.getXRot(), post);
    }

    private static boolean canReplace(ServerLevel level, BlockPos.MutableBlockPos pos) {
        BlockState st = level.getBlockState(pos);
        return st.canBeReplaced() && st.getFluidState().isEmpty();
    }

    private static boolean canHostFrame(ServerLevel level, BlockPos origin, BlockPos.MutableBlockPos offsetPos, Direction dir, int offsetScale) {
        Direction cw = dir.getClockWise();
        for (int i = -1; i < 3; i++) {
            for (int j = -1; j < 4; j++) {
                offsetPos.setWithOffset(origin, dir.getStepX() * i + cw.getStepX() * offsetScale, j, dir.getStepZ() * i + cw.getStepZ() * offsetScale);
                if (j < 0 && !level.getBlockState(offsetPos).isSolid()) return false;
                if (j >= 0 && !canReplace(level, offsetPos)) return false;
            }
        }
        return true;
    }

    /** Cópia do PortalForcer.createPortal do vanilla, trocando obsidiana por Demonstone. */
    public static Optional<BlockUtil.FoundRectangle> createPortal(ServerLevel level, BlockPos pos, Direction.Axis axis) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double best = -1.0;
        BlockPos bestPos = null;
        double fallback = -1.0;
        BlockPos fallbackPos = null;
        WorldBorder border = level.getWorldBorder();
        int top = Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight()) - 1;
        BlockPos.MutableBlockPos mutable = pos.mutable();
        BlockState frame = LCBlocks.DEMONSTONE.get().defaultBlockState();

        for (BlockPos.MutableBlockPos cur : BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
            int k = Math.min(top, level.getHeight(Heightmap.Types.MOTION_BLOCKING, cur.getX(), cur.getZ()));
            if (border.isWithinBounds(cur) && border.isWithinBounds(cur.move(direction, 1))) {
                cur.move(direction.getOpposite(), 1);
                for (int l = k; l >= level.getMinBuildHeight(); l--) {
                    cur.setY(l);
                    if (canReplace(level, cur)) {
                        int i1 = l;
                        while (l > level.getMinBuildHeight() && canReplace(level, cur.move(Direction.DOWN))) l--;
                        if (l + 4 <= top) {
                            int j1 = i1 - l;
                            if (j1 <= 0 || j1 >= 3) {
                                cur.setY(l);
                                if (canHostFrame(level, cur, mutable, direction, 0)) {
                                    double d = pos.distSqr(cur);
                                    if (canHostFrame(level, cur, mutable, direction, -1) && canHostFrame(level, cur, mutable, direction, 1)
                                            && (best == -1.0 || best > d)) {
                                        best = d;
                                        bestPos = cur.immutable();
                                    }
                                    if (best == -1.0 && (fallback == -1.0 || fallback > d)) {
                                        fallback = d;
                                        fallbackPos = cur.immutable();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (best == -1.0 && fallback != -1.0) {
            bestPos = fallbackPos;
            best = fallback;
        }

        if (best == -1.0) {
            int minY = Math.max(level.getMinBuildHeight() + 1, 70);
            int maxY = top - 9;
            if (maxY < minY) return Optional.empty();
            bestPos = border.clampToBounds(new BlockPos(pos.getX() - direction.getStepX(), Mth.clamp(pos.getY(), minY, maxY), pos.getZ() - direction.getStepZ()));
            Direction cw = direction.getClockWise();
            for (int i3 = -1; i3 < 2; i3++) {
                for (int j3 = 0; j3 < 2; j3++) {
                    for (int k3 = -1; k3 < 3; k3++) {
                        BlockState st = k3 < 0 ? frame : Blocks.AIR.defaultBlockState();
                        mutable.setWithOffset(bestPos, j3 * direction.getStepX() + i3 * cw.getStepX(), k3, j3 * direction.getStepZ() + i3 * cw.getStepZ());
                        level.setBlockAndUpdate(mutable, st);
                    }
                }
            }
        }

        for (int l1 = -1; l1 < 3; l1++) {
            for (int j2 = -1; j2 < 4; j2++) {
                if (l1 == -1 || l1 == 2 || j2 == -1 || j2 == 3) {
                    mutable.setWithOffset(bestPos, l1 * direction.getStepX(), j2, l1 * direction.getStepZ());
                    level.setBlock(mutable, frame, 3);
                }
            }
        }
        BlockState portal = LCBlocks.UNDER_PORTAL.get().defaultBlockState().setValue(UnderworldPortalBlock.AXIS, axis);
        for (int k2 = 0; k2 < 2; k2++) {
            for (int l2 = 0; l2 < 3; l2++) {
                mutable.setWithOffset(bestPos, k2 * direction.getStepX(), l2, k2 * direction.getStepZ());
                level.setBlock(mutable, portal, 18);
            }
        }
        return Optional.of(new BlockUtil.FoundRectangle(bestPos.immutable(), 2, 3));
    }
}
