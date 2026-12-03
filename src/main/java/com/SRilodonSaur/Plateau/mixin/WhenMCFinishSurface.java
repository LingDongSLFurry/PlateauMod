package com.SRilodonSaur.Plateau.mixin;


import com.SRilodonSaur.Plateau.PlateauMod;
import com.SRilodonSaur.Plateau.biome.PlateauRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Random;

@Mixin(NoiseBasedChunkGenerator.class)
public class WhenMCFinishSurface {
    @Inject(method = "applyCarvers", at = @At("TAIL"))
    private void onFinishSurface(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
                                 StructureManager structures, ChunkAccess chunk, GenerationStep.Carving carving, CallbackInfo ci) {
        if(!region.getLevel().dimension().equals(Level.OVERWORLD)) return;
        int maxX = chunk.getPos().getMaxBlockX();
        int maxZ = chunk.getPos().getMaxBlockZ();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        var random = randomState.getOrCreateRandomFactory(ResourceLocation.fromNamespaceAndPath(PlateauMod.MODID, "surface_mix"));
        for(int x = minX;x <= maxX;x++){
            for(int z = minZ;z <= maxZ;z++){
                BlockPos blockPos = new BlockPos(x,chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z),z);
                var biome = region.getBiome(blockPos);
                if (!biome.is(PlateauRegion.PLATEAU)){
                    continue;
                }
                if (chunk.getBlockState(blockPos).is(Blocks.GRASS_BLOCK)&&chunk.getBlockState(blockPos.below()).isFaceSturdy(region,blockPos.below(), Direction.UP)){
                    boolean result = random.at(blockPos).nextInt(100) < 10;
                    if (result){
                        chunk.setBlockState(blockPos, PlateauMod.ROUGH_GRAVEL.get().defaultBlockState(), false);
                    }


                }
            }
        }
        int canChuckSpawnArtemisia = random.at(new BlockPos(chunk.getPos().getMaxBlockX(),0,chunk.getPos().getMaxBlockZ())).nextInt(100);
        if (canChuckSpawnArtemisia >= 30) return;
        int spawnArtemisiaOffsetX = random.at(new BlockPos(chunk.getPos().getMaxBlockX(),0,chunk.getPos().getMaxBlockZ())).nextInt(4,16);
        int spawnArtemisiaOffsetZ = random.at(new BlockPos(chunk.getPos().getMaxBlockX(),0,chunk.getPos().getMaxBlockZ())).nextInt(4,16);

        int spawnArtemisiaX = maxX + spawnArtemisiaOffsetX;
        int spawnArtemisiaZ = maxZ + spawnArtemisiaOffsetZ;
        //BlockPos  spawnArtemisiaPos = new BlockPos(spawnArtemisiaX,chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,spawnArtemisiaX,spawnArtemisiaZ),spawnArtemisiaZ);

        HashSet<BlockPos> spawnArtemisiaSet = new HashSet<>();
        var offsetRandom = random.at(minX, 0, minZ);
        BlockPos spawnArtemisiaPos = new BlockPos(minX + 4 + offsetRandom.nextInt(8), 0, minZ + 4 + offsetRandom.nextInt(8));
        for(int n = 0;n <= 8;n ++){
            int offsetX = offsetRandom.nextInt(0,3);
            int offsetY = offsetRandom.nextInt(0,3);
           // BlockPos spawnArtemisiaPos = new BlockPos(minX + 4 + offsetRandom.nextInt(8), 0, minZ + 4 + offsetRandom.nextInt(8));
            spawnArtemisiaSet.add(region.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, spawnArtemisiaPos.offset(offsetX - 1, 0, offsetY - 1)));
        }
        for(BlockPos pos : spawnArtemisiaSet) {
            var biome = region.getBiome(pos);
            if (canChuckSpawnArtemisia < 30 && biome.is(PlateauRegion.PLATEAU) && chunk.getBlockState(pos).isAir() && chunk.getBlockState(pos.above()).isAir() && chunk.getBlockState(pos.below()).is(BlockTags.DIRT)) {
                boolean isTall = random.at(pos).nextInt(100) < 20;
                if (isTall){
                    DoublePlantBlock.placeAt(region, PlateauMod.TLL_ARTEMISIA.get().defaultBlockState(), pos, 2);
                }else {
                    chunk.setBlockState(pos,PlateauMod.ARTEMISIA.get().defaultBlockState(), false);
                }
            }
        }
    }
}
