package com.crownoftheabyss.network;

import com.crownoftheabyss.CrownOfTheAbyss;
import com.crownoftheabyss.capability.DivinityCapability;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CrownOfTheAbyss.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SyncDivinityPacket.class, SyncDivinityPacket::encode, SyncDivinityPacket::decode, SyncDivinityPacket::handle);
        CHANNEL.registerMessage(id++, CastAuthorityPacket.class, CastAuthorityPacket::encode, CastAuthorityPacket::decode, CastAuthorityPacket::handle);
        CHANNEL.registerMessage(id++, SetStancePacket.class, SetStancePacket::encode, SetStancePacket::decode, SetStancePacket::handle);
    }

    public static void sync(ServerPlayer p) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new SyncDivinityPacket(DivinityCapability.get(p)));
    }
}
