package com.SRilodonSaur.Plateau.block;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FirLeaves extends LeavesBlock {
    public FirLeaves(){
        super(Properties.copy(Blocks.OAK_LEAVES));
    }
}
