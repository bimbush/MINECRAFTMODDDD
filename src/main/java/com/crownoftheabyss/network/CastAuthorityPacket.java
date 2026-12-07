package com.crownoftheabyss.network;

import com.crownoftheabyss.authority.AuthorityCaster;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CastAuthorityPacket {
    private final int slot;
    public CastAuthorityPacket(int slot) { this.slot = slot; }
    public static void encode(CastAuthorityPacket p, FriendlyByteBuf b) { b.writeVarInt(p.slot); }
    public static CastAuthorityPacket decode(FriendlyByteBuf b) { return new CastAuthorityPacket(b.readVarInt()); }

    public static void handle(CastAuthorityPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sp = ctx.get().getSender();
            if (sp != null) AuthorityCaster.cast(sp, p.slot);
        });
        ctx.get().setPacketHandled(true);
    }
}
