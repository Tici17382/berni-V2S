package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Mansion {
    private static ServerLevel mundo;
    private static BlockPos o;

    private static void caja(int x1, int y1, int z1, int x2, int y2, int z2, Block bloque) {
        BlockState estado = bloque.defaultBlockState();
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++)
                    mundo.setBlock(o.offset(x, y, z), estado, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static void construir(ServerLevel nivel, BlockPos centro) {
        mundo = nivel;
        o = centro;
        // Terreno, jardín y camino
        caja(-28, -5, -23, 28, -1, 34, Blocks.DIRT);
        caja(-28, 0, -23, 28, 0, 34, Blocks.GRASS_BLOCK);
        caja(-28, 1, -23, 28, 18, 34, Blocks.AIR);
        caja(-2, 0, 17, 2, 0, 34, Blocks.SMOOTH_STONE);
        // Piscina y autos de oro (casi)
        caja(9, 0, 21, 23, 0, 31, Blocks.SMOOTH_QUARTZ);
        caja(10, 0, 22, 22, 0, 30, Blocks.WATER);
        caja(-20, 1, 23, -17, 1, 29, Blocks.GOLD_BLOCK);
        caja(-19, 2, 25, -18, 2, 27, Blocks.BLACK_STAINED_GLASS);
        // Casa
        caja(-22, 0, -17, 22, 0, 17, Blocks.POLISHED_BLACKSTONE);
        caja(-20, 0, -15, 20, 0, 15, Blocks.DARK_OAK_PLANKS);
        caja(-22, 1, -17, 22, 11, 17, Blocks.SMOOTH_QUARTZ);
        caja(-21, 1, -16, 21, 11, 16, Blocks.AIR);
        for (int x = -18; x <= 14; x += 8) {
            caja(x, 3, -17, x + 4, 8, -17, Blocks.LIGHT_BLUE_STAINED_GLASS);
            caja(x, 3, 17, x + 4, 8, 17, Blocks.LIGHT_BLUE_STAINED_GLASS);
        }
        for (int z = -12; z <= 8; z += 10) {
            caja(-22, 3, z, -22, 8, z + 4, Blocks.LIGHT_BLUE_STAINED_GLASS);
            caja(22, 3, z, 22, 8, z + 4, Blocks.LIGHT_BLUE_STAINED_GLASS);
        }
        // Puerta principal y columnas
        caja(-2, 1, 17, 2, 5, 17, Blocks.AIR);
        for (int x = -20; x <= 20; x += 8) caja(x, 1, 19, x, 11, 19, Blocks.QUARTZ_PILLAR);
        caja(-22, 12, -17, 22, 12, 20, Blocks.DEEPSLATE_TILES);
        caja(-18, 13, -13, 18, 13, 13, Blocks.DEEPSLATE_TILES);
        caja(-13, 14, -9, 13, 14, 9, Blocks.DEEPSLATE_TILES);
        // Interior de millonario
        caja(-2, 0, -12, 2, 0, 16, Blocks.RED_WOOL);
        caja(-21, 1, -16, -21, 2, 16, Blocks.BOOKSHELF);
        caja(21, 1, -16, 21, 2, 16, Blocks.BOOKSHELF);
        caja(-4, 1, -16, 4, 1, -14, Blocks.GOLD_BLOCK);
        caja(-1, 2, -16, 1, 4, -16, Blocks.GOLD_BLOCK);
        for (int x = -14; x <= 14; x += 14) {
            for (int z = -9; z <= 9; z += 9) {
                caja(x, 10, z, x, 11, z, Blocks.GOLD_BLOCK);
                caja(x, 9, z, x, 9, z, Blocks.SEA_LANTERN);
            }
        }
    }
}
