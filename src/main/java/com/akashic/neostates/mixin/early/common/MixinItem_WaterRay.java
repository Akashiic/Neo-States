package com.akashic.neostates.mixin.early.common;

import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.neostates.water.WaterRay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** An empty bucket and a glass bottle also find the water that a block holds. */
@Mixin(Item.class)
public abstract class MixinItem_WaterRay {

    @WrapOperation(
        method = "getMovingObjectPositionFromPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;func_147447_a(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;ZZZ)Lnet/minecraft/util/MovingObjectPosition;"))
    private MovingObjectPosition neostates$findHostedWater(World world, Vec3 start, Vec3 end, boolean liquids,
        boolean noBox, boolean uncollidable, Operation<MovingObjectPosition> original) {
        Item self = (Item) (Object) this;
        if (!liquids || !(self instanceof ItemBucket || self instanceof ItemGlassBottle)) {
            return original.call(world, start, end, liquids, noBox, uncollidable);
        }
        // the search moves its start along the ray
        Vec3 eye = Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord);
        MovingObjectPosition hit = original.call(world, start, end, liquids, noBox, uncollidable);
        return WaterRay.clip(world, eye, end, hit);
    }
}
