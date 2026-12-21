package cl.bernimod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Aviso del servidor al cliente para mostrar la pantalla de derrota. */
public record Derrota() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<Derrota> TIPO = new CustomPacketPayload.Type<>(BerniMod.id("derrota"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Derrota> CODEC = StreamCodec.unit(new Derrota());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TIPO;
    }
}
