package com.SRilodonSaur.Plateau.biome;

import com.SRilodonSaur.Plateau.PlateauMod;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class PlateauFirForestRegion extends Region {
    public static final ResourceKey<Biome> FIR_FOREST = ResourceKey.create(Registries.BIOME,ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID,"fir_forest"));
    public PlateauFirForestRegion(){
        super(ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID,"fir_forest_biome"),RegionType.OVERWORLD,0);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,Consumer<Pair<Climate.ParameterPoint,ResourceKey<Biome>>> mapper){
        addBiome(mapper, Climate.parameters(0, 0, 0, 0, 0, 0, 0), FIR_FOREST);
    }
}
