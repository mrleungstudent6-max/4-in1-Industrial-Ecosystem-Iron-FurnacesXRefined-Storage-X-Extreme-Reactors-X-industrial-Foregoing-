/*
 * This file is part of Industrial Nexus and is NOT part of the original Industrial Foregoing.
 *
 * Upstream's class of this name is adapted from Draconic Evolution, which is not under an open source
 * license. This one was written from scratch for Industrial Nexus and replaces it. Licensed under the
 * MIT License, see the LICENSE file of Industrial Nexus.
 */
// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.4.
package com.buuz135.industrial.utils.explosion;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The blast of an Infinity Nuke: a sphere that is dug out column by column, from the center outwards.
 * The work is spread over as many ticks as it takes, so a large blast does not freeze the server.
 */
public class ProcessExplosion {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final long BUDGET_NANOS = 20_000_000L;
    /** Blast power at the center. Obsidian (1200) breaks in the inner half of the sphere. */
    private static final double CENTER_POWER = 2400;
    private static final double CENTER_DAMAGE = 1000;
    /** Neighbors are told in {@link #settle}, once the whole crater is open. */
    private static final int REMOVE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    /** Read by the nuke entity, which removes itself when the blast is over. */
    public boolean isDead = false;

    private final BlockPos origin;
    private final int radius;
    private final ServerLevel level;
    private final String owner;
    private final List<Column> columns = new ArrayList<>();
    private final LongArrayList craterWall = new LongArrayList();
    private int ticksUntilBlast;
    private int nextColumn = 0;
    private int nextWall = 0;

    private record Column(int x, int z, int distanceSquared) {
    }

    /**
     * @param delaySeconds how long the nuke charges before it goes off
     * @param owner        name of the player who placed the nuke, for the server log
     */
    public ProcessExplosion(BlockPos origin, int radius, ServerLevel level, int delaySeconds, String owner) {
        this.origin = origin.immutable();
        this.radius = radius;
        this.level = level;
        this.owner = owner;
        this.ticksUntilBlast = delaySeconds * 20;
    }

    public void updateProcess() {
        if (isDead) return;
        if (ticksUntilBlast > 0) {
            ticksUntilBlast--;
            return;
        }
        if (columns.isEmpty()) blast();
        long deadline = System.nanoTime() + BUDGET_NANOS;
        while (System.nanoTime() < deadline) {
            if (nextColumn < columns.size()) {
                dig(columns.get(nextColumn++));
            } else if (nextWall < craterWall.size()) {
                settle(BlockPos.of(craterWall.getLong(nextWall++)));
            } else {
                isDead = true;
                return;
            }
        }
    }

    public boolean isDead() {
        return isDead;
    }

    private void blast() {
        LOGGER.info("Infinity Nuke placed by '{}' goes off at {} in {} with radius {}", owner, origin.toShortString(),
                level.dimension().location(), radius);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                int distanceSquared = x * x + z * z;
                if (distanceSquared <= radius * radius) columns.add(new Column(x, z, distanceSquared));
            }
        }
        columns.sort(Comparator.comparingInt(Column::distanceSquared));

        Vec3 center = Vec3.atCenterOf(origin);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(origin).inflate(radius))) {
            double strength = 1 - entity.position().distanceTo(center) / Math.max(radius, 1);
            if (strength > 0) {
                entity.hurtServer(level, level.damageSources().explosion(null, null), (float) (CENTER_DAMAGE * strength));
            }
        }
    }

    private void dig(Column column) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(origin.getX() + column.x(), origin.getY(), origin.getZ() + column.z());
        if (!level.hasChunkAt(pos)) return;
        int half = Mth.floor(Math.sqrt((double) radius * radius - column.distanceSquared()));
        int bottom = Math.max(origin.getY() - half, level.getMinY());
        int top = Math.min(origin.getY() + half, level.getMaxY());
        for (int y = top; y >= bottom; y--) {
            pos.setY(y);
            int dy = y - origin.getY();
            double distance = Math.sqrt(column.distanceSquared() + dy * dy);
            boolean atWall = distance > radius - 2;
            // The outermost layer breaks unevenly, so the crater does not look machined.
            if (atWall && level.getRandom().nextInt(3) == 0) continue;
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !breaks(state, pos, distance)) continue;
            level.removeBlockEntity(pos); // else a container would throw out what is in it
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), REMOVE_FLAGS);
            if (atWall) craterWall.add(pos.asLong());
        }
    }

    private boolean breaks(BlockState state, BlockPos pos, double distance) {
        if (!state.getFluidState().isEmpty() && state.getBlock().defaultDestroyTime() >= 100) return true; // water and lava
        if (state.getDestroySpeed(level, pos) < 0) return false;
        return state.getBlock().getExplosionResistance() < CENTER_POWER * (1 - distance / (radius + 1));
    }

    /** Lets fluids flow in and unsupported blocks fall along the edge of the crater. */
    private void settle(BlockPos pos) {
        if (level.hasChunkAt(pos)) level.updateNeighborsAt(pos, Blocks.AIR);
    }
}
