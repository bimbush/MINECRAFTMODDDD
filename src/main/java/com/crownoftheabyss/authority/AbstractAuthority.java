package com.crownoftheabyss.authority;

import com.crownoftheabyss.capability.DivinityData;
import com.crownoftheabyss.capability.Stance;
import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractAuthority {
    private final Stance stance;
    private final int cooldownTicks;
    private final float strainCost;

    protected AbstractAuthority(Stance stance, int cooldownTicks, float strainCost) {
        this.stance = stance;
        this.cooldownTicks = cooldownTicks;
        this.strainCost = strainCost;
    }

    public Stance stance() { return stance; }
    public int cooldownTicks() { return cooldownTicks; }
    public float strainCost() { return strainCost; }

    /** Server-side cast. Path scaling (e.g. Sovereign 1.5x) is available via data.activePath. */
    public abstract void cast(ServerPlayer player, DivinityData data);

    /** Size multiplier for constructs/craters; Sovereign path gets 1.5x. */
    public static float scaleFor(DivinityData d) {
        return d.activePath == com.crownoftheabyss.capability.Path.SOVEREIGN ? 1.5f : 1.0f;
    }
}
