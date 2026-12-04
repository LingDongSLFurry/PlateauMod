package com.SRilodonSaur.Plateau.biome;


import com.SRilodonSaur.Plateau.PlateauMod;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraftforge.common.Tags;
import net.minecraftforge.server.ServerLifecycleHooks;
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
                RegionType.OVERWORLD, 0);
    }
    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addBiome(mapper, Climate.parameters(0,0,0,0,0,0,0),PLATEAU);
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
//            var climate = sampler.sample(bp.getX(),y, bp.getZ());
//            var biome = terraBlenderList.findValuePositional(climate,bp.getX(),y,bp.getZ());
            if(!isCandidate(bp.getX(),bp.getZ(),sampler)){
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

    public static Holder<Biome> biomeFilter(int x, int y, int z, Climate.Sampler sampler, Climate.ParameterList<Holder<Biome>> biomeList){
        //@SuppressWarnings("unchecked")
        var terraBlenderList = (IExtendedParameterList<Holder<Biome>>) biomeList;
        var climate = sampler.sample(x, y, z);
        var biome = terraBlenderList.findValuePositional(climate, x, y, z);

        var server = ServerLifecycleHooks.getCurrentServer();
        if(isCandidate(x,z,sampler)){
            if (!biome.is(PLATEAU)&&canPlace(x, y, z, sampler, terraBlenderList, 1000)&&!biome.is(Tags.Biomes.IS_UNDERGROUND)){
                if (isFirForest(x,z,sampler)){
                 return server.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(PlateauFirForestRegion.FIR_FOREST);
                }
                return server.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(PLATEAU);
            }
        }
        return biome;
    }
    private static boolean isCandidate(int x,int z,Climate.Sampler sampler){
        var landPos = new DensityFunction.SinglePointContext(QuartPos.toBlock(x),0,QuartPos.toBlock(z));
        if (sampler.continentalness().compute(landPos) <= -0.11) return false;

        var noisePos = new DensityFunction.SinglePointContext(x + 100000,0,z - 100000);
        return sampler.erosion().compute(noisePos) > 0.25;
    }
    private static boolean isFirForest(int x,int z,Climate.Sampler sampler) {
        int bx = QuartPos.toBlock(x);
        int bz = QuartPos.toBlock(z);
        var pos = new DensityFunction.SinglePointContext(bx*2 + 24000,0,bz*2 - 36000);
        return sampler.humidity().compute(pos) > 0.20;
    }
}
