package com.SRilodonSaur.Plateau.biome;


import com.SRilodonSaur.Plateau.PlateauMod;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.worldgen.IExtendedParameterList;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class PlateauRegion extends Region {
    public static final ResourceKey<Biome> PLATEAU = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID, "plateau"));

    private static final Map<Climate.Sampler, Map<BlockPos, Boolean>> areaCache = new IdentityHashMap<>();

    public PlateauRegion() {
        super(ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID, "overworld"),
                RegionType.OVERWORLD, 8);
    }
    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceBiome(Biomes.SNOWY_PLAINS, PLATEAU);
            builder.replaceBiome(Biomes.FROZEN_RIVER, PLATEAU);
        });
    }
    private static boolean canPlace(int x, int y, int z, Climate.Sampler sampler, IExtendedParameterList<Holder<Biome>> terraBlenderList,int limit){

        Map<BlockPos, Boolean> cache;
               synchronized (areaCache){
                     if(areaCache.size() >= 16 && !areaCache.containsKey(sampler)){
                               areaCache.clear();
                           }
                       cache = areaCache.computeIfAbsent(sampler, s -> new ConcurrentHashMap<>());
                   }

        Queue<BlockPos> queue = new LinkedList<>();
        HashSet<BlockPos> visited = new HashSet<>();
        queue.add(new BlockPos(x,y,z));
        visited.add(new BlockPos(x,y,z));
        ArrayList<BlockPos> points = new ArrayList<>();
                boolean enough = false;
        while (!queue.isEmpty()){
            BlockPos bp = queue.poll();
            Boolean result = cache.get(bp);
            if(result != null){
                enough = result;
                break;
            }
            var climate = sampler.sample(bp.getX(),y, bp.getZ());
            var biome = terraBlenderList.findValuePositional(climate,bp.getX(),y,bp.getZ());
            if(!(biome.is(PLATEAU) || biome.is(Biomes.FROZEN_RIVER))){
                continue;
            }
            points.add(bp);
                     if(points.size() >= limit){
                            enough = true;
                              break;
                          }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos pos = bp.relative(dir);
                if(visited.add(pos)){
                    queue.add(pos);
                }
            }
        }
        if(cache.size() + points.size() > 40000){
                      cache.clear();
                   }
                for (BlockPos bp : points){
                        cache.put(bp, enough);
                    }
                return enough;
    }

    public static Holder<Biome> biomeFilter(int x, int y, int z, Climate.Sampler sampler, Climate.ParameterList<Holder<Biome>> biomeList) {
        //@SuppressWarnings("unchecked")
        var terraBlenderList = (IExtendedParameterList<Holder<Biome>>) biomeList;
        var climate = sampler.sample(x, y, z);
        var biome = terraBlenderList.findValuePositional(climate, x, y, z);



        if (!biome.is(PLATEAU)) {
            return biome;
        }
        if (canPlace(x, y, z, sampler, terraBlenderList,1000)) {
            return biome;
        }
        return biomeList.findValue(climate);
    }


}
