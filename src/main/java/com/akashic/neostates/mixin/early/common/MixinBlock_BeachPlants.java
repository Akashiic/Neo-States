package com.akashic.neostates.mixin.early.common;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.neostates.water.WaterSeams;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** Sugar cane (Forge's beach plants) also stands next to water that a block holds, as in 1.21.1. */
@Mixin(Block.class)
public abstract class MixinBlock_BeachPlants {

    @ModifyReturnValue(method = "canSustainPlant", at = @At("RETURN"), remap = false)
    private boolean neostates$besideHostedWater(boolean sustained, IBlockAccess world, int x, int y, int z,
        ForgeDirection direction, IPlantable plantable) {
        Block self = (Block) (Object) this;
        if (sustained || self != Blocks.grass && self != Blocks.dirt && self != Blocks.sand
            || plantable.getPlantType(world, x, y + 1, z) != EnumPlantType.Beach) {
            return sustained;
        }
        return neostates$hosted(world, x - 1, y, z) || neostates$hosted(world, x + 1, y, z)
            || neostates$hosted(world, x, y, z - 1)
            || neostates$hosted(world, x, y, z + 1);
    }

    private static boolean neostates$hosted(IBlockAccess world, int x, int y, int z) {
        return WaterSeams.hosted(world, x, y, z, world.getBlock(x, y, z));
    }
}
