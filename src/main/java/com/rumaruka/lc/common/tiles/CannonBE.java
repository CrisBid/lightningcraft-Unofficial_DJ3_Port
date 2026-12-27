package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.common.blocks.CannonBlock;
import com.rumaruka.lc.common.entities.ElectricAttack;
import com.rumaruka.lc.common.menu.CannonMenu;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.function.Predicate;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningCannon.
 * <ul>
 *   <li>Underworld Electrocannon: a cada 2 a 20 s, atira no jogador mais próximo a até 32 blocos (fora do criativo).</li>
 *   <li>Lightning Cannon: o mesmo intervalo, 20 LE por tiro; Elite: a cada 1 s, 10 LE por tiro.</li>
 *   <li>Modos: inativo (padrão), só monstros, ou qualquer mob (nunca jogadores).</li>
 * </ul>
 */
public class CannonBE extends LightningUserBE implements MenuProvider {
    public static final int MAX_IDLE = 400, MIN_IDLE = 40, ELITE_IDLE = 20;
    public static final double LE_PER_ATTACK = 20, LE_PER_ATTACK_ELITE = 10;
    public static final double RANGE = 32;

    public enum Mode {
        NONE, MOBS, ALL;

        public Mode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        public Component label() {
            return Component.translatable("gui.lightningcraft.cannon.mode." + name().toLowerCase());
        }
    }

    private int ticksUntilNextAttack = -1;
    private int currentTicks;
    public Mode mode = Mode.NONE;

    public CannonBE(BlockPos pos, BlockState state) {
        super(LCTiles.CANNON.get(), pos, state);
    }

    public int tier() {
        return getBlockState().getBlock() instanceof CannonBlock c ? c.tier : 0;
    }

    private int reload(Level level) {
        return tier() < 2 ? level.random.nextInt(MAX_IDLE - MIN_IDLE) + MIN_IDLE : ELITE_IDLE;
    }

    public double getAttackEnergy() {
        return tier() < 2 ? LE_PER_ATTACK : LE_PER_ATTACK_ELITE;
    }

    public void rotateMode() {
        mode = mode.next();
        setChanged();
    }

    /** Para os testes: atira no próximo tick. */
    public void fireNow() {
        currentTicks = ticksUntilNextAttack = 0;
        currentTicks = 1;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CannonBE be) {
        if (be.ticksUntilNextAttack < 0) be.ticksUntilNextAttack = be.reload(level);
        be.currentTicks++;
        int tier = be.tier();
        boolean hasCell = tier > 0 && be.hasLPCell();
        if (be.currentTicks <= be.ticksUntilNextAttack) return;

        Vec3 center = Vec3.atCenterOf(pos);
        LivingEntity target = null;
        boolean drawPower = false;
        if (tier == 0) {
            target = closest(level, center, Player.class, p -> !p.getAbilities().invulnerable && !p.isSpectator());
        } else if (hasCell && be.canDrawCellPower(be.getAttackEnergy())) {
            drawPower = true;
            target = switch (be.mode) {
                case MOBS -> closest(level, center, Mob.class, m -> m instanceof Enemy);
                case ALL -> closest(level, center, Mob.class, m -> true);
                default -> null;
            };
        }
        if (target != null && be.canSee(level, center, target)) {
            level.addFreshEntity(ElectricAttack.aimed(level, center.x, center.y, center.z, target));
            level.playSound(null, center.x, center.y, center.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 3.0f, 0.1f);
            if (drawPower) be.drawCellPower(be.getAttackEnergy());
        }
        be.ticksUntilNextAttack = be.reload(level);
        be.currentTicks = 0;
        be.setChanged();
    }

    /** O getClosestVulnerable* do original: agachado reduz o alcance para 80%. */
    @Nullable
    static <T extends LivingEntity> T closest(Level level, Vec3 at, Class<T> type, Predicate<T> filter) {
        T best = null;
        double bestDist = -1;
        for (T e : level.getEntitiesOfClass(type, new AABB(at, at).inflate(RANGE))) {
            if (!e.isAlive() || e.isInvulnerable() || !filter.test(e)) continue;
            double range = e.isCrouching() ? RANGE * 0.8 : RANGE;
            double d = e.distanceToSqr(at);
            if (d < range * range && (bestDist < 0 || d < bestDist)) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    /** O canhão enxerga o alvo de um dos quatro lados. */
    boolean canSee(Level level, Vec3 c, Entity e) {
        Vec3 eye = e.getEyePosition();
        for (Vec3 from : new Vec3[]{c.add(1, 0, 0), c.add(0, 0, 1), c.add(-1, 0, 0), c.add(0, 0, -1)}) {
            var hit = level.clip(new ClipContext(from, eye, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
            if (hit.getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ticksUntilNextAttack", ticksUntilNextAttack);
        tag.putInt("currentTicks", currentTicks);
        tag.putInt("operatingMode", mode.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ticksUntilNextAttack = tag.contains("ticksUntilNextAttack") ? tag.getInt("ticksUntilNextAttack") : -1;
        currentTicks = tag.getInt("currentTicks");
        int m = tag.getInt("operatingMode");
        mode = Mode.values()[Math.max(0, Math.min(Mode.values().length - 1, m))];
    }

    // ---- Tela: modo, LE necessário (×10, -1 sem cell) e LE disponível (×10) ----
    public static final int D_MODE = 0, D_NEED = 1, D_HAVE = 3, D_COUNT = 5;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            double need = getActualNeededPower(getAttackEnergy());
            return switch (i) {
                case D_MODE -> mode.ordinal();
                case D_NEED, D_NEED + 1 -> LEData.half(Double.isNaN(need) ? -1 : (int) Math.round(need * 10), i - D_NEED);
                case D_HAVE, D_HAVE + 1 -> LEData.half((int) Math.round(cellPower * 10), i - D_HAVE);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return D_COUNT;
        }
    };

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        hasLPCell();
        return new CannonMenu(id, inv, this, data);
    }
}
