package com.akashic.neostates.mixin.early.common;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.neostates.api.NeoStates;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** A glass bottle fills from the water that a block holds, which stays there, as in 1.21.1. */
@Mixin(ItemGlassBottle.class)
public abstract class MixinItemGlassBottle_Water {

    @WrapOperation(
        method = "onItemRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block neostates$hostedWater(World world, int x, int y, int z, Operation<Block> original) {
        return NeoStates.isWaterlogged(world, x, y, z) ? Blocks.water : original.call(world, x, y, z);
    }
}
