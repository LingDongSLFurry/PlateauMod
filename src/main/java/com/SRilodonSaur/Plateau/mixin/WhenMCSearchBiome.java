package com.SRilodonSaur.Plateau.mixin;

import com.SRilodonSaur.Plateau.biome.PlateauRegion;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultiNoiseBiomeSource.class, priority = 900)
public abstract class WhenMCSearchBiome {
    @Shadow
    private Climate.ParameterList<Holder<Biome>> parameters() {
        throw new AssertionError();
    }
    @Inject(
            method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onGetNoiseBiome(int x, int y, int z, Climate.Sampler sampler,
                                 CallbackInfoReturnable<Holder<Biome>> cir) {
        var source = (MultiNoiseBiomeSource) (Object) this;
        if (!source.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) {
            return;
        }
        cir.setReturnValue(PlateauRegion.biomeFilter(x, y, z, sampler, parameters()));
    }
}
