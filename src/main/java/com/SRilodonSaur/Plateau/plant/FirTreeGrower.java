package com.SRilodonSaur.Plateau.plant;

import com.SRilodonSaur.Plateau.PlateauMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractMegaTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.List;

public class FirTreeGrower extends AbstractMegaTreeGrower {
    private static final List<ResourceKey<ConfiguredFeature<?, ?>>> NORMAL_LIR_TREES = List.of(buildKey("short_fir"),buildKey("medium_fir"),buildKey("tall_fir"));
    private static final List<ResourceKey<ConfiguredFeature<?, ?>>> BIG_LIR_TREES = List.of(buildKey("short_big_fir"),buildKey("medium_big_fir"),buildKey("tall_big_fir"));


    @Override
    protected  ResourceKey<ConfiguredFeature<?,?>> getConfiguredFeature(RandomSource randomSource, boolean isFlower) {
        return NORMAL_LIR_TREES.get(randomSource.nextInt(NORMAL_LIR_TREES.size()));
    }
    @Override
    protected ResourceKey<ConfiguredFeature<?,?>> getConfiguredMegaFeature(RandomSource randomSource) {
        return BIG_LIR_TREES.get(randomSource.nextInt(BIG_LIR_TREES.size()));
    }

    private static ResourceKey<ConfiguredFeature<?,?>> buildKey(String name){
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID,name));

    }

}
