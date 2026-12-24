package com.akashic.neostates.mixin.early.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.neostates.water.WaterHolders;
import com.akashic.neostates.water.WaterLayer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Vanilla's chunk renderer only runs the translucent pass over a section when some block of the first pass said it
 * draws there. A block that may hold water says so in a section that has hosted water, or that water would be skipped
 * when there is no other translucent block. Sections without any keep to one pass: leaves are holders too, and a
 * forest is full of them. Angelica does not use this method.
 */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer_WaterPass {

    @Shadow
    public World worldObj;

    @Shadow
    public int posX;

    @Shadow
    public int posY;

    @Shadow
    public int posZ;

    @WrapOperation(
        method = "updateRenderer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getRenderBlockPass()I"))
    private int neostates$holdersNeedTheWaterPass(Block block, Operation<Integer> original) {
        int pass = original.call(block);
        return pass < 1 && WaterHolders.canHold(block)
            && WaterLayer.any(this.worldObj.getChunkFromBlockCoords(this.posX, this.posZ), this.posY >> 4) ? 1 : pass;
    }
}
