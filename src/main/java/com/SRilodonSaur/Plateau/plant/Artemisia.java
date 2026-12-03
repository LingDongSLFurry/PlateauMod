package com.SRilodonSaur.Plateau.plant;

import com.SRilodonSaur.Plateau.PlateauMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class Artemisia extends BushBlock implements BonemealableBlock {
    public Artemisia(){
        super(BlockBehaviour.Properties.copy(Blocks.GRASS).noCollission().noOcclusion().instabreak());
    }

    @Override
    protected boolean mayPlaceOn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos){
        return blockState.is(BlockTags.DIRT);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader levelReader,BlockPos blockPos,BlockState blockState,boolean isClient){
        return levelReader.getBlockState(blockPos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
        DoublePlantBlock.placeAt(serverLevel, PlateauMod.TLL_ARTEMISIA.get().defaultBlockState(), blockPos, 2);
        serverLevel.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH,blockPos,0);
    }
}
