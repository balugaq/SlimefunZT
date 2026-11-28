package cn.zimzaza4.slimefunzt.World;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.annotation.Nonnull;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jetbrains.annotations.NotNull;

public class VoidWorld extends ChunkGenerator {
    private static final int CHUNK_SIZE = 16;

    private SimplexOctaveGenerator noise;
    private SimplexOctaveGenerator fognoise;
    public SimplexOctaveGenerator biomenoise;
    private SimplexOctaveGenerator landnoise;
    private SimplexOctaveGenerator webnoise;
    /*
    @Override
    public ChunkData generateChunkData(World world, Random random, int x, int z, BiomeGrid biome) {
        ChunkData data = createChunkData(world);
        data.setRegion(0, 255,0, 16,256, 16, Material.BEDROCK);

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                biome.setBiome(i, j, Biome.THE_VOID);
            }
        }
        if (noise==null){

            noise = new SimplexOctaveGenerator(world.getSeed(), 6);
            noise.setScale(0.005D);

        }
        if (fognoise==null) {
            fognoise = new SimplexOctaveGenerator(world.getSeed() + 193873, 1);
            fognoise.setScale(0.02D);

        }
        if (landnoise==null) {
            landnoise = new SimplexOctaveGenerator(world.getSeed()+19283737, 6);
            landnoise.setScale(0.005D);

        }
        if (webnoise==null) {
            webnoise = new SimplexOctaveGenerator(world.getSeed(), 1);
            webnoise.setScale(0.2D);
        }

        if (biomenoise==null){
            biomenoise = new SimplexOctaveGenerator(world.getSeed()+6, 1);
            biomenoise.setScale(0.005D);

        }




        for (int x1 = 0; x1 < 16; x1++) {

            for (int z1 = 0; z1 < 16; z1++){

                int realX = x * 16 + x1;
                int realZ = z * 16 + z1;
                if ((int)(biomenoise.noise(realX, realZ, 1.5D, 0.9D))<-0.5) {

                    double noiseValue = noise.noise(realX, realZ, 1.5D, 0.5D);

                    int height = (int) (noiseValue * 40 + 100);

                    if (height < 76) {

                        for (int y = 70; y > height - 6; y--) {


                            data.setBlock(x1, y, z1, Material.BLACKSTONE);
                        }

                        int Fh = 9 - height / 8;

                        for (int y = 71; y < Fh + 71; y++) {
                            data.setBlock(x1, y, z1, Material.DEAD_BRAIN_CORAL_BLOCK);
                        }
                        data.setBlock(x1, Fh + 70, z1, Material.STONE);

                    }
                }else {
                    double noiseValue = noise.noise(realX, realZ, 1.5D, 0.5D);

                    int height = (int) (noiseValue * 40 + 100);

                    if (height < 80) {

                        for (int y = 70; y > height - 10; y--) {


                            data.setBlock(x1, y, z1, Material.OBSIDIAN);
                        }

                        int Fh = 9 - height / 8;

                        for (int y = 71; y < Fh + 71; y++) {
                            data.setBlock(x1, y, z1, Material.OBSIDIAN);
                        }
                        data.setBlock(x1, Fh + 70, z1, Material.CRYING_OBSIDIAN);
                    }
                }
                double noiseValue2 = landnoise.noise(realX, realZ ,1.5D, 0.5D);
                int heig = (int) (noiseValue2 * 40 + 100);
                if (heig<75) {
                int Fh = 9-heig/8;
                    for (int y =170; y > heig+95 ; y--) {
                        data.setBlock(x1, y, z1, Material.STONE);
                    }
                    for (int y = 171; y< Fh+171;y++) {
                        data.setBlock(x1, y, z1, Material.DIRT);
                    }
                    data.setBlock(x1, Fh+170, z1,Material.GRASS_BLOCK);


                }

                double noiseV = fognoise.noise(realX, realZ, 1D, 0.5D);

                int fogr = (int) (noiseV * 40D + 100D);
                if (fogr > 120){

                    data.setBlock(x1, 151, z1, Material.GRAY_STAINED_GLASS);
                }

                double noiseweb = webnoise.noise(realX, realZ, 3D, 0.5D);
                if (noiseweb*40 >20){
                    data.setBlock(x1, 230, z1, Material.WHITE_STAINED_GLASS);
                }

            }
        }

        return data;
    }
    */
    
    // 区块生成必须走 ChunkData 缓冲区；FAWE EditSession 在主线程同步生成阶段会卡死启动（选出生点时阻塞数十万次 setBlock）
    @Override
    public @NotNull ChunkData generateChunkData(@NotNull World world, @NotNull Random random, int chunkX, int chunkZ, @NotNull BiomeGrid biome) {
        ChunkData data = createChunkData(world);

        initializeNoiseGenerators(world);

        int startX = chunkX * CHUNK_SIZE;
        int startZ = chunkZ * CHUNK_SIZE;

        for (int x = 0; x < CHUNK_SIZE; x++) {
            for (int z = 0; z < CHUNK_SIZE; z++) {
                int realX = startX + x;
                int realZ = startZ + z;

                boolean isBlackstoneBiome = biomenoise.noise(realX, realZ, 1.5D, 0.9D) < -0.5;

                double noiseValue = noise.noise(realX, realZ, 1.5D, 0.5D);
                int height = (int) (noiseValue * 40 + 100);
                int fh = 9 - height / 8;

                if (isBlackstoneBiome && height < 76) {
                    // 黑石地形
                    for (int y = 70; y > height - 6; y--) {
                        data.setBlock(x, y, z, Material.BLACKSTONE);
                    }
                    for (int y = 71; y < fh + 71; y++) {
                        data.setBlock(x, y, z, Material.DEAD_BRAIN_CORAL_BLOCK);
                    }
                    data.setBlock(x, fh + 70, z, Material.STONE);
                } else if (!isBlackstoneBiome && height < 80) {
                    // 黑曜石地形
                    for (int y = 70; y > height - 10; y--) {
                        data.setBlock(x, y, z, Material.OBSIDIAN);
                    }
                    for (int y = 71; y < fh + 71; y++) {
                        data.setBlock(x, y, z, Material.OBSIDIAN);
                    }
                    data.setBlock(x, fh + 70, z, Material.CRYING_OBSIDIAN);
                }

                // 浮空陆地
                double landNoiseValue = landnoise.noise(realX, realZ, 1.5D, 0.5D);
                int landHeight = (int) (landNoiseValue * 40 + 100);
                int landFh = 9 - landHeight / 8;
                if (landHeight < 75) {
                    for (int y = 170; y > landHeight + 95; y--) {
                        data.setBlock(x, y, z, Material.STONE);
                    }
                    for (int y = 171; y < landFh + 171; y++) {
                        data.setBlock(x, y, z, Material.DIRT);
                    }
                    data.setBlock(x, landFh + 170, z, Material.GRASS_BLOCK);
                }

                // 玻璃装饰
                double fogValue = fognoise.noise(realX, realZ, 1D, 0.5D);
                if (fogValue * 40 + 100 > 120) {
                    data.setBlock(x, 151, z, Material.GRAY_STAINED_GLASS);
                }
                double webValue = webnoise.noise(realX, realZ, 3D, 0.5D);
                if (webValue * 40 > 20) {
                    data.setBlock(x, 230, z, Material.WHITE_STAINED_GLASS);
                }

                biome.setBiome(x, z, org.bukkit.block.Biome.THE_VOID);
            }
        }

        return data;
    }
    
    private void initializeNoiseGenerators(World world) {
        if (noise == null) {
            noise = new SimplexOctaveGenerator(world.getSeed(), 6);
            noise.setScale(0.005D);
        }
        if (fognoise == null) {
            fognoise = new SimplexOctaveGenerator(world.getSeed() + 193873, 1);
            fognoise.setScale(0.02D);
        }
        if (landnoise == null) {
            landnoise = new SimplexOctaveGenerator(world.getSeed() + 19283737, 6);
            landnoise.setScale(0.005D);
        }
        if (webnoise == null) {
            webnoise = new SimplexOctaveGenerator(world.getSeed(), 1);
            webnoise.setScale(0.2D);
        }
        if (biomenoise == null) {
            biomenoise = new SimplexOctaveGenerator(world.getSeed() + 6, 1);
            biomenoise.setScale(0.005D);
        }
    }
    
    @Override
    public List<BlockPopulator> getDefaultPopulators(@Nonnull World world){
        return Collections.singletonList(new VoidPopulator());
    }

}
