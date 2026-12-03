package com.SRilodonSaur.Plateau.plant;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class TallArtemisia extends DoublePlantBlock {
    public TallArtemisia() {
        super(BlockBehaviour.Properties.copy(Blocks.TALL_GRASS));
    }
}
