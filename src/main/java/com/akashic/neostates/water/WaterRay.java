package com.akashic.neostates.water;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.akashic.neostates.api.NeoStates;

/**
 * What a bucket or a bottle points at: 1.21.1's {@code ClipContext.Fluid.SOURCE_ONLY} for hosted water. Vanilla's ray
 * stops at water blocks, but goes through the water around a fence or a chain.
 */
public final class WaterRay {

    private WaterRay() {}

    /**
     * @param hit what vanilla's ray found, may be null
     * @return the first cell with hosted water when the ray meets that water before anything else, else {@code hit}
     */
    public static MovingObjectPosition clip(World world, Vec3 start, Vec3 end, MovingObjectPosition hit) {
        Vec3 stop = hit == null ? end : hit.hitVec;
        double limit = start.squareDistanceTo(stop) - 1.0E-7D;
        double dx = stop.xCoord - start.xCoord;
        double dy = stop.yCoord - start.yCoord;
        double dz = stop.zCoord - start.zCoord;
        int x = MathHelper.floor_double(start.xCoord);
        int y = MathHelper.floor_double(start.yCoord);
        int z = MathHelper.floor_double(start.zCoord);
        double nextX = first(start.xCoord, x, dx);
        double nextY = first(start.yCoord, y, dy);
        double nextZ = first(start.zCoord, z, dz);
        while (true) {
            if (WaterLayer.get(world, x, y, z) && WaterHolders.canHold(world.getBlock(x, y, z))) {
                MovingObjectPosition water = meet(world, x, y, z, start, end);
                if (water != null && (hit == null || start.squareDistanceTo(water.hitVec) < limit)) {
                    return water;
                }
            }
            double next = Math.min(nextX, Math.min(nextY, nextZ));
            if (!(next <= 1.0D)) {
                return hit;
            }
            if (next == nextX) {
                x += dx > 0.0D ? 1 : -1;
                nextX += Math.abs(1.0D / dx);
            } else if (next == nextY) {
                y += dy > 0.0D ? 1 : -1;
                nextY += Math.abs(1.0D / dy);
            } else {
                z += dz > 0.0D ? 1 : -1;
                nextZ += Math.abs(1.0D / dz);
            }
        }
    }

    /** How far along the ray (0 to 1) it leaves its first cell on that axis. */
    private static double first(double start, int cell, double length) {
        if (length == 0.0D) {
            return Double.POSITIVE_INFINITY;
        }
        return length > 0.0D ? (cell + 1 - start) / length : (cell - start) / length;
    }

    private static MovingObjectPosition meet(World world, int x, int y, int z, Vec3 start, Vec3 end) {
        double surface = NeoStates.surfaceY(world, x, y, z);
        AxisAlignedBB water = AxisAlignedBB
            .getBoundingBox(x, y, z, x + 1, Double.isNaN(surface) ? y + 8.0D / 9.0D : surface, z + 1);
        if (water.isVecInside(start)) {
            return new MovingObjectPosition(
                x,
                y,
                z,
                1,
                Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord));
        }
        MovingObjectPosition side = water.calculateIntercept(start, end);
        return side == null ? null : new MovingObjectPosition(x, y, z, side.sideHit, side.hitVec);
    }
}
