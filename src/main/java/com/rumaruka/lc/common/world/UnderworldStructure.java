package com.rumaruka.lc.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rumaruka.lc.init.LCWorld;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * PORT (DJ3 1.21.1): MapGenUnderworldTower, MapGenUnderworldWaterTemple e MapGenUnderworldRampart.
 * <p>
 * Os blocos de cada estrutura vêm das listas addBlock do original, convertidas em templates .nbt pelo
 * tools/lc/gen_phase4c.py. Aqui só fica a escolha da altura, que segue o findSpawnPosition de cada uma,
 * lendo o terreno pela coluna de ruído do gerador (o mundo ainda não existe quando a estrutura é decidida).
 * <ul>
 *   <li>Tower (11x11): pousa no chão entre y 32 e 180; desiste se mais de 10 colunas falharem, se o chão variar mais de 10
 *   ou se não houver espaço livre até o topo (verificação que o original não tinha).</li>
 *   <li>Water Temple (13x13): os 4 cantos precisam ter água em y 31 e 17 blocos de ar acima; a base fica em y 31.</li>
 *   <li>Rampart (51x51): pendurada no teto entre y 190 e 240; 4 apoios com 4 de ar abaixo e o meio com 30.</li>
 * </ul>
 */
public class UnderworldStructure extends Structure {

    public enum Kind implements StringRepresentable {
        TOWER("tower", 11, 25, 11, 0, true),
        WATER_TEMPLE("water_temple", 13, 17, 13, -1, false),
        RAMPART("rampart", 51, 30, 51, 0, false);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        public final String id;
        public final int sizeX, sizeY, sizeZ;
        /** Onde o template começa em relação ao y 0 do original (o spawner do templo fica em y -1). */
        public final int templateYOffset;
        public final boolean rotates;

        Kind(String id, int sx, int sy, int sz, int templateYOffset, boolean rotates) {
            this.id = id;
            this.sizeX = sx;
            this.sizeY = sy;
            this.sizeZ = sz;
            this.templateYOffset = templateYOffset;
            this.rotates = rotates;
        }

        public ResourceLocation template() {
            return LCUtils.rl("underworld_" + id);
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public static final MapCodec<UnderworldStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i), Kind.CODEC.fieldOf("kind").forGetter(s -> s.kind)).apply(i, UnderworldStructure::new));

    public final Kind kind;

    public UnderworldStructure(StructureSettings settings, Kind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public StructureType<?> type() {
        return LCWorld.UNDERWORLD_STRUCTURE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        int x0 = ctx.chunkPos().getMinBlockX(), z0 = ctx.chunkPos().getMinBlockZ();
        Rotation rotation = kind.rotates ? Rotation.getRandom(ctx.random()) : Rotation.NONE;
        OptionalInt y = findY(kind, new Columns(ctx.chunkGenerator(), ctx.heightAccessor(), ctx.randomState()), x0, z0);
        if (y.isEmpty()) return Optional.empty();
        BlockPos origin = new BlockPos(x0, y.getAsInt() + kind.templateYOffset, z0);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(
                new UnderworldStructurePiece(ctx.structureTemplateManager(), kind, origin, rotation))));
    }

    /** Colunas de ruído já lidas, para não recalcular a mesma coluna. */
    public static final class Columns {
        private final ChunkGenerator generator;
        private final LevelHeightAccessor height;
        private final RandomState random;
        private final Map<Long, NoiseColumn> cache = new HashMap<>();

        public Columns(ChunkGenerator generator, LevelHeightAccessor height, RandomState random) {
            this.generator = generator;
            this.height = height;
            this.random = random;
        }

        BlockState get(int x, int y, int z) {
            if (y < height.getMinBuildHeight() || y >= height.getMaxBuildHeight()) return Blocks.AIR.defaultBlockState();
            return cache.computeIfAbsent(BlockPos.asLong(x, 0, z), k -> generator.getBaseColumn(x, z, height, random)).getBlock(y);
        }

        int top() {
            return height.getMaxBuildHeight();
        }
    }

    /** A altura do y 0 do original, ou vazio se a estrutura não cabe aqui. */
    public static OptionalInt findY(Kind kind, Columns col, int x0, int z0) {
        return switch (kind) {
            case TOWER -> towerY(col, x0, z0);
            case WATER_TEMPLE -> templeY(col, x0, z0);
            case RAMPART -> rampartY(col, x0, z0);
        };
    }

    private static boolean air(BlockState s) {
        return s.isAir();
    }

    /** WorldUtils.blacklist: lava, fogo e cacto. */
    private static boolean blacklisted(BlockState s) {
        return s.is(Blocks.LAVA) || s.is(Blocks.FIRE) || s.is(Blocks.CACTUS);
    }

    @Nullable
    private static Integer openSurface(Columns c, int x, int z, int starty, int distance, boolean reverse) {
        starty += 2;
        int from = reverse ? starty - distance : starty + distance, to = reverse ? starty + distance : starty - distance, step = reverse ? 1 : -1;
        for (int y = from; reverse ? y <= to : y >= to; y += step) {
            BlockState block = c.get(x, y, z);
            if (air(c.get(x, y + 2, z)) && air(c.get(x, y + 1, z)) && !air(block)) {
                if (!blacklisted(block) && block.canOcclude() && y < Math.max(c.top() - 1, starty)) return y + 1;
            }
        }
        return null;
    }

    /** WorldUtils.getOpenSurfaceCentered com onSolidBlock. */
    @Nullable
    private static Integer openSurfaceCentered(Columns c, int x, int z, int starty, int distance) {
        Integer y = openSurface(c, x, z, starty - distance / 2, distance / 2, true);
        return y != null ? y : openSurface(c, x, z, starty + distance / 2, distance / 2, false);
    }

    private static OptionalInt towerY(Columns c, int x0, int z0) {
        int minY = 32, maxY = 180, failed = 0, lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        // O original lia as 121 colunas; aqui uma a cada 2 blocos (36), com o limite de falhas na mesma proporção.
        for (int dz = 0; dz < Kind.TOWER.sizeZ; dz += 2) {
            for (int dx = 0; dx < Kind.TOWER.sizeX; dx += 2) {
                Integer y = openSurfaceCentered(c, x0 + dx, z0 + dz, (maxY + minY) / 2 - 2, (maxY - minY) / 2);
                if (y == null) {
                    if (++failed > 3) return OptionalInt.empty();
                    continue;
                }
                lo = Math.min(lo, y);
                hi = Math.max(hi, y);
            }
        }
        if (lo == Integer.MAX_VALUE || hi - lo > 10) return OptionalInt.empty();
        if (!towerHeadroom(c, x0, z0, lo)) return OptionalInt.empty();
        return OptionalInt.of(lo);
    }

    /**
     * PORT (DJ3 1.21.1): o original só conferia o chão. As cavernas do terreno da 1.21 são mais baixas que as da 1.12,
     * e a Tower (25 de altura) atravessava o teto, com os baús e o canhão enterrados. Aqui o centro e 4 pontos em volta
     * precisam estar livres do chão até o topo, aceitando até 10% de rocha (saliências nas paredes da caverna).
     */
    static boolean towerHeadroom(Columns c, int x0, int z0, int floor) {
        int[][] points = {{5, 5}, {2, 2}, {8, 2}, {2, 8}, {8, 8}};
        int solid = 0, total = 0;
        for (int[] p : points) {
            for (int y = floor + 2; y <= floor + Kind.TOWER.sizeY; y++) {
                total++;
                if (!air(c.get(x0 + p[0], y, z0 + p[1]))) solid++;
            }
        }
        return solid * 10 <= total;
    }

    private static boolean canSpawnOnWater(Columns c, int x, int y, int z, int airAbove) {
        if (!c.get(x, y - 1, z).is(Blocks.WATER)) return false;
        for (int i = 0; i < airAbove; i++) if (!air(c.get(x, y + i, z))) return false;
        return true;
    }

    private static OptionalInt templeY(Columns c, int x0, int z0) {
        int x1 = x0 + Kind.WATER_TEMPLE.sizeX - 1, z1 = z0 + Kind.WATER_TEMPLE.sizeZ - 1, h = Kind.WATER_TEMPLE.sizeY, y = 32;
        if (canSpawnOnWater(c, x0, y, z0, h) && canSpawnOnWater(c, x1, y, z0, h) && canSpawnOnWater(c, x0, y, z1, h) && canSpawnOnWater(c, x1, y, z1, h))
            return OptionalInt.of(31);
        return OptionalInt.empty();
    }

    /** WorldUtils.getOpenCeiling: o primeiro teto, de cima para baixo, com airBlocks de ar logo abaixo. */
    @Nullable
    private static Integer openCeiling(Columns c, int x, int z, int starty, int endy, int airBlocks) {
        for (int y = endy; y >= starty; y--) {
            BlockState ceiling = c.get(x, y, z);
            if (air(ceiling)) continue;
            boolean open = true;
            for (int i = 0; i < airBlocks && open; i++) open = air(c.get(x, y - 1 - i, z));
            if (open && !blacklisted(ceiling) && y < Math.max(c.top() - 1, starty)) return y - 1;
        }
        return null;
    }

    private static OptionalInt rampartY(Columns c, int x0, int z0) {
        int minY = 190, maxY = 240;
        int x1 = x0 + Kind.RAMPART.sizeX - 1, z1 = z0 + Kind.RAMPART.sizeZ - 1;
        int xc = (x0 + x1) / 2, zc = (z0 + z1) / 2;
        Integer s1 = openCeiling(c, x0, zc, minY, maxY, 4), s2 = openCeiling(c, xc, z0, minY, maxY, 4);
        Integer s3 = openCeiling(c, x1, zc, minY, maxY, 4), s4 = openCeiling(c, xc, z1, minY, maxY, 4);
        Integer middle = openCeiling(c, xc, zc, minY, maxY, Kind.RAMPART.sizeY);
        if (s1 == null || s2 == null || s3 == null || s4 == null || middle == null) return OptionalInt.empty();
        int hi = Math.max(Math.max(s1, s2), Math.max(s3, s4)), lo = Math.min(Math.min(s1, s2), Math.min(s3, s4));
        if (hi - lo > 10) return OptionalInt.empty();
        return OptionalInt.of(hi + 2 - Kind.RAMPART.sizeY); // "enraizada" no teto
    }
}
