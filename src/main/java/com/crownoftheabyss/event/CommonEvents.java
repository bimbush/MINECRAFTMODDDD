package com.crownoftheabyss.event;

import com.crownoftheabyss.CrownOfTheAbyss;
import com.crownoftheabyss.authority.ModAuthorities;
import com.crownoftheabyss.capability.*;
import com.crownoftheabyss.network.ModNetwork;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class CommonEvents {
    @Mod.EventBusSubscriber(modid = CrownOfTheAbyss.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void caps(RegisterCapabilitiesEvent e) { e.register(DivinityData.class); }
    }

    @Mod.EventBusSubscriber(modid = CrownOfTheAbyss.MODID)
    public static class ForgeBus {
        @SubscribeEvent
        public static void attach(AttachCapabilitiesEvent<Entity> e) {
            if (e.getObject() instanceof Player)
                e.addCapability(DivinityCapability.ID, new DivinityCapability.Provider());
        }

        @SubscribeEvent
        public static void clone(PlayerEvent.Clone e) {
            e.getOriginal().reviveCaps();
            DivinityCapability.get(e.getEntity()).copyFrom(DivinityCapability.get(e.getOriginal()));
            e.getOriginal().invalidateCaps();
        }

        @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { sync(e.getEntity()); }
        @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { sync(e.getEntity()); }
        @SubscribeEvent public static void dim(PlayerEvent.PlayerChangedDimensionEvent e) { sync(e.getEntity()); }

        private static void sync(Player p) { if (p instanceof ServerPlayer sp) ModNetwork.sync(sp); }

        @SubscribeEvent
        public static void tick(TickEvent.PlayerTickEvent e) {
            if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp)) return;
            DivinityData d = DivinityCapability.get(sp);
            if (d.realityStrain > 0f && d.realityStrain < 100f) d.addStrain(-0.01f);
            if (sp.tickCount % 10 == 0) ModNetwork.sync(sp);
        }

        /** Test/admin commands: /abyss unlock <id|all>, /abyss path <path>, /abyss strain <0-100>, /abyss mode */
        @SubscribeEvent
        public static void commands(RegisterCommandsEvent e) {
            e.getDispatcher().register(Commands.literal("abyss").requires(s -> s.hasPermission(2))
                .then(Commands.literal("unlock").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    DivinityData d = DivinityCapability.get(p);
                    String arg = StringArgumentType.getString(c, "id");
                    if (arg.equals("all")) ModAuthorities.REGISTRY.get().getKeys().forEach(d.unlockedAuthorities::add);
                    else d.unlockedAuthorities.add(new ResourceLocation(CrownOfTheAbyss.MODID, arg));
                    ModNetwork.sync(p);
                    return 1;
                })))
                .then(Commands.literal("path").then(Commands.argument("p", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    DivinityCapability.get(p).activePath = Path.valueOf(StringArgumentType.getString(c, "p").toUpperCase());
                    ModNetwork.sync(p);
                    return 1;
                })))
                .then(Commands.literal("strain").then(Commands.argument("v", FloatArgumentType.floatArg(0, 100)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    DivinityCapability.get(p).realityStrain = FloatArgumentType.getFloat(c, "v");
                    ModNetwork.sync(p);
                    return 1;
                })))
                .then(Commands.literal("mode").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    DivinityData d = DivinityCapability.get(p);
                    d.authorityModeActive = !d.authorityModeActive;
                    ModNetwork.sync(p);
                    return 1;
                })));
        }
    }
}
