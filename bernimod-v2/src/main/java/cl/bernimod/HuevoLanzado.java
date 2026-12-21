package cl.bernimod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class HuevoLanzado extends ThrowableItemProjectile {
    public HuevoLanzado(EntityType<? extends HuevoLanzado> tipo, Level nivel) {
        super(tipo, nivel);
    }

    public HuevoLanzado(EntityType<? extends HuevoLanzado> tipo, LivingEntity dueno, Level nivel) {
        super(tipo, dueno, nivel);
    }

    @Override
    protected Item getDefaultItem() {
        return BerniMod.HUEVO;
    }

    @Override
    protected void onHit(HitResult golpe) {
        super.onHit(golpe);
        if (level() instanceof ServerLevel mundo) {
            mundo.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY(), getZ(), 20, 0.2, 0.2, 0.2, 0.2);
            ItemEntity premio = new ItemEntity(mundo, getX(), getY() + 0.3, getZ(), Premios.sortear(mundo));
            mundo.addFreshEntity(premio);
            discard();
        }
    }
}
