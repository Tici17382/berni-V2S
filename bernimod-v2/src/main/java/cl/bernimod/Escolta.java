package cl.bernimod;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.UUID;

/** Mantiene a la única aliada junto al primer jugador. */
public final class Escolta {
    private static int sinEncontrar;

    public static void limpiar() {
        sinEncontrar = 0;
    }

    private static Aliada buscar(MinecraftServer server, UUID id) {
        if (id == null) return null;
        for (ServerLevel mundo : server.getAllLevels()) {
            if (mundo.getEntity(id) instanceof Aliada a && a.isAlive()) return a;
        }
        return null;
    }

    public static void tick(MinecraftServer server, Datos d, List<ServerPlayer> jugadores) {
        if (d.dueno == null) {
            d.dueno = jugadores.get(0).getUUID();
            d.setDirty();
        }
        ServerPlayer dueno = server.getPlayerList().getPlayer(d.dueno);
        if (dueno == null || !dueno.isAlive() || dueno.isSpectator()) return;

        Aliada a = buscar(server, d.aliada);
        if (a != null && a.level() == dueno.level()) {
            sinEncontrar = 0;
            if (a.distanceToSqr(dueno) > 20 * 20 && dueno.onGround()) {
                a.getNavigation().stop();
                a.teleportTo(dueno.getX(), dueno.getY(), dueno.getZ());
            }
            guardar(a, d);
        } else if (d.aliada == null || a != null || ++sinEncontrar > 40) {
            // Primera vez, cambio de dimensión o quedó en una zona sin cargar
            if (a != null) {
                guardar(a, d);
                a.discard();
            }
            crear(dueno, d);
            sinEncontrar = 0;
        }
    }

    private static void guardar(Aliada a, Datos d) {
        d.aliadaNbt = a.saveWithoutId(new CompoundTag());
        d.setDirty();
    }

    private static void crear(ServerPlayer dueno, Datos d) {
        ServerLevel mundo = dueno.serverLevel();
        Aliada a = BerniMod.ALIADA.create(mundo);
        if (a == null) return;
        if (d.aliadaNbt != null) a.load(d.aliadaNbt.copy());
        a.setUUID(UUID.randomUUID());
        a.moveTo(dueno.getX(), dueno.getY(), dueno.getZ(), dueno.getYRot(), 0);
        a.setCustomName(Component.literal(Config.NOMBRE_ALIADA));
        a.setCustomNameVisible(true);
        d.aliada = a.getUUID();
        d.setDirty();
        mundo.addFreshEntity(a);
    }

    public static void comentar(MinecraftServer server, String texto) {
        Aliada a = buscar(server, Datos.de(server.overworld()).aliada);
        if (a != null) a.decir(texto);
    }

    public static void derrota(ServerLevel mundo) {
        Datos d = Datos.de(mundo);
        if (d.perdido) return;
        d.perdido = true;
        d.setDirty();
        Aventura.limpiar();
        for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
            p.sendSystemMessage(Component.literal("§c§lPerdimos a nuestra aliada."));
            p.setGameMode(GameType.SPECTATOR);
            ServerPlayNetworking.send(p, new Derrota());
        }
    }

    public static void reiniciar(MinecraftServer server) {
        Datos d = Datos.de(server.overworld());
        d.perdido = false;
        d.aliada = null;
        d.aliadaNbt = null;
        d.bernis.clear();
        d.tiempoBerni = Config.CADA_BERNI;
        d.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) p.setGameMode(GameType.SURVIVAL);
    }
}
