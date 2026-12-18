package net.replaceitem.mazeworld.mixin;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGenerators;
import net.replaceitem.mazeworld.worldgen.LegacyMazeChunkGenerator;
import net.replaceitem.mazeworld.MazeWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Deprecated()
@Mixin(ChunkGenerators.class)
public class ChunkGeneratorsMixin {
    @Inject(method = "bootstrap", at = @At("RETURN"))
    private static void registerMazeGenerator(WritableRegistry<MapCodec<? extends ChunkGenerator>> registry, CallbackInfo ci) {
        Registry.register(registry, MazeWorld.id("maze_world"), LegacyMazeChunkGenerator.CODEC);
    }
}
