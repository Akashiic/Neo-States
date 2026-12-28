package com.akashic.neostates.water;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import com.akashic.neostates.api.NeoStates;

/** An empty bucket in a dispenser takes the water out of the block in front, as in 1.21.1. */
public final class BucketDispense implements IBehaviorDispenseItem {

    private final IBehaviorDispenseItem other;
    private final IBehaviorDispenseItem fill = new Fill();

    private BucketDispense(IBehaviorDispenseItem other) {
        this.other = other;
    }

    public static void init() {
        IBehaviorDispenseItem other = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry
            .getObject(Items.bucket);
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.bucket, new BucketDispense(other));
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();
        return (NeoStates.isWaterlogged(source.getWorld(), x, y, z) ? fill : other).dispense(source, stack);
    }

    /** The sound and the smoke are those of the class it extends. */
    private static final class Fill extends BehaviorDefaultDispenseItem {

        private final BehaviorDefaultDispenseItem drop = new BehaviorDefaultDispenseItem();

        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            World world = source.getWorld();
            EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
            NeoStates.setWaterlogged(
                world,
                source.getXInt() + facing.getFrontOffsetX(),
                source.getYInt() + facing.getFrontOffsetY(),
                source.getZInt() + facing.getFrontOffsetZ(),
                false);
            ItemStack filled = new ItemStack(Items.water_bucket);
            if (--stack.stackSize == 0) {
                return filled;
            }
            if (((TileEntityDispenser) source.getBlockTileEntity()).func_146019_a(filled) < 0) {
                drop.dispense(source, filled);
            }
            return stack;
        }
    }
}
