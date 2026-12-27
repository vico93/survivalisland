package com.jaskarth.survivalisland.world.density;

import com.jaskarth.survivalisland.SurvivalIsland;
import com.jaskarth.survivalisland.config.ConfigData;
import com.jaskarth.survivalisland.noise.IslandContinentalNoise;
import com.jaskarth.survivalisland.noise.OctaveNoise;
import com.jaskarth.survivalisland.world.util.SeedStealer;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public record IslandContinentalNoiseFunction() implements DensityFunction {
    public static final MapCodec<IslandContinentalNoiseFunction> UCODEC = MapCodec.unit(IslandContinentalNoiseFunction::new);

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        long seed = ((SeedStealer) context).survivalisland$getSeed();
        ConfigData config = SurvivalIsland.CONFIG;
        RandomSource random = new XoroshiroRandomSource(seed);
        PositionalRandomFactory positionalRandomFactory = random.forkPositional();
        OctaveNoise domainWarpNoise = config.domainWarpNoise.makeLive(positionalRandomFactory.fromHashOf("domain_warp_noise"));
        OctaveNoise rangeVariationNoise = config.rangeVariationNoise.makeLive(positionalRandomFactory.fromHashOf("range_variation_noise"));
        IslandContinentalNoise islandContinentalNoise = new IslandContinentalNoise(seed,
                config.islandSize, config.islandSeperation,
                config.continentalTargetRangeA.min(), config.continentalTargetRangeA.max(),
                config.continentalTargetRangeB.min(), config.continentalTargetRangeB.max(),
                config.islandUnderwaterFalloffDistanceMultiplier,
                domainWarpNoise, rangeVariationNoise
        );
        return new Sampler(islandContinentalNoise);
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    @Override
    public Interval range() {
        ConfigData config = SurvivalIsland.CONFIG;
        return Interval.of(
                Math.min(config.continentalTargetRangeA.min(), config.continentalTargetRangeB.min()),
                Math.max(config.continentalTargetRangeA.max(), config.continentalTargetRangeB.max())
        );
    }

    @Override
    public @Axes int domainAxes() {
        return AXIS_X | AXIS_Z;
    }

    @Override
    public MapCodec<IslandContinentalNoiseFunction> codec() {
        return UCODEC;
    }

    private record Sampler(IslandContinentalNoise noise) implements DensitySampler {
        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return (float) noise.compute(blockX, blockZ);
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            for (int x = 0; x < volume.sizeX(); x++) {
                int blockX = volume.blockX(x);
                for (int z = 0; z < volume.sizeZ(); z++) {
                    float value = sampleValue(context, blockX, 0, volume.blockZ(z));
                    outputBuffer.setRange(volume.indexUnchecked(x, 0, z), volume.sizeY(), value);
                }
            }
        }
    }
}
