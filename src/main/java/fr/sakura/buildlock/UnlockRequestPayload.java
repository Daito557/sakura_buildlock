package fr.sakura.buildlock;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record UnlockRequestPayload(String zoneName) implements CustomPacketPayload {
    public static final Type<UnlockRequestPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sakura_buildlock", "unlock_request"));
    public static final StreamCodec<FriendlyByteBuf, UnlockRequestPayload> CODEC =
        StreamCodec.of((buf, p) -> buf.writeUtf(p.zoneName), buf -> new UnlockRequestPayload(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
