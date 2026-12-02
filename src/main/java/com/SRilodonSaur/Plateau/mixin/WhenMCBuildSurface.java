package com.SRilodonSaur.Plateau.mixin;

import com.SRilodonSaur.Plateau.biome.PlateauRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Queue;

@Mixin(NoiseBasedChunkGenerator.class)
public class WhenMCBuildSurface {
    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("HEAD"))
    private void onBuildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk, CallbackInfo ci) {
        if (!region.getLevel().dimension().equals(Level.OVERWORLD)) return;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxX = chunk.getPos().getMaxBlockX();
        int maxZ = chunk.getPos().getMaxBlockZ();
        Queue<BlockPos> queue = new ArrayDeque<>();
        for (int x = minX;x <= maxX;x++){
            for(int z = minZ;z <= maxZ;z++){
                int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
                var biome = chunk.getNoiseBiome(QuartPos.fromBlock(x),QuartPos.fromBlock(topY),QuartPos.fromBlock(z));
                if (!biome.is(PlateauRegion.PLATEAU)) continue;
                queue.add(new BlockPos(x,topY,z));
            }
        }
        var plateauNoise = randomState.getOrCreateNoise(Noises.SURFACE);
        while (!queue.isEmpty()){
            BlockPos blockPos = queue.poll();
            int x = blockPos.getX();
            int z = blockPos.getZ();

            double noise = plateauNoise.getValue(x * 0.25, 0.0, z * 0.25);
            noise = Mth.clamp(noise, -1.0, 1.0);
            int noiseY = 145 + (int) Math.round(noise * 14);
//            chunk.setBlockState(blockPos, Blocks.STONE.defaultBlockState(),false);
            for(int y = blockPos.getY() + 1; y <= noiseY;y++){
                chunk.setBlockState(new BlockPos(blockPos.getX(),y,blockPos.getZ()), Blocks.STONE.defaultBlockState(),false);
            }
        }
    }
}