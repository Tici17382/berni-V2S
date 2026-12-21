package cl.bernimod;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HuevoItem extends Item {
    public HuevoItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level nivel, Player jugador, InteractionHand mano) {
        ItemStack pila = jugador.getItemInHand(mano);
        nivel.playSound(null, jugador.blockPosition(), SoundEvents.EGG_THROW, SoundSource.PLAYERS, 0.5f, 1f);
        if (!nivel.isClientSide()) {
            HuevoLanzado huevo = new HuevoLanzado(BerniMod.HUEVO_LANZADO, jugador, nivel);
            huevo.setItem(pila.copyWithCount(1));
            huevo.shootFromRotation(jugador, jugador.getXRot(), jugador.getYRot(), 0f, 1.2f, 1f);
            nivel.addFreshEntity(huevo);
        }
        pila.consume(1, jugador);
        return InteractionResultHolder.sidedSuccess(pila, nivel.isClientSide());
    }
}
