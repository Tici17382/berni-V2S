package cl.bernimod;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Todo lo que se guarda con el mundo. */
public class Datos extends SavedData {
    public int tiempo;
    public int tiempoBerni = Config.CADA_BERNI;
    public boolean elegida, construida, jefeCreado, derrotado;
    public int mx, my, mz;
    public boolean perdido;
    public UUID dueno, aliada;
    public CompoundTag aliadaNbt;
    public final List<UUID> bernis = new ArrayList<>();

    public static Datos de(ServerLevel mundo) {
        return mundo.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(Datos::new, Datos::cargar, null), "bernimod");
    }

    private static Datos cargar(CompoundTag t, HolderLookup.Provider registros) {
        Datos d = new Datos();
        d.tiempo = t.getInt("tiempo");
        d.tiempoBerni = t.getInt("tiempoBerni");
        d.elegida = t.getBoolean("elegida");
        d.construida = t.getBoolean("construida");
        d.jefeCreado = t.getBoolean("jefeCreado");
        d.derrotado = t.getBoolean("derrotado");
        d.mx = t.getInt("mx");
        d.my = t.getInt("my");
        d.mz = t.getInt("mz");
        d.perdido = t.getBoolean("perdido");
        if (t.hasUUID("dueno")) d.dueno = t.getUUID("dueno");
        if (t.hasUUID("aliada")) d.aliada = t.getUUID("aliada");
        if (t.contains("aliadaNbt")) d.aliadaNbt = t.getCompound("aliadaNbt");
        ListTag lista = t.getList("bernis", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) d.bernis.add(lista.getCompound(i).getUUID("id"));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider registros) {
        t.putInt("tiempo", tiempo);
        t.putInt("tiempoBerni", tiempoBerni);
        t.putBoolean("elegida", elegida);
        t.putBoolean("construida", construida);
        t.putBoolean("jefeCreado", jefeCreado);
        t.putBoolean("derrotado", derrotado);
        t.putInt("mx", mx);
        t.putInt("my", my);
        t.putInt("mz", mz);
        t.putBoolean("perdido", perdido);
        if (dueno != null) t.putUUID("dueno", dueno);
        if (aliada != null) t.putUUID("aliada", aliada);
        if (aliadaNbt != null) t.put("aliadaNbt", aliadaNbt);
        ListTag lista = new ListTag();
        for (UUID u : bernis) {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", u);
            lista.add(c);
        }
        t.put("bernis", lista);
        return t;
    }
}
