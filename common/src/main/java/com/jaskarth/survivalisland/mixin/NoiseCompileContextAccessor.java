package com.jaskarth.survivalisland.mixin;

import com.jaskarth.survivalisland.world.util.SeedStealer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// CompileContext supplies derived random sources. Read the captured seed to preserve island placement.
@Mixin(targets = "net.minecraft.world.level.levelgen.RandomState$1")
public interface NoiseCompileContextAccessor extends SeedStealer {
    @Override
    @Accessor("val$seed")
    long survivalisland$getSeed();
}
