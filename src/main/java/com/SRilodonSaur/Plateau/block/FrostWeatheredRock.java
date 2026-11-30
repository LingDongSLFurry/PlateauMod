package com.SRilodonSaur.Plateau.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Scanner;

public class FrostWeatheredRock extends Block {
    public static final BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.5F,4.0F)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops();
    Scanner scanner = new Scanner(System.in);
    public FrostWeatheredRock() {
        super(properties);
    }
}
