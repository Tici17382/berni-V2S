package cl.bernimod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public class BerniMod implements ModInitializer {
    public static final String ID = "bernimod";
    public static EntityType<Berni> BERNI;
    public static EntityType<Sofideb> SOFIDEB;
    public static EntityType<HuevoLanzado> HUEVO_LANZADO;
    public static Item HUEVO;
    public static EntityType<Aliada> ALIADA;
    public static SoundEvent MUSICA, DUDAS, AY, ADIOS;

    private static SoundEvent sonido(String nombre) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id(nombre),
                SoundEvent.createVariableRangeEvent(id(nombre)));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        HUEVO = Registry.register(BuiltInRegistries.ITEM, id("huevo_sorpresa"),
                new HuevoItem(new Item.Properties().stacksTo(16)));
        BERNI = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("berni"),
                EntityType.Builder.<Berni>of(Berni::new, MobCategory.MONSTER)
                        .sized(0.6f, 1.95f).fireImmune().clientTrackingRange(16).build("berni"));
        SOFIDEB = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("sofideb"),
                EntityType.Builder.<Sofideb>of(Sofideb::new, MobCategory.MONSTER)
                        .sized(0.6f, 1.95f).fireImmune().clientTrackingRange(16).build("sofideb"));
        HUEVO_LANZADO = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("huevo_lanzado"),
                EntityType.Builder.<HuevoLanzado>of(HuevoLanzado::new, MobCategory.MISC)
                        .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("huevo_lanzado"));
        ALIADA = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("aliada"),
                EntityType.Builder.<Aliada>of(Aliada::new, MobCategory.CREATURE)
                        .sized(0.6f, 1.95f).clientTrackingRange(16).build("aliada"));
        MUSICA = sonido("musica_sofideb");
        DUDAS = sonido("dudas");
        AY = sonido("ay");
        ADIOS = sonido("adios");
        FabricDefaultAttributeRegistry.register(ALIADA, Aliada.atributos());
        PayloadTypeRegistry.playS2C().register(Derrota.TIPO, Derrota.CODEC);

        // Todo daño de BERNI (golpe o estallido sónico) usa el daño fijo del mod
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victima, fuente, cantidad) -> {
            if (!(fuente.getEntity() instanceof Berni berni) || fuente.is(Golpe.TIPO)) return true;
            if (!(victima instanceof Player || victima instanceof Aliada)) return true;
            Golpe.aplicar(berni, victima);
            return false;
        });

        FabricDefaultAttributeRegistry.register(BERNI, Berni.atributos());
        FabricDefaultAttributeRegistry.register(SOFIDEB, Sofideb.atributos());

        ServerTickEvents.END_SERVER_TICK.register(Aventura::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Aventura.limpiar());
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            Sofideb.responder(sender, message.signedContent());
            return true;
        });

        // Comandos de prueba (requieren trucos activados)
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> dispatcher.register(
                Commands.literal("berni").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("saltar").executes(c -> {
                            Aventura.saltarPreparacion(c.getSource().getServer());
                            c.getSource().sendSuccess(() -> Component.literal("Preparación saltada"), false);
                            return 1;
                        }))
                        .then(Commands.literal("aparecer").executes(c -> {
                            Aventura.aparecerBerni(c.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("reiniciar").executes(c -> {
                            Escolta.reiniciar(c.getSource().getServer());
                            return 1;
                        }))
                        .then(Commands.literal("mansion").executes(c -> {
                            Aventura.irAMansion(c.getSource().getPlayerOrException());
                            return 1;
                        }))));
    }
}
