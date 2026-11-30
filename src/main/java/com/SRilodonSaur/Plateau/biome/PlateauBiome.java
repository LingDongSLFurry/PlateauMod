package com.SRilodonSaur.Plateau.biome;


import com.SRilodonSaur.Plateau.PlateauMod;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public final class PlateauBiome extends Region {
    private static final ResourceKey<Biome> PLATEAU = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID, "plateau"));

    public PlateauBiome() {
        super(ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID, "overworld"),
                RegionType.OVERWORLD, 2);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        var plateauClimate = Climate.parameters(
                Climate.Parameter.span(-1.0F, -0.15F), // 温度
                Climate.Parameter.span(-1.0F, 0.0F),   // 湿度
                Climate.Parameter.span(0.23F, 1.0F),   // 大陆性
                Climate.Parameter.span(-2.0F, 2.0F), // 侵蚀
                Climate.Parameter.span(-0.25F, 0.15F), // 深度
                Climate.Parameter.span(-2.0F, 2.0F),   // 奇异度
                0.0F
        );
        addBiome(mapper, plateauClimate, PLATEAU);
    }
}