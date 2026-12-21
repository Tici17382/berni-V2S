package cl.bernimod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Premios {
    private record Enc(ResourceKey<Enchantment> clave, int nivel) {}
    private record Premio(Item item, int cantidad, List<Enc> encantamientos) {}
    private static final List<Premio> LISTA = new ArrayList<>();

    private static Enc e(ResourceKey<Enchantment> k, int n) {
        return new Enc(k, n);
    }

    private static void p(Item item, int cantidad, Enc... encs) {
        LISTA.add(new Premio(item, cantidad, List.of(encs)));
    }

    static {
        Enc irr = e(Enchantments.UNBREAKING, 3), rep = e(Enchantments.MENDING, 1),
                prot = e(Enchantments.PROTECTION, 4), filo = e(Enchantments.SHARPNESS, 5),
                efi = e(Enchantments.EFFICIENCY, 5), fort = e(Enchantments.FORTUNE, 3),
                saq = e(Enchantments.LOOTING, 3), fuego = e(Enchantments.FIRE_ASPECT, 2),
                empuje = e(Enchantments.KNOCKBACK, 2);

        p(Items.TOTEM_OF_UNDYING, 1);
        p(Items.ENCHANTED_GOLDEN_APPLE, 4);
        p(Items.GOLDEN_APPLE, 16);
        p(Items.NETHERITE_SWORD, 1, filo, irr, rep, saq, fuego, empuje, e(Enchantments.SWEEPING_EDGE, 3));
        p(Items.DIAMOND_SWORD, 1, filo, irr, rep, saq, fuego, empuje);
        p(Items.NETHERITE_AXE, 1, filo, efi, irr, rep, fort);
        p(Items.DIAMOND_AXE, 1, filo, efi, irr, rep, fort);
        p(Items.NETHERITE_PICKAXE, 1, efi, fort, irr, rep);
        p(Items.DIAMOND_PICKAXE, 1, efi, e(Enchantments.SILK_TOUCH, 1), irr, rep);
        p(Items.BOW, 1, e(Enchantments.POWER, 5), rep, e(Enchantments.FLAME, 1), irr, e(Enchantments.PUNCH, 2));
        p(Items.ARROW, 64);

        Enc[] casco = {prot, e(Enchantments.RESPIRATION, 3), e(Enchantments.AQUA_AFFINITY, 1), irr, rep};
        Enc[] pecho = {prot, e(Enchantments.THORNS, 3), irr, rep};
        Enc[] piernas = {prot, e(Enchantments.SWIFT_SNEAK, 3), irr, rep};
        Enc[] botas = {prot, e(Enchantments.FEATHER_FALLING, 4), e(Enchantments.DEPTH_STRIDER, 3),
                e(Enchantments.SOUL_SPEED, 3), irr, rep};
        p(Items.NETHERITE_HELMET, 1, casco);
        p(Items.NETHERITE_CHESTPLATE, 1, pecho);
        p(Items.NETHERITE_LEGGINGS, 1, piernas);
        p(Items.NETHERITE_BOOTS, 1, botas);
        p(Items.DIAMOND_HELMET, 1, casco);
        p(Items.DIAMOND_CHESTPLATE, 1, pecho);
        p(Items.DIAMOND_LEGGINGS, 1, piernas);
        p(Items.DIAMOND_BOOTS, 1, botas);
        p(Items.NAUTILUS_SHELL, 1);
        p(Items.AXOLOTL_SPAWN_EGG, 1);
        p(Items.IRON_BLOCK, 3);
        p(Items.DIAMOND_BLOCK, 3);
    }

    public static ItemStack sortear(ServerLevel mundo) {
        Premio premio = LISTA.get(mundo.random.nextInt(LISTA.size()));
        ItemStack pila = new ItemStack(premio.item(), premio.cantidad());
        if (!premio.encantamientos().isEmpty()) {
            List<Enc> mezcla = new ArrayList<>(premio.encantamientos());
            Collections.shuffle(mezcla, new Random(mundo.random.nextLong()));
            int cuantos = 1 + mundo.random.nextInt(mezcla.size());
            var registro = mundo.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            for (Enc enc : mezcla.subList(0, cuantos)) {
                pila.enchant(registro.getOrThrow(enc.clave()), enc.nivel());
            }
        }
        return pila;
    }
}
