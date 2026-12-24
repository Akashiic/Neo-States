package com.akashic.neostates.water;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.init.Blocks;

import com.akashic.neostates.NeoConfig;

/**
 * Which blocks may hold water in their cell. The defaults are the 1.7.10 classes whose 1.21.1 descendants are
 * waterloggable and that vanilla water does not wash away; a full opaque cube (a double slab) never holds water.
 * Mod blocks that extend these classes (Et Futurum's slabs, stairs, walls, fences, trapdoors and signs) come along.
 * <p>
 * Rails are in too. 1.7.10's flowing water washes them away, so flowing water is kept out of every holder's cell
 * ({@code MixinBlockDynamicLiquid_Holders}), as in 1.21.1, where such a block takes a source and nothing else.
 * <p>
 * Leaves are in whatever they answer to {@code isOpaqueCube}: that is the graphics setting on a client and always
 * true on a dedicated server, and both sides have to agree.
 * <p>
 * Any other block comes in through {@link #register}.
 */
public final class WaterHolders {

    private static final Class<?>[] DEFAULTS = { BlockSlab.class, BlockStairs.class, BlockFence.class, BlockPane.class,
        BlockWall.class, BlockTrapDoor.class, BlockLadder.class, BlockSign.class, BlockChest.class,
        BlockEnderChest.class, BlockRailBase.class, BlockLeavesBase.class };

    private WaterHolders() {}

    public static boolean canHold(Block block) {
        if (block == Blocks.air || !NeoConfig.waterlogging) {
            return false;
        }
        HolderFlag flag = (HolderFlag) block;
        byte known = flag.neostates$holder();
        if (known == 0) {
            known = compute(block) ? (byte) 2 : (byte) 1;
            flag.neostates$holder(known);
        }
        return known == 2;
    }

    /**
     * Lets a block hold water whatever its class.
     *
     * @param closedFaces see {@link HolderShapes#closedFaces(int[], int)}; null to leave the shape to its class
     * @return false for air and for liquids, which are never holders
     */
    public static boolean register(Block block, int[] closedFaces) {
        if (block == null || block == Blocks.air
            || block.getMaterial()
                .isLiquid()) {
            return false;
        }
        HolderFlag flag = (HolderFlag) block;
        flag.neostates$closedFaces(closedFaces == null || closedFaces.length == 0 ? null : closedFaces.clone());
        flag.neostates$holder((byte) 2);
        return true;
    }

    private static boolean compute(Block block) {
        if (block.getMaterial()
            .isLiquid() || block.isOpaqueCube() && !(block instanceof BlockLeavesBase)) {
            return false;
        }
        for (Class<?> type : DEFAULTS) {
            if (type.isInstance(block)) {
                return true;
            }
        }
        return false;
    }
}
