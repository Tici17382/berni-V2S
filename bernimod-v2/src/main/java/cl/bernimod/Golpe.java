package cl.bernimod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Daño fijo de BERNI: sin armadura 5 golpes, diamante 8, netherite 10. */
public final class Golpe {
    public static final ResourceKey<DamageType> TIPO =
            ResourceKey.create(Registries.DAMAGE_TYPE, BerniMod.id("golpe_berni"));

    public static void aplicar(Berni berni, LivingEntity victima) {
        float dano = 4f;
        for (ItemStack p : victima.getArmorSlots()) {
            if (p.is(Items.NETHERITE_HELMET) || p.is(Items.NETHERITE_CHESTPLATE)
                    || p.is(Items.NETHERITE_LEGGINGS) || p.is(Items.NETHERITE_BOOTS)) {
                dano -= 0.5f;
            } else if (p.is(Items.DIAMOND_HELMET) || p.is(Items.DIAMOND_CHESTPLATE)
                    || p.is(Items.DIAMOND_LEGGINGS) || p.is(Items.DIAMOND_BOOTS)) {
                dano -= 0.375f;
            } else if (!p.isEmpty()) {
                dano -= 0.2f;
            }
        }
        DamageSource fuente = new DamageSource(victima.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(TIPO), berni);
        if (victima.hurt(fuente, dano)) {
            victima.knockback(0.5, berni.getX() - victima.getX(), berni.getZ() - victima.getZ());
            victima.hurtMarked = true;
        }
    }
}
