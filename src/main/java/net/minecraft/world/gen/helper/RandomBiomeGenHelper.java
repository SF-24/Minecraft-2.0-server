package net.minecraft.world.gen.helper;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import static net.minecraft.world.biome.BiomeGenBase.oceanList;

public class RandomBiomeGenHelper {

    public static BiomeGenBase[] getOceanBiomeList() {
        return BiomeList.oceanBiomeList;
    }

    public static BiomeGenBase[] getRandomBiomeList() {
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
            // a -> getIntCache? or aint1 or this.nextInt
            int biome = (getRandomBiomeList()[genLayer.nextInt(getRandomBiomeList().length)]).biomeID;
            BiomeList.getBiomeOverrides(biome, genLayer);
            //                        if(((biome== stoneMountains.biomeID) && (this.nextInt(5)==0)) || ((biome== icePlains.biomeID) && (this.nextInt(20)==0))) biome=BiomeGenBase.frozenMesa.biomeID;

            aint1[j + i * areaWidth] = biome;
        } else {
            aint1[j + i * areaWidth] = BiomeGenBase.mushroomIsland.biomeID;
        }
    }

}
