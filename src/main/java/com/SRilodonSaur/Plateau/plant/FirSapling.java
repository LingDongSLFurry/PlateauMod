package com.SRilodonSaur.Plateau.plant;

import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class FirSapling extends SaplingBlock {
    public FirSapling() {
        super(new FirTreeGrower(), BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PLANT)
                        .noCollission()
                        .randomTicks()
                        .instabreak()
                        .sound(SoundType.GRASS)
                        .offsetType(OffsetType.XZ)
                );
    }
}
