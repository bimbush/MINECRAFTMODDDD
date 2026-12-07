package com.crownoftheabyss.network;

import com.crownoftheabyss.capability.DivinityCapability;
import com.crownoftheabyss.capability.DivinityData;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncDivinityPacket {
    private final CompoundTag tag;
    public SyncDivinityPacket(DivinityData d) { this.tag = d.save(); }
    private SyncDivinityPacket(CompoundTag t) { this.tag = t; }

    public static void encode(SyncDivinityPacket p, FriendlyByteBuf b) { b.writeNbt(p.tag); }
    public static SyncDivinityPacket decode(FriendlyByteBuf b) { return new SyncDivinityPacket(b.readNbt()); }

    public static void handle(SyncDivinityPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            if (Minecraft.getInstance().player != null)
                DivinityCapability.get(Minecraft.getInstance().player).load(p.tag);
        }));
        ctx.get().setPacketHandled(true);
    }
}
