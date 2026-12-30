package net.mineshaft.cavegen;

import net.minecraft.world.chunk.ChunkPrimer;

public class CaveType {
    protected boolean replaceCaveWall;
    protected boolean decorateCaveFloor;
    protected short caveWallBlockId;
    protected String name;
    protected CaveHeight height;
    protected int decorationCount;
    protected boolean spawnCobwebs;

    public CaveType(CaveHeight height, String name)
    {
        new CaveType(height,name,false, (short) 16);
    }

    public CaveType(CaveHeight height, String name, boolean replaceCaveWall, short caveWallBlockId)
    {
        this.decorationCount=1;
        this.name = name;
        this.spawnCobwebs=true;
        this.height = height;
        this.replaceCaveWall = replaceCaveWall;
        this.caveWallBlockId = caveWallBlockId;
    }

    public String getName() {return this.name;}

    public void decorateCaveWall(ChunkPrimer chunkPrimer, int localChunkX, int localChunkY, int localChunkZ, double dx, double dy, double dz, double shellRadiusLimit, boolean isCircularRoom) {
        if(!replaceCaveWall && !decorateCaveFloor) return;

        if (dx * dx + dy * dy + dz * dz >= shellRadiusLimit)
        {
            return;
        }

        int blockId = chunkPrimer.getBlock(localChunkX, localChunkY, localChunkZ);

        if (isReplaceCaveWall(blockId))
        {
            if(replaceCaveWall) {
                chunkPrimer.setBlockFromId(localChunkX, localChunkY, localChunkZ, caveWallBlockId);
            }
            if(decorateCaveFloor && (dy <= -0.7D) && (chunkPrimer.getBlock(localChunkX, localChunkY + 1, localChunkZ) == 0)) {
                this.decorateFloor(chunkPrimer,localChunkX,localChunkY,localChunkZ,isCircularRoom);
            }

        }
    }

    public void decorateFloor(ChunkPrimer chunkPrimer, int localChunkX, int localChunkY, int localChunkZ, boolean isCircularRoom) {

    }

    protected boolean isReplaceCaveWall(int id) {
        return id == 16 || id == 17 || id == 18 || id == 19 || id == 20 || id == 21 || id == 22 || id == 23 || id == 32 || id == 48 || id == 49 || id == 50 ;
    }
}
