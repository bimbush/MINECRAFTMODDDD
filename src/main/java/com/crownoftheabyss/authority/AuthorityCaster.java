package com.crownoftheabyss.authority;

import com.crownoftheabyss.capability.DivinityCapability;
import com.crownoftheabyss.capability.DivinityData;
import com.crownoftheabyss.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Comparator;
import java.util.List;

public class AuthorityCaster {
    /** Unlocked authorities of the player's current stance, in stable order; index = hotbar slot. */
    public static List<ResourceLocation> slotted(DivinityData d) {
        return d.unlockedAuthorities.stream()
                .filter(id -> { AbstractAuthority a = ModAuthorities.get(id); return a != null && a.stance() == d.currentStance; })
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .toList();
    }

    public static void cast(ServerPlayer p, int slot) {
        DivinityData d = DivinityCapability.get(p);
        if (!d.authorityModeActive) return;
        List<ResourceLocation> slots = slotted(d);
        if (slot < 0 || slot >= slots.size()) return;
        ResourceLocation id = slots.get(slot);
        AbstractAuthority a = ModAuthorities.get(id);
        long now = p.level().getGameTime();
        if (d.cooldownEnds.getOrDefault(id, 0L) > now) return;

        a.cast(p, d);
        d.cooldownEnds.put(id, now + a.cooldownTicks());
        d.addStrain(a.strainCost());
        ComboRegistry.tryTrigger(p, d, id);
        d.lastCastAuthority = id;
        d.lastCastTimestamp = now;
        ModNetwork.sync(p);
    }
}
