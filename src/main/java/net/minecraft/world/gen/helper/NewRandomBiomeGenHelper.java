package net.minecraft.world.gen.helper;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import static net.minecraft.world.biome.BiomeGenBase.oceanList;

public class NewRandomBiomeGenHelper {

    public static BiomeGenBase[] getOceanBiomeList() {
        return BiomeList.oceanBiomeList;
    }

    public static BiomeGenBase[] getBiomeList(int k) {
        switch (k) {
            case 1, 2 -> {return BiomeList.coldBiomeList;}
            case 3 -> {return BiomeList.randomBiomeList;}
            case 4 -> {return BiomeList.warmBiomeList;}
        }
        return BiomeList.randomBiomeList;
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
            biome = BiomeList.getBiomeOverrides(biome, genLayer);

            aint1[j + i * areaWidth] = biome;
        } else {
            aint1[j + i * areaWidth] = BiomeGenBase.mushroomIsland.biomeID;
        }
    }
}
