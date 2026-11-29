package com.lord.op_wow_mod_port;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

final class EnergyGeneration implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator generator, IChunkProvider provider) {
        if (!PortConfig.generateOre) return;
        int dim = world.provider.getDimension();
        boolean enabled = false;
        for (int d : PortConfig.dimensions) if (d == dim) { enabled = true; break; }
        if (!enabled) return;
        int max = Math.min(PortConfig.maxY, world.getHeight());
        if (max <= PortConfig.minY) return;
        IBlockState ore = Content.energyOre.getDefaultState();
        WorldGenMinable veins = new WorldGenMinable(ore, PortConfig.veinSize, state -> state != null && state.getBlock() == Blocks.STONE);
        for (int i = 0; i < PortConfig.attempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = PortConfig.minY + random.nextInt(max - PortConfig.minY);
            int z = chunkZ * 16 + random.nextInt(16);
            veins.generate(world, random, new BlockPos(x, y, z));
        }
    }
}
