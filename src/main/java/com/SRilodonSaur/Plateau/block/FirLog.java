package com.SRilodonSaur.Plateau.block;

import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FirLog extends RotatedPillarBlock {
    public FirLog() {
        super(BlockBehaviour.Properties.of()
                .sound(SoundType.WOOD)
                .strength(2.0f)
                .ignitedByLava()
        );
    }
}
