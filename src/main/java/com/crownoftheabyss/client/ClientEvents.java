package com.crownoftheabyss.client;

import com.crownoftheabyss.CrownOfTheAbyss;
import com.crownoftheabyss.capability.DivinityCapability;
import com.crownoftheabyss.network.CastAuthorityPacket;
import com.crownoftheabyss.network.ModNetwork;
import com.crownoftheabyss.network.SetStancePacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    public static final KeyMapping WHEEL_KEY = new KeyMapping("key.crownoftheabyss.wheel",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.crownoftheabyss");

    @Mod.EventBusSubscriber(modid = CrownOfTheAbyss.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) { e.register(WHEEL_KEY); }
    }

    @Mod.EventBusSubscriber(modid = CrownOfTheAbyss.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        /** START phase runs before vanilla handles hotbar keys, so consuming the click blocks slot switching. */
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.START) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;

            // Tap V: toggle Authority Mode (replaced by the Sovereign Wheel in Step 3).
            if (WHEEL_KEY.consumeClick() && ClientWheelHook.onWheelKey()) {
                ModNetwork.CHANNEL.sendToServer(new SetStancePacket(-1, true));
            }
            if (!DivinityCapability.get(mc.player).authorityModeActive) return;
            for (int i = 0; i < 9; i++) {
                while (mc.options.keyHotbarSlots[i].consumeClick())
                    ModNetwork.CHANNEL.sendToServer(new CastAuthorityPacket(i));
            }
        }

        /** In Authority Mode, right-click casts slot 0 instead of using the held item. */
        @SubscribeEvent
        public static void interact(InputEvent.InteractionKeyMappingTriggered e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !e.isUseItem()) return;
            if (DivinityCapability.get(mc.player).authorityModeActive) {
                e.setCanceled(true);
                e.setSwingHand(false);
                ModNetwork.CHANNEL.sendToServer(new CastAuthorityPacket(0));
            }
        }
    }
}
