package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Derrota;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import cl.bernimod.Sofideb;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class BerniModClient implements ClientModInitializer {
    private static SoundInstance musica;
    private static int revisar;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BerniMod.BERNI, ctx -> new JugadorRenderer<>(ctx, "berni"));
        EntityRendererRegistry.register(BerniMod.SOFIDEB, ctx -> new JugadorRenderer<>(ctx, "sofideb"));
        EntityRendererRegistry.register(BerniMod.HUEVO_LANZADO, ThrownItemRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(AliadaRenderer.CAPA, AliadaRenderer::modelo);
        EntityRendererRegistry.register(BerniMod.ALIADA, AliadaRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(Derrota.TIPO, (aviso, contexto) ->
                contexto.client().execute(() -> contexto.client().setScreen(new PantallaDerrota())));
        ClientTickEvents.END_CLIENT_TICK.register(BerniModClient::musicaDeBatalla);
    }

    private static void musicaDeBatalla(Minecraft mc) {
        boolean cerca = false;
        if (mc.level != null && mc.player != null) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Sofideb s && s.isAlive() && s.enBatalla() && s.distanceTo(mc.player) < 48) cerca = true;
            }
        }
        if (cerca) {
            mc.getMusicManager().stopPlaying();
            // Si la pista termina, vuelve a empezar (con un margen para que cargue)
            if (--revisar <= 0 && (musica == null || !mc.getSoundManager().isActive(musica))) {
                musica = SimpleSoundInstance.forMusic(BerniMod.MUSICA);
                mc.getSoundManager().play(musica);
                revisar = 60;
            }
        } else if (musica != null) {
            mc.getSoundManager().stop(musica);
            musica = null;
            revisar = 0;
        }
    }
}
