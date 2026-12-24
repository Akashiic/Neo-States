package com.akashic.neostates.api;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.neostates.fluid.FluidPipeline;
import com.akashic.neostates.fluid.FluidResolver;
import com.akashic.neostates.fluid.HeightKind;
import com.akashic.neostates.net.WaterNet;
import com.akashic.neostates.water.WaterHolders;
import com.akashic.neostates.water.WaterLayer;
import com.akashic.neostates.water.WaterTicks;

/**
 * What other mods ask Neo States. Small and stable, so it can be called by reflection without a compile dependency.
 * Raise {@link #API_VERSION} when adding to it.
 */
public final class NeoStates {

    /**
     * 1: fluid reads ({@link #fluidAt}, {@link #isWaterAt}, {@link #surfaceY}). 2: the waterlogging layer
     * ({@link #isWaterlogged}, {@link #setWaterlogged}). 3: {@link #canHoldWater}; {@code setWaterlogged} refuses a
     * block that may not hold water. 4: {@link #isSourceAt}. 5: {@link #registerWaterHolder}.
     */
    public static final int API_VERSION = 5;

    private NeoStates() {}

    public static int apiVersion() {
        return API_VERSION;
    }

    /** The fluid of the cell as a packed {@link FluidView}; {@link FluidView#EMPTY} when there is none. */
    public static int fluidAt(IBlockAccess access, int x, int y, int z) {
        return FluidResolver.resolve(access, x, y, z);
    }

    public static boolean isWaterAt(IBlockAccess access, int x, int y, int z) {
        return FluidView.isWater(FluidResolver.resolve(access, x, y, z));
    }

    /**
     * Whether the cell is a water source: a water block at level 0, or a block that holds water. Since API 4.
     */
    public static boolean isSourceAt(World world, int x, int y, int z) {
        return com.akashic.neostates.water.WaterTicks.isSource(world, x, y, z);
    }

    /** Whether the cell holds water next to its block (the layer's bit; false for a plain water block). */
    public static boolean isWaterlogged(World world, int x, int y, int z) {
        return WaterLayer.get(world, x, y, z);
    }

    /** Whether this block is one that may share its cell with water. */
    public static boolean canHoldWater(Block block) {
        return WaterHolders.canHold(block);
    }

    /**
     * Lets a block share its cell with water, for blocks Neo States does not know by their class (it knows slabs,
     * stairs, fences, walls, panes, trapdoors, ladders, signs, chests, rails and leaves). The water may leave it
     * through every face, unless its class says otherwise. Since API 5.
     * <p>
     * Call it on both sides, with the same blocks, while the game loads ({@code init} or {@code postInit}); calling
     * it again for a block replaces what was registered.
     *
     * @return false for air and for liquids, which cannot be registered
     */
    public static boolean registerWaterHolder(Block block) {
        return WaterHolders.register(block, null);
    }

    /**
     * As {@link #registerWaterHolder(Block)}, for a block with whole faces that stop its water, as the bottom of a
     * slab does. Since API 5.
     *
     * @param closedFaces the closed faces for each metadata, as a mask of {@code 1 << side} (0 down, 1 up, 2 north,
     *                    3 south, 4 west, 5 east; 63 is a block that keeps its water to itself). The last entry also
     *                    stands for every metadata after it: one entry is enough for a block that never changes shape.
     */
    public static boolean registerWaterHolder(Block block, int[] closedFaces) {
        return WaterHolders.register(block, closedFaces);
    }

    /**
     * Sets or clears the water held in the cell and tells the players around it. Server side. Only the layer is
     * written: the block, its metadata and its tile entity are left exactly as they are. Water is refused for a
     * block that may not hold it ({@link #canHoldWater}).
     *
     * @return whether anything changed
     */
    public static boolean setWaterlogged(World world, int x, int y, int z, boolean water) {
        if (world.isRemote || !world.blockExists(x, y, z)) {
            return false;
        }
        if (water && !WaterHolders.canHold(world.getBlock(x, y, z))) {
            return false;
        }
        boolean changed = WaterLayer.set(world.getChunkFromBlockCoords(x, z), x, y, z, water);
        if (changed) {
            WaterNet.sendBlock(world, x, y, z, water);
            if (water) {
                WaterTicks.schedule(world, x, y, z);
            }
            // as after any change of a block: water it fed dries up, and what waits for water sees it
            world.notifyBlocksOfNeighborChange(x, y, z, Blocks.flowing_water);
        }
        return changed;
    }

    /**
     * The absolute height of the fluid surface in the cell, as entities and hooks see it, or {@code NaN} when the
     * cell has no fluid. A source is at {@code y + 8/9}; a cell under more of the same fluid at {@code y + 1}.
     */
    public static double surfaceY(IBlockAccess access, int x, int y, int z) {
        if (FluidView.isEmpty(FluidResolver.resolve(access, x, y, z))) {
            return Double.NaN;
        }
        return y + (double) FluidPipeline.height(access, x, y, z, HeightKind.INTERACTION);
    }
}
