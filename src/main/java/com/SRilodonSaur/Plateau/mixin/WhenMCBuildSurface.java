package com.SRilodonSaur.Plateau.mixin;

import com.SRilodonSaur.Plateau.biome.PlateauFirForestRegion;
import com.SRilodonSaur.Plateau.biome.PlateauRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

//用于抬高高原的y值
@Mixin(NoiseBasedChunkGenerator.class)
public class WhenMCBuildSurface {
//    @Unique
//    private static final Map<ServerLevel, Map<ChunkPos, Set<BlockPos>>> edge = Collections.synchronizedMap(new WeakHashMap<>());
//    @Unique
//    private static final Map<Integer,HashSet<BlockPos>> ringSet = new HashMap<>();

    //该方法在游戏铺地表之前被调用
    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("HEAD"))
    private void onBuildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk, CallbackInfo ci) {
        if (!region.getLevel().dimension().equals(Level.OVERWORLD)) return;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxX = chunk.getPos().getMaxBlockX();
        int maxZ = chunk.getPos().getMaxBlockZ();
        Queue<BlockPos> queue = new ArrayDeque<>();
        Queue<BlockPos> ringQueue = new ArrayDeque<>();
        HashMap<Queue<BlockPos>,Integer> ringMap = new HashMap<>();
        HashSet<ChunkAccess> tmpChunkSet = new HashSet<>();
        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;
        for(int dx = -1;dx <= 1;dx++){
            for (int dz = -1;dz <= 1;dz++){
                ChunkAccess nearChunk = region.getChunk(cx + dx,cz + dz,ChunkStatus.BIOMES,false);
                if(nearChunk == null) return;
                tmpChunkSet.add(nearChunk);
            }
        }
//        tmpChunkSet.add(chunk);
//                tmpChunkSet.add(region.getChunk(cx + 1, cz, ChunkStatus.BIOMES, false));
//                tmpChunkSet.add(region.getChunk(cx - 1, cz, ChunkStatus.BIOMES, false));
//                tmpChunkSet.add(region.getChunk(cx, cz + 1, ChunkStatus.BIOMES, false));
//                tmpChunkSet.add(region.getChunk(cx, cz - 1, ChunkStatus.BIOMES, false));

            for(int x = minX;x <= maxX;x++){
                for(int z = minZ;z <= maxZ;z++){
                    int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
                    var biome = chunk.getNoiseBiome(QuartPos.fromBlock(x),QuartPos.fromBlock(topY),QuartPos.fromBlock(z));
                    if(!biome.is(PlateauRegion.PLATEAU)&&!biome.is(PlateauFirForestRegion.FIR_FOREST)) continue;
                    queue.add(new BlockPos(x, topY, z));
                }
        }



//            for(BlockPos pos : queue){
//                if(chunk.getNoiseBiome(QuartPos.fromBlock(pos.north().getX()),QuartPos.fromBlock(pos.north().getY()),QuartPos.fromBlock(pos.north().getZ())).is(PlateauRegion.PLATEAU)
//                        ||chunk.getNoiseBiome(QuartPos.fromBlock(pos.east().getX()),QuartPos.fromBlock(pos.east().getY()),QuartPos.fromBlock(pos.east().getZ())).is(PlateauRegion.PLATEAU)
//                        ||chunk.getNoiseBiome(QuartPos.fromBlock(pos.west().getX()),QuartPos.fromBlock(pos.west().getY()),QuartPos.fromBlock(pos.west().getZ())).is(PlateauRegion.PLATEAU)
//                        ||chunk.getNoiseBiome(QuartPos.fromBlock(pos.south().getX()),QuartPos.fromBlock(pos.south().getY()),QuartPos.fromBlock(pos.south().getZ())).is(PlateauRegion.PLATEAU)
//                )}
//                    ringQueue.add(pos);
//                }
//            }
        Queue<BlockPos> copyqueue = new ArrayDeque<>();
        if (queue.isEmpty()) {
            return;
        }
        HashMap<BlockPos, Boolean> biomeCache = new HashMap<>();
                int sampleY = region.getSeaLevel();
                var biomeSource = ((NoiseBasedChunkGenerator) (Object) this).getBiomeSource();
                var sampler = randomState.sampler();
                for (ChunkAccess nearChunk : tmpChunkSet){
                        if (nearChunk == null){
                            continue;}
                        ChunkPos cp = nearChunk.getPos();
                        for (int x = cp.getMinBlockX() - 32; x <= cp.getMaxBlockX() + 32; x++){
                                for (int z = cp.getMinBlockZ() - 32; z <= cp.getMaxBlockZ() + 32; z++){
                                    BlockPos samplePos = new BlockPos(QuartPos.fromBlock(x),QuartPos.fromBlock(sampleY),QuartPos.fromBlock(z));
                                    //var biome = biomeSource.getNoiseBiome(QuartPos.fromBlock(x),QuartPos.fromBlock(sampleY),QuartPos.fromBlock(z),sampler);
                                        if (biomeCache.computeIfAbsent(samplePos,pos -> {
                                                    var sampleBiome = biomeSource.getNoiseBiome(pos.getX(), pos.getY(), pos.getZ(), sampler);

                                                    return sampleBiome.is(PlateauRegion.PLATEAU) || sampleBiome.is(PlateauFirForestRegion.FIR_FOREST);

                                                }
                                        ) ) {
                                            copyqueue.add(new BlockPos(x, sampleY, z));
                                        }
                                    }
                            }
                    }
                var ringSet = makeRingSet(copyqueue);
        var plateauNoise = randomState.getOrCreateNoise(Noises.SURFACE);
        while (!queue.isEmpty()){
            BlockPos blockPos = queue.poll();
            double ring = findKey(blockPos.atY(sampleY),ringSet);
            if(ring >= 48){
                ring = 48;
            }
            int x = blockPos.getX();
            int z = blockPos.getZ();
            int y2 = blockPos.getY();
            //var biome = chunk.getNoiseBiome(QuartPos.fromBlock(blockPos.getX()),QuartPos.fromBlock(blockPos.getY()),QuartPos.fromBlock(blockPos.getZ()));
            //对梯度进行平滑处理
            double noise = plateauNoise.getValue(x*0.25,0.0,z*0.25);
            noise = Mth.clamp(noise,-1.0,1.0);
            int noiseY = (145 + (int) Math.round(noise*14));
            double t = Mth.clamp((ring - 1)/47.0,0.0,1.0);
            t = t*t*(3.0 - 2.0*t);
            noiseY = y2 + (int)Math.round(Math.max(0,noiseY - y2)*t);
//            chunk.setBlockState(blockPos, Blocks.STONE.defaultBlockState(),false);
            for(int y = blockPos.getY() + 1; y <= noiseY;y++){
                chunk.setBlockState(new BlockPos(blockPos.getX(),y,blockPos.getZ()),Blocks.STONE.defaultBlockState(),false);
            }
        }
    }
    //通过联合队列求blockpos集合和圈数的关系map
    private static HashMap<Integer, Set<BlockPos>> makeRingSet(Queue<BlockPos> queue){
        HashMap<Integer, Set<BlockPos>> ringSet = new HashMap<>();
        Set<BlockPos> left = new HashSet<>(queue);
        Queue<BlockPos> ringQueue = new ArrayDeque<>();
        for(BlockPos pos : left){
            if (!left.contains(pos.north())||!left.contains(pos.east())||!left.contains(pos.south())||!left.contains(pos.west())){
                ringQueue.add(pos);
            }
        }
        for(BlockPos pos : ringQueue){
            left.remove(pos);
        }
        for(int ring = 1;!ringQueue.isEmpty();ring++){
            int layerSize = ringQueue.size();
            Set<BlockPos> layer = new HashSet<>();
            for (int i = 0; i < layerSize; i++) {
                BlockPos pos = ringQueue.remove();
                layer.add(pos);
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos neighbor = pos.relative(direction);
                    if (left.remove(neighbor)) {
                        ringQueue.add(neighbor);
                    }
                }
            }
            ringSet.put(ring, layer);
        }
        return ringSet;
    }
    //根据blockpos求圈数
    private static int findKey(BlockPos blockPos,HashMap<Integer, Set<BlockPos>> hashMap){
        for(Map.Entry<Integer, Set<BlockPos>> e : hashMap.entrySet()){
            Set<BlockPos> set = e.getValue();
            if(!set.isEmpty()&&set.contains(blockPos)){
                return e.getKey();
            }
        }
        return 1;
    }
}