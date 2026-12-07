package com.crownoftheabyss.authority;

import com.crownoftheabyss.capability.DivinityData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Cataclysmic Resonance: two Authorities within COMBO_WINDOW ticks trigger a combo (order-insensitive). */
public class ComboRegistry {
    public static final int COMBO_WINDOW = 40;

    public record Combo(ResourceLocation a, ResourceLocation b, String name,
                        BiConsumer<ServerPlayer, DivinityData> effect) {
        boolean matches(ResourceLocation x, ResourceLocation y) {
            return (a.equals(x) && b.equals(y)) || (a.equals(y) && b.equals(x));
        }
    }

    private static final List<Combo> COMBOS = new ArrayList<>();

    public static void register(Combo c) { COMBOS.add(c); }

    public static boolean tryTrigger(ServerPlayer p, DivinityData d, ResourceLocation current) {
        if (d.lastCastAuthority == null) return false;
        if (p.level().getGameTime() - d.lastCastTimestamp > COMBO_WINDOW) return false;
        for (Combo c : COMBOS) {
            if (c.matches(d.lastCastAuthority, current)) {
                p.displayClientMessage(Component.literal("Cataclysmic Resonance: " + c.name()), true);
                c.effect().accept(p, d);
                return true;
            }
        }
        return false;
    }
}
