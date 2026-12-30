package net.minecraft.entity.boss;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.util.Random;

public class EntityWildfireMovementUtil {

    public static boolean cantMoveTo(EntityWildfire wildFire, Vec3 pos) {
        Vec3 vec3d = new Vec3(wildFire.posX, wildFire.posY, wildFire.posZ);
        if (pos.squareDistanceTo(vec3d) > Math.pow(getMaxMoveDistance(wildFire),2)) {
            return true;
        }
        // FIXED: Replaced level().clip(new ClipContext(...)) with worldObj.rayTraceBlocks(...)
        MovingObjectPosition hit = wildFire.worldObj.rayTraceBlocks(vec3d, pos, false, true, false);
        return hit != null && hit.typeOfHit != MovingObjectPosition.MovingObjectType.MISS;    }

    private static double getMaxMoveDistance(EntityWildfire wildFire) {
        return Math.max(50.0, wildFire.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.followRange).getAttributeValue());
    }

    public static Vec3 findFirePos(EntityWildfire wildFire, boolean findAnyway) {
        BlockPos blockPos = wildFire.getPosition();
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Random random = wildFire.getRNG();

        for (int i = 0; i < 100; i++) {
            int x = -7 + random.nextInt(15);
            int y = 2;
            int z = -7 + random.nextInt(15);

            // FIXED: 1.8.9 MutableBlockPos uses func_181079_c(x, y, z) instead of set(...)
            mutable.set(blockPos.getX() + x, blockPos.getY() + y, blockPos.getZ() + z);

            // FIXED: Replaced non-existent worldObj.getBlockId(...) with worldObj.isAirBlock(mutable)
            while (wildFire.worldObj.isAirBlock(mutable) && y > -4) {
                y--;
                mutable.set(blockPos.getX() + x, blockPos.getY() + y, blockPos.getZ() + z);
            }

            // FIXED: Replaced isWithinHome(...) with func_180485_d(mutable), and fixed getBlockState(x,y,z) (was checking relative offsets instead of mutable!)
            if (wildFire.isWithinHomeDistanceFromPosition(mutable) && wildFire.worldObj.getBlockState(mutable).getBlock() == Blocks.fire) {
                return new Vec3(mutable.getX() + 0.5D, mutable.getY() + 0.5D, mutable.getZ() + 0.5D); // FIXED: Vec3.atCenterOf does not exist in 1.8.9
            }
        }

        if (findAnyway) {
            return new Vec3(mutable.getX() + 0.5D, mutable.getY() + 0.5D, mutable.getZ() + 0.5D); // FIXED: Replaced Vec3.atCenterOf(mutable)
        }
        return null;
    }

}
