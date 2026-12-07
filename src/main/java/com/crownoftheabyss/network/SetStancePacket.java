package com.crownoftheabyss.network;

import com.crownoftheabyss.capability.DivinityCapability;
import com.crownoftheabyss.capability.DivinityData;
import com.crownoftheabyss.capability.Stance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** stance = -1 keeps the current stance. toggleMode flips Authority Mode. */
public class SetStancePacket {
    private final int stance;
    private final boolean toggleMode;
    public SetStancePacket(int stance, boolean toggleMode) { this.stance = stance; this.toggleMode = toggleMode; }
    public static void encode(SetStancePacket p, FriendlyByteBuf b) { b.writeVarInt(p.stance + 1); b.writeBoolean(p.toggleMode); }
    public static SetStancePacket decode(FriendlyByteBuf b) { return new SetStancePacket(b.readVarInt() - 1, b.readBoolean()); }

    public static void handle(SetStancePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sp = ctx.get().getSender();
            if (sp == null) return;
            DivinityData d = DivinityCapability.get(sp);
            if (p.stance >= 0 && p.stance < Stance.values().length) d.currentStance = Stance.values()[p.stance];
            if (p.toggleMode) d.authorityModeActive = !d.authorityModeActive;
            ModNetwork.sync(sp);
        });
        ctx.get().setPacketHandled(true);
    }
}
