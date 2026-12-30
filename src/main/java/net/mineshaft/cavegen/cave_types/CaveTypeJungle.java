package net.mineshaft.cavegen.cave_types;

import net.minecraft.world.chunk.ChunkPrimer;
import net.mineshaft.cavegen.CaveHeight;
import net.mineshaft.cavegen.CaveType;

public class CaveTypeJungle extends CaveType {
    public CaveTypeJungle(CaveHeight height, String name) {
        super(height, name);
    }

    @Override
    public void decorateFloor(ChunkPrimer chunkPrimer, int localChunkX, int localChunkY, int localChunkZ, boolean isCircularRoom) {
        if(isCircularRoom) {
            chunkPrimer.setBlockFromId(localChunkX,localChunkY,localChunkZ, (short) 32);
        }
    }

}
