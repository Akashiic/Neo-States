package com.akashic.neostates.mixin.early.common;

import net.minecraft.block.BlockFarmland;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.neostates.water.WaterSeams;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/**
 * Water held by a block keeps farmland wet, as in 1.21.1. Only when vanilla found no water: the same cells are looked
 * at again for hosted water, whatever another mod made of the search itself.
 */
@Mixin(BlockFarmland.class)
public abstract class MixinBlockFarmland_Water {

    private static final int REACH = 4;

    @ModifyReturnValue(method = "func_149821_m", at = @At("RETURN"))
    private boolean neostates$hostedWaterNearby(boolean found, World world, int x, int y, int z) {
        if (found) {
            return true;
        }
        for (int cx = x - REACH; cx <= x + REACH; cx++) {
            for (int cy = y; cy <= y + 1; cy++) {
                for (int cz = z - REACH; cz <= z + REACH; cz++) {
                    if (WaterSeams.hosted(world, cx, cy, cz, world.getBlock(cx, cy, cz))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
