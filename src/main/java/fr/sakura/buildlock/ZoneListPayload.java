package fr.sakura.buildlock;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ZoneListPayload(String data) implements CustomPacketPayload {
    public static final Type<ZoneListPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sakura_buildlock", "zone_list"));
    public static final StreamCodec<FriendlyByteBuf, ZoneListPayload> CODEC =
        StreamCodec.of((buf, p) -> buf.writeUtf(p.data), buf -> new ZoneListPayload(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
