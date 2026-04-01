package dev.keyless.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

/**
 * Completely empty (void) chunk generator.
 * Does not require VoidGen or any additional plugins.
 * Compatible from 1.8 up to 1.21+.
 */
public class VoidGenerator extends ChunkGenerator {

    @Override
    @SuppressWarnings("deprecation")
    public ChunkData generateChunkData(World world, Random random, int chunkX, int chunkZ,
                                       BiomeGrid biome) {
        // Return an empty chunk data to ensure zero blocks are generated.
        return createChunkData(world);
    }

    @Override
    public boolean canSpawn(World world, int x, int z) {
        // Always allow spawning in the void world.
        return true;
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        // Default spawn location at y=64 in the center of the void.
        return new Location(world, 0.5, 64.0, 0.5);
    }
}