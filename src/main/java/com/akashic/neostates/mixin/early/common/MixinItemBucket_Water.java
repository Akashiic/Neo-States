package com.akashic.neostates.mixin.early.common;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBucket;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.neostates.water.WaterBuckets;
import com.akashic.neostates.water.WaterHolders;

/**
 * Water poured beside the block that was clicked, or by a dispenser, goes into a block that can hold it. Vanilla would
 * refuse a solid one and break the others.
 */
@Mixin(ItemBucket.class)
public abstract class MixinItemBucket_Water {

    @Shadow
    @Final
    private Block isFull;

    @Inject(method = "tryPlaceContainedLiquid", at = @At("HEAD"), cancellable = true)
    private void neostates$fillHolder(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (isFull == Blocks.flowing_water && !world.provider.isHellWorld
            && WaterHolders.canHold(world.getBlock(x, y, z))) {
            WaterBuckets.pour(world, x, y, z);
            cir.setReturnValue(true);
        }
    }
}
