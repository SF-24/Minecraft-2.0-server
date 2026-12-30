
package net.minecraft.world.gen;

import com.google.common.base.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSandStone;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.mineshaft.cavegen.CaveRegistry;
import net.mineshaft.cavegen.CaveType;
import net.mineshaft.cavegen.CaveUtil;

import java.util.Random;

// Todo: Optimise

public class MapGenCaves extends MapGenBase
{
//    Random randDecorator = null;
//    static final int CAVE_SANDSTONE_ID = 27;

    protected void addTunnel(long seed, int p_180703_3_, int p_180703_4_, ChunkPrimer p_180703_5_, double p_180703_6_, double p_180703_8_, double p_180703_10_)
    {
        this.addRoom(seed, p_180703_3_, p_180703_4_, p_180703_5_, p_180703_6_, p_180703_8_, p_180703_10_, 1.0F + this.rand.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5D);
    }

    protected void addRoom(long seed, int originX, int originZ, ChunkPrimer chunkPrimer, double tunnelCentreX, double tunnelCentreY, double tunnelCentreZ, float baseRadius, float tunnelYaw, float tunnelPitch, int setIncrement, int stepCount, double ellipsoidStretchFactor)
    {
        // Allocate random decorator if missing.
        // Warning: generation of cobwebs and cave decoration will vary and not be tied to the world seed!
//        if(randDecorator==null) randDecorator=new Random(seed);

        CaveType caveType = CaveRegistry.getCaveType(worldObj.getBiomeGenForCoords((int) tunnelCentreX, (int) tunnelCentreZ).biomeID, (int) tunnelCentreX, (int) (tunnelCentreY + 0.5), (int) tunnelCentreZ);

        double d0 = (double)(originX * 16 + 8);
        double d1 = (double)(originZ * 16 + 8);
        float f = 0.0F;
        float f1 = 0.0F;
        Random random = new Random(seed);

        if (stepCount <= 0)
        {
            int i = this.range * 16 - 16;
            stepCount = i - random.nextInt(i / 4);
        }

        boolean isCircularRoom = false;

        if (setIncrement == -1)
        {
            setIncrement = stepCount / 2;
            isCircularRoom = true;
        }

        int j = random.nextInt(stepCount / 2) + stepCount / 4;

        for (boolean flag = random.nextInt(6) == 0; setIncrement < stepCount; ++setIncrement)
        {
            double d2 = 1.5D + (double)(MathHelper.sin((float)setIncrement * (float)Math.PI / (float)stepCount) * baseRadius * 1.0F);
            double d3 = d2 * ellipsoidStretchFactor;
            float f2 = MathHelper.cos(tunnelPitch);
            float f3 = MathHelper.sin(tunnelPitch);
            tunnelCentreX += (double)(MathHelper.cos(tunnelYaw) * f2);
            tunnelCentreY += (double)f3;
            tunnelCentreZ += (double)(MathHelper.sin(tunnelYaw) * f2);

            if (flag)
            {
                tunnelPitch = tunnelPitch * 0.92F;
            }
            else
            {
                tunnelPitch = tunnelPitch * 0.7F;
            }

            tunnelPitch = tunnelPitch + f1 * 0.1F;
            tunnelYaw += f * 0.1F;
            f1 = f1 * 0.9F;
            f = f * 0.75F;
            f1 = f1 + (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            f = f + (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;

            if (!isCircularRoom && setIncrement == j && baseRadius > 1.0F && stepCount > 0)
            {
                this.addRoom(random.nextLong(), originX, originZ, chunkPrimer, tunnelCentreX, tunnelCentreY, tunnelCentreZ, random.nextFloat() * 0.5F + 0.5F, tunnelYaw - ((float)Math.PI / 2F), tunnelPitch / 3.0F, setIncrement, stepCount, 1.0D);
                this.addRoom(random.nextLong(), originX, originZ, chunkPrimer, tunnelCentreX, tunnelCentreY, tunnelCentreZ, random.nextFloat() * 0.5F + 0.5F, tunnelYaw + ((float)Math.PI / 2F), tunnelPitch / 3.0F, setIncrement, stepCount, 1.0D);
                return;
            }

            if (isCircularRoom || random.nextInt(4) != 0)
            {
                double d4 = tunnelCentreX - d0;
                double d5 = tunnelCentreZ - d1;
                double d6 = (double)(stepCount - setIncrement);
                double d7 = (double)(baseRadius + 2.0F + 16.0F);

                if (d4 * d4 + d5 * d5 - d6 * d6 > d7 * d7)
                {
                    return;
                }

                if (tunnelCentreX >= d0 - 16.0D - d2 * 2.0D && tunnelCentreZ >= d1 - 16.0D - d2 * 2.0D && tunnelCentreX <= d0 + 16.0D + d2 * 2.0D && tunnelCentreZ <= d1 + 16.0D + d2 * 2.0D)
                {
                    int minLocalX = MathHelper.floor_double(tunnelCentreX - d2) - originX * 16 - 1;
                    int maxLocalX = MathHelper.floor_double(tunnelCentreX + d2) - originX * 16 + 1;
                    int minY = MathHelper.floor_double(tunnelCentreY - d3) - 1;
                    int maxY = MathHelper.floor_double(tunnelCentreY + d3) + 1;
                    int minLocalZ = MathHelper.floor_double(tunnelCentreZ - d2) - originZ * 16 - 1;
                    int maxLocalZ = MathHelper.floor_double(tunnelCentreZ + d2) - originZ * 16 + 1;

                    if (minLocalX < 0)
                    {
                        minLocalX = 0;
                    }

                    if (maxLocalX > 16)
                    {
                        maxLocalX = 16;
                    }

                    if (minY < 1)
                    {
                        minY = 1;
                    }

                    if (maxY > 248)
                    {
                        maxY = 248;
                    }

                    if (minLocalZ < 0)
                    {
                        minLocalZ = 0;
                    }

                    if (maxLocalZ > 16)
                    {
                        maxLocalZ = 16;
                    }

                    boolean hitsWater = false;

                    for (int localX = minLocalX; !hitsWater && localX < maxLocalX; ++localX)
                    {
                        for (int localZ = minLocalZ; !hitsWater && localZ < maxLocalZ; ++localZ)
                        {
                            for (int localY = maxY + 1; !hitsWater && localY >= minY - 1; --localY)
                            {
                                // Local Y is always >= to 0
                                if (localY < 256)
                                {
                                    IBlockState iblockstate = chunkPrimer.getBlockState(localX, localY, localZ);

                                    // TODO: Review. Removed hits water variable
                                    if (iblockstate.getBlock() == Blocks.flowing_water || iblockstate.getBlock() == Blocks.water)
                                    {
                                        hitsWater = true;
                                    }

                                    if (localY != minY - 1 && localX != minLocalX && localX != maxLocalX - 1 && localZ != minLocalZ && localZ != maxLocalZ - 1)
                                    {
                                        localY = minY;
                                    }
                                }
                            }
                        }
                    }

                    if (!hitsWater)
                    {
                        BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

                        // Expand the shell by 1 to cover the wall
                        int shellMinX = Math.max(0, minLocalX - 1);
                        int shellMaxX = Math.min(16, maxLocalX + 1);
                        int shellMinY = Math.max(4, minY - 1);
                        int shellMaxY = Math.min(248, maxY + 1);
                        int shellMinZ = Math.max(0, minLocalZ - 1);
                        int shellMaxZ = Math.min(16, maxLocalZ + 1);

                        // Determine the values of constants
                        double horizontalShellMargin = 1.42D / d2;
                        double verticalShellMargin = 1.0D / d3;

                        double maxHorizSq = (1.0D + horizontalShellMargin) * (1.0D + horizontalShellMargin);
                        double minFloorShellDy = -0.7D - verticalShellMargin;
                        double shellRadiusLimit = 1.0D + Math.max(horizontalShellMargin, verticalShellMargin) * 2.0D;

                        // Iterate through positions
                        for (int localX = shellMinX; localX < shellMaxX; ++localX)
                        {
                            double dx = ((double)(localX + originX * 16) + 0.5D - tunnelCentreX) / d2;

                            for (int localZ = shellMinZ; localZ < shellMaxZ; ++localZ)
                            {
                                double dz = ((double)(localZ + originZ * 16) + 0.5D - tunnelCentreZ) / d2;
                                boolean isCarvingThroughGrassCoveredTerrain = false;

                                if (dx * dx + dz * dz < maxHorizSq)
                                {
                                    for (int localY = shellMaxY; localY >= shellMinY; --localY)
                                    {
                                        double dy = ((double)(localY - 1) + 0.5D - tunnelCentreY) / d3;
                                        if (dy <= minFloorShellDy)
                                        {
                                            break;
                                        }

                                        // If within the cave carver air replacement area
                                        if (dy > -0.7D && dx * dx + dy * dy + dz * dz < 1.0D)
                                        {
                                            IBlockState currentBlock = chunkPrimer.getBlockState(localX, localY, localZ);
                                            IBlockState topBlock = Objects.firstNonNull(chunkPrimer.getBlockState(localX, localY + 1, localZ), Blocks.air.getDefaultState());

                                            // Avoid carving through water
//                                            if (currentBlock.getBlock().getMaterial() == Material.water
//                                                    || topBlock.getBlock().getMaterial() == Material.water
//                                                    || (localY >= 58 && isAdjacentToWater(chunkPrimer, localX, localY, localZ)))
//                                            {
//                                                continue;
//                                            }

                                            if (currentBlock.getBlock() == Blocks.grass || currentBlock.getBlock() == Blocks.mycelium)
                                            {
                                                isCarvingThroughGrassCoveredTerrain = true;
                                            }

                                            if (this.isCarvableBlock(currentBlock, topBlock))
                                            {
                                                if (localY - 1 < 4 /*was 10*/)
                                                {
                                                    chunkPrimer.setBlockState(localX, localY, localZ, Blocks.lava.getDefaultState());
                                                }
                                                else
                                                {
                                                    // Set air
                                                    chunkPrimer.setBlockState(localX, localY, localZ, Blocks.air.getDefaultState());
                                                    if(chunkPrimer.getBlock(localX,localY+1,localZ)==498) {
                                                        chunkPrimer.setBlockFromId(localX,localY+1,localZ, (short) 0);
                                                    }

                                                    // Cave decoration logic, optimised
                                                    // Only 1/12 blocks attempt to decorate
                                                    // And function will only be parsed if the block is near a wall
                                                    // 0.0-> centre, 0.3-> near wall, 1.0-> edge of tunnel
//                                                    if(dz*dz+dx*dx < 0.4 && dy > 0.3) {  // Near ceiling
//                                                        if (randDecorator.nextInt(120) < (caveType!=null?caveType.getDecorationCount():1)) {
//                                                            CaveUtil.decorateCave(caveType, chunkPrimer, j3, j2, i2, randDecorator);
//                                                        }
//                                                    }

                                                    if (topBlock.getBlock() == Blocks.sand)
                                                    {
                                                        chunkPrimer.setBlockState(localX, localY + 1, localZ, topBlock.getValue(BlockSand.VARIANT) == BlockSand.EnumType.RED_SAND ? Blocks.red_sandstone.getDefaultState() : Blocks.sandstone.getDefaultState());
                                                    }

                                                    // set grass if carving through it.
                                                    if (isCarvingThroughGrassCoveredTerrain && chunkPrimer.getBlockIdPure(localX, localY - 1, localZ) == 3)
                                                    {
                                                        blockpos$mutableblockpos.set(localX + originX * 16, 0, localZ + originZ * 16);
                                                        chunkPrimer.setBlockState(localX, localY - 1, localZ, this.worldObj.getBiomeGenForCoords(blockpos$mutableblockpos).topBlock.getBlock().getDefaultState());
                                                    }

                                                    // Change the surface:
//                                                    CaveUtil.setCaveSurface(caveType,chunkPrimer,j3,j2,i2,randDecorator);
                                                }
                                            }
                                        }
                                        else
                                        {
                                            // Otherwise, replace the cave walls
                                            if(caveType!=null) {
                                                caveType.decorateCaveWall(chunkPrimer,localX,localY,localZ,dx,dy,dz,shellRadiusLimit,isCircularRoom||baseRadius >= 3.5F);
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isCircularRoom)
                        {
                            break;
                        }
                    }
                }
            }
        }
    }

    protected boolean isCarvableBlock(IBlockState block, IBlockState blockAbove)
    {
        return block.getBlock() == Blocks.stone || block.getBlock() == Blocks.dirt || block.getBlock() == Blocks.grass || block.getBlock() == Blocks.hardened_clay || block.getBlock() == Blocks.stained_hardened_clay || block.getBlock() == Blocks.sandstone || block.getBlock() == Blocks.packed_ice /*&& block.getValue(BlockSandStone.TYPE) == BlockSandStone.EnumType.DEFAULT)*/ || block.getBlock() == Blocks.red_sandstone || block.getBlock() == Blocks.mycelium || block.getBlock() == Blocks.snow_layer || (block.getBlock() == Blocks.sand || block.getBlock() == Blocks.gravel) && blockAbove.getBlock().getMaterial() != Material.water;
    }

    protected boolean isCarvableBlock(int idOfBlockToRemove, int idOfBlockAbove)
    {
        return (idOfBlockToRemove == 16 || (idOfBlockToRemove == 48 || (idOfBlockToRemove == 32 || (idOfBlockToRemove == Block.getMultipliedIdFromBlock(Blocks.hardened_clay) || (idOfBlockToRemove == Block.getMultipliedIdFromBlock(Blocks.stained_hardened_clay) || (idOfBlockToRemove == 384) || (idOfBlockToRemove == 2864) || (idOfBlockToRemove == 1760) || (idOfBlockToRemove == 1248) || (idOfBlockToRemove == 192) || idOfBlockToRemove == 208)) &&
                (idOfBlockAbove != Block.getMultipliedIdFromBlock(Blocks.water) && idOfBlockAbove != Block.getMultipliedIdFromBlock(Blocks.flowing_water)))));
    }


    /**
     * Recursively called by generate()
     */
    protected void recursiveGenerate(World worldIn, int chunkX, int chunkZ, int p_180701_4_, int p_180701_5_, ChunkPrimer chunkPrimerIn)
    {
        int i = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(40) + 1) + 1);

        if (this.rand.nextInt(15) != 0)
        {
            i = 0;
        }

        for (int j = 0; j < i; ++j)
        {
            double d0 = (double)(chunkX * 16 + this.rand.nextInt(16));
            double d1 = (double)this.rand.nextInt(this.rand.nextInt(120) + 8);
            double d2 = (double)(chunkZ * 16 + this.rand.nextInt(16));
            int k = 1;

            if (this.rand.nextInt(4) == 0)
            {
                this.addTunnel(this.rand.nextLong(), p_180701_4_, p_180701_5_, chunkPrimerIn, d0, d1, d2);
                k += this.rand.nextInt(4);
            }

            for (int l = 0; l < k; ++l)
            {
                float f = this.rand.nextFloat() * (float)Math.PI * 2.0F;
                float f1 = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float f2 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();

                if (this.rand.nextInt(10) == 0)
                {
                    f2 *= this.rand.nextFloat() * this.rand.nextFloat() * 3.0F + 1.0F;
                }

                this.addRoom(this.rand.nextLong(), p_180701_4_, p_180701_5_, chunkPrimerIn, d0, d1, d2, f2, f, f1, 0, 0, 1.0D);
            }
        }
    }

    // Important water check
    private boolean isAdjacentToWater(ChunkPrimer primer, int x, int y, int z)
    {
        return (x > 0 && primer.getBlockState(x - 1, y, z).getBlock().getMaterial() == Material.water)
                || (x < 15 && primer.getBlockState(x + 1, y, z).getBlock().getMaterial() == Material.water)
                || (z > 0 && primer.getBlockState(x, y, z - 1).getBlock().getMaterial() == Material.water)
                || (z < 15 && primer.getBlockState(x, y, z + 1).getBlock().getMaterial() == Material.water);
    }
}
