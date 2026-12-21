package cl.bernimod;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

import java.util.List;

public final class Fuegos {
    private static final int[] COLORES = {0xFF3333, 0xFFAA00, 0xFFEE33, 0x33DD55, 0x3399FF, 0xCC44FF, 0xFF66AA};

    public static void lanzar(ServerLevel mundo, BlockPos centro) {
        FireworkExplosion.Shape[] formas = FireworkExplosion.Shape.values();
        FireworkExplosion explosion = new FireworkExplosion(
                formas[mundo.random.nextInt(formas.length)],
                IntList.of(COLORES[mundo.random.nextInt(COLORES.length)], COLORES[mundo.random.nextInt(COLORES.length)]),
                IntList.of(), true, true);
        ItemStack cohete = new ItemStack(Items.FIREWORK_ROCKET);
        cohete.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(explosion)));
        // Muy arriba, para que las explosiones no dañen a nadie
        double x = centro.getX() + mundo.random.nextInt(31) - 15;
        double z = centro.getZ() + mundo.random.nextInt(31) - 15;
        mundo.addFreshEntity(new FireworkRocketEntity(mundo, x, centro.getY() + 24, z, cohete));
    }
}
