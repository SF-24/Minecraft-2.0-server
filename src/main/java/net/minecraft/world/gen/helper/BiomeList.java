package net.minecraft.world.gen.helper;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import static net.minecraft.world.biome.BiomeGenBase.*;

public class BiomeList {

    public static final BiomeGenBase[] oceanBiomeList = {archipelago};

    public static final BiomeGenBase[] randomBiomeList = new BiomeGenBase[] {
            volcanic_wasteland, mesaPlateau, mesa,
            desert, desert, desert, savanna, savanna, plains,
            jungle,jungle, tropical_swampland, rainforest,
            forest, roofedForest, extremeHills, plains, birchForest, swampland, roofedSwamp,
            forest, autumnalForest, taiga, megaTaiga, coldTaiga, stoneMountains,
            iceMountains, icePlains, icePlains, icePlains
    };
    public static final BiomeGenBase[] coldBiomeList = new BiomeGenBase[] {
            volcanic_wasteland, extremeHills, mesa,
            desert, desert, desert, savanna, plains, plains,
            jungle,forest, swampland, rainforest,
            forest, roofedForest, extremeHills, plains, birchForest, swampland, roofedSwamp,
            forest, autumnalForest, taiga, megaTaiga, coldTaiga, stoneMountains,
            iceMountains, icePlains, icePlains, icePlains
    };
    public static final BiomeGenBase[] warmBiomeList = new BiomeGenBase[] {
            volcanic_wasteland, mesaPlateau, mesa,
            desert, desert, desert, savanna, savanna, plains,
            jungle,jungle, tropical_swampland, rainforest,
            forest, birchForest, extremeHills, plains, birchForest, swampland, roofedSwamp,
            forest, autumnalForest, taiga, megaTaiga, taiga, stoneMountains,
            iceMountains, plains, plains, plains
    };

    public static int getBiomeOverrides(int biome, GenLayer genLayer) {
        if((biome==autumnalForest.biomeID || biome==birchForest.biomeID) && (genLayer.nextInt(4)==0)) biome=lorienForest.biomeID;
        if((biome== mesa.biomeID || biome== mesaPlateau.biomeID) && (genLayer.nextInt(5)==0)) biome= mesaPlateau_F.biomeID;
        return biome;
        //                        if(((biome== stoneMountains.biomeID) && (this.nextInt(5)==0)) || ((biome== icePlains.biomeID) && (this.nextInt(20)==0))) biome=BiomeGenBase.frozenMesa.biomeID;
    }
}
