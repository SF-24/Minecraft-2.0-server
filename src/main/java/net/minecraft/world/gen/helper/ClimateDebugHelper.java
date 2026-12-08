package net.minecraft.world.gen.helper;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import static net.minecraft.world.biome.BiomeGenBase.oceanList;

public class ClimateDebugHelper {

    public static BiomeGenBase[] getOceanBiomeList() {
        return BiomeList.oceanBiomeList;
    }

    public static BiomeGenBase[] getBiomeList(int k) {
        switch (k) {
            case 1 -> {return new BiomeGenBase[]{BiomeGenBase.icePlains};}
            case 2 -> {return new BiomeGenBase[]{BiomeGenBase.volcanic_wasteland};}
            case 3 -> {return new BiomeGenBase[]{BiomeGenBase.plains};}
            case 4 -> {return new BiomeGenBase[]{BiomeGenBase.desert};}
        }
        System.out.println("Error k: " + k);
        return new BiomeGenBase[]{BiomeGenBase.hell};
    }

    public static void genBiomes(int areaWidth, int[] aint1, int i, int j, int k, GenLayer genLayer) {
        if (oceanList[k]) {
            if(genLayer.nextInt(6)==0) {
                aint1[j + i * areaWidth] = (getOceanBiomeList()[genLayer.nextInt(getOceanBiomeList().length)]).biomeID;
            } else {
                aint1[j + i * areaWidth] = k;
            }
        } else if (k == BiomeGenBase.mushroomIsland.biomeID) {
            aint1[j + i * areaWidth] = k;
        } else if (k >= 1 && k <= 4) {
            int biome = (getBiomeList(k)[genLayer.nextInt(getBiomeList(k).length)]).biomeID;
            BiomeList.getBiomeOverrides(biome, genLayer);

            aint1[j + i * areaWidth] = biome;
        } else {
            aint1[j + i * areaWidth] = BiomeGenBase.mushroomIsland.biomeID;
        }
    }
}
