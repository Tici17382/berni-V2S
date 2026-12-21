package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

public final class Aventura {
    private static ServerBossEvent barra;
    private static int campanadas;
    private static int reloj;
    private static int fuegos;
    private static BlockPos lugarFuegos;

    public static void limpiar() {
        if (barra != null) barra.removeAllPlayers();
        barra = null;
        campanadas = 0;
        fuegos = 0;
        Escolta.limpiar();
    }

    public static void tick(MinecraftServer server) {
        List<ServerPlayer> jugadores = server.getPlayerList().getPlayers();
        if (jugadores.isEmpty()) return;
        ServerLevel mundo = server.overworld();
        Datos d = Datos.de(mundo);
        reloj++;

        if (!d.elegida) {
            double angulo = mundo.random.nextDouble() * Math.PI * 2;
            BlockPos inicio = mundo.getSharedSpawnPos();
            d.mx = inicio.getX() + (int) (Math.cos(angulo) * Config.DISTANCIA_MANSION);
            d.mz = inicio.getZ() + (int) (Math.sin(angulo) * Config.DISTANCIA_MANSION);
            d.elegida = true;
        }

        if (d.perdido) return;
        Escolta.tick(server, d, jugadores);

        d.tiempo++;
        d.setDirty();

        if (d.tiempo % Config.CADA_HUEVO == 0) {
            for (ServerPlayer p : jugadores) {
                ItemStack huevo = new ItemStack(BerniMod.HUEVO);
                if (!p.getInventory().add(huevo)) p.drop(huevo, false);
            }
        }

        campana(jugadores);
        fuegosArtificiales(mundo);

        if (d.tiempo < Config.PREPARACION) {
            int quedan = Config.PREPARACION - d.tiempo;
            if (barra == null) {
                barra = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.YELLOW,
                        BossEvent.BossBarOverlay.NOTCHED_10);
            }
            barra.setName(Component.literal("§e§l¡PREPÁRATE! §f" + reloj(quedan)));
            barra.setProgress(quedan / (float) Config.PREPARACION);
            jugadores.forEach(barra::addPlayer);
            return;
        }
        if (barra != null) {
            barra.removeAllPlayers();
            barra = null;
        }
        if (d.tiempo == Config.PREPARACION) {
            titulo(jugadores, "§c§l¡SE ACABÓ EL TIEMPO!");
        }

        boolean peleando = hayCombate(mundo);
        if (!peleando && mundo.getDifficulty() != Difficulty.PEACEFUL && --d.tiempoBerni <= 0) {
            d.tiempoBerni = Config.CADA_BERNI;
            List<ServerPlayer> validos = new ArrayList<>();
            for (ServerPlayer p : jugadores) {
                if (p.level().dimension() == Level.OVERWORLD && !p.isSpectator() && !p.isCreative()) validos.add(p);
            }
            if (!validos.isEmpty()) aparecerBerni(validos.get(mundo.random.nextInt(validos.size())));
        }

        for (ServerPlayer p : jugadores) indicador(p, d, peleando);
        mansion(mundo, d, jugadores);
    }

    private static void indicador(ServerPlayer p, Datos d, boolean peleando) {
        if (p.level().dimension() != Level.OVERWORLD || peleando) return;
        String texto = "§cBERNI en " + reloj(d.tiempoBerni);
        if (!d.derrotado) {
            double dx = d.mx - p.getX();
            double dz = d.mz - p.getZ();
            int distancia = (int) Math.sqrt(dx * dx + dz * dz);
            float objetivo = (float) (Mth.atan2(dz, dx) * 180 / Math.PI) - 90f;
            float giro = Mth.wrapDegrees(objetivo - p.getYRot());
            String[] flechas = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
            String flecha = flechas[Math.floorMod(Math.round(giro / 45f), 8)];
            texto += "  §7|  §6Mansión: " + distancia + " m " + flecha;
        }
        p.displayClientMessage(Component.literal(texto), true);
    }

    private static boolean hayCombate(ServerLevel mundo) {
        for (Sofideb s : mundo.getEntities(BerniMod.SOFIDEB, e -> e.isAlive())) {
            if (s.enCombate()) return true;
        }
        return false;
    }

    public static void aparecerBerni(ServerPlayer p) {
        ServerLevel mundo = p.serverLevel();
        if (hayCombate(mundo)) return;
        BlockPos sitio = null;
        for (int i = 0; i < 20 && sitio == null; i++) {
            double a = mundo.random.nextDouble() * Math.PI * 2;
            int x = Mth.floor(p.getX() + Math.cos(a) * 16);
            int z = Mth.floor(p.getZ() + Math.sin(a) * 16);
            for (int y = p.getBlockY() + 6; y >= p.getBlockY() - 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (mundo.getBlockState(pos.below()).isSolid()
                        && mundo.getBlockState(pos).isAir()
                        && mundo.getBlockState(pos.above()).isAir()) {
                    sitio = pos;
                    break;
                }
            }
        }
        if (sitio == null) sitio = p.blockPosition();

        Berni b = BerniMod.BERNI.create(mundo);
        if (b == null) return;
        b.moveTo(sitio.getX() + 0.5, sitio.getY(), sitio.getZ() + 0.5, mundo.random.nextFloat() * 360, 0);
        b.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(sitio), MobSpawnType.COMMAND, null);
        b.setPersistenceRequired();

        Datos d = Datos.de(mundo);
        d.bernis.add(b.getUUID());
        // Si aparece un cuarto, desaparece el segundo más antiguo
        while (d.bernis.size() > Config.MAX_BERNIS) d.bernis.remove(1);
        d.setDirty();

        mundo.addFreshEntity(b);
        b.increaseAngerAt(p, 40, false);
        campanadas = 3;
        reloj = 0;
    }

    private static void campana(List<ServerPlayer> jugadores) {
        if (campanadas > 0 && reloj % 20 == 0) {
            campanadas--;
            for (ServerPlayer p : jugadores) {
                p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2f, 1f);
            }
        }
    }

    private static void mansion(ServerLevel mundo, Datos d, List<ServerPlayer> jugadores) {
        if (d.derrotado || (d.construida && d.jefeCreado)) return;
        for (ServerPlayer p : jugadores) {
            if (p.level() != mundo) continue;
            double dx = d.mx - p.getX(), dz = d.mz - p.getZ();
            if (dx * dx + dz * dz > 96 * 96) continue;
            if (!d.construida) construir(mundo, d);
            if (!d.jefeCreado && mundo.getDifficulty() != Difficulty.PEACEFUL
                    && mundo.isPositionEntityTicking(new BlockPos(d.mx, d.my + 1, d.mz))) {
                Sofideb s = BerniMod.SOFIDEB.create(mundo);
                if (s == null) return;
                s.moveTo(d.mx + 0.5, d.my + 1, d.mz + 0.5, 0, 0);
                s.setCasa(new BlockPos(d.mx, d.my + 1, d.mz));
                mundo.addFreshEntity(s);
                d.jefeCreado = true;
                d.setDirty();
            }
            return;
        }
    }

    private static void construir(ServerLevel mundo, Datos d) {
        mundo.getChunk(d.mx >> 4, d.mz >> 4);
        int altura = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, d.mx, d.mz);
        d.my = Math.max(altura, mundo.getSeaLevel() + 1) - 1;
        Mansion.construir(mundo, new BlockPos(d.mx, d.my, d.mz));
        d.construida = true;
        d.setDirty();
    }

    public static void saltarPreparacion(MinecraftServer server) {
        Datos d = Datos.de(server.overworld());
        d.tiempo = Math.max(d.tiempo, Config.PREPARACION - 1);
        d.setDirty();
    }

    public static void irAMansion(ServerPlayer p) {
        ServerLevel mundo = p.server.overworld();
        Datos d = Datos.de(mundo);
        if (!d.elegida) return;
        if (!d.construida) construir(mundo, d);
        p.teleportTo(mundo, d.mx + 0.5, d.my + 1, d.mz + 30.5, 180, 0);
    }

    public static void victoria(ServerLevel mundo, BlockPos pos) {
        Datos d = Datos.de(mundo);
        d.derrotado = true;
        d.setDirty();
        lugarFuegos = pos;
        fuegos = 20 * 20;
        Escolta.comentar(mundo.getServer(), "¡Sugoi! ¡Le ganamos a la profe! ¡Sabía que podíamos! ♥");
        titulo(mundo.getServer().getPlayerList().getPlayers(), "§6§l¡HAS APROBADO MATEMÁTICA!");
    }

    private static void fuegosArtificiales(ServerLevel mundo) {
        if (fuegos <= 0) return;
        if (fuegos-- % 8 == 0) Fuegos.lanzar(mundo, lugarFuegos);
    }

    public static void titulo(List<ServerPlayer> jugadores, String texto) {
        for (ServerPlayer p : jugadores) {
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(texto)));
        }
    }

    private static String reloj(int ticks) {
        int s = Math.max(0, ticks) / 20;
        return String.format("%02d:%02d", s / 60, s % 60);
    }
}
