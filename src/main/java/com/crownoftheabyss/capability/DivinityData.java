package com.crownoftheabyss.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class DivinityData {
    public int divinityLevel = 0;
    public float realityStrain = 0f;
    public Path activePath = Path.NONE;
    public final Set<ResourceLocation> unlockedAuthorities = new LinkedHashSet<>();
    public boolean authorityModeActive = false;
    public Stance currentStance = Stance.CREATION;
    public ResourceLocation lastCastAuthority = null;
    public long lastCastTimestamp = 0L;
    /** authority id -> game time at which it is ready again. */
    public final Map<ResourceLocation, Long> cooldownEnds = new HashMap<>();

    public void addStrain(float amount) {
        realityStrain = Math.max(0f, Math.min(100f, realityStrain + amount));
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("level", divinityLevel);
        t.putFloat("strain", realityStrain);
        t.putString("path", activePath.name());
        t.putBoolean("mode", authorityModeActive);
        t.putString("stance", currentStance.name());
        t.putLong("lastTs", lastCastTimestamp);
        if (lastCastAuthority != null) t.putString("last", lastCastAuthority.toString());
        ListTag list = new ListTag();
        for (ResourceLocation id : unlockedAuthorities) list.add(StringTag.valueOf(id.toString()));
        t.put("unlocked", list);
        CompoundTag cd = new CompoundTag();
        cooldownEnds.forEach((k, v) -> cd.putLong(k.toString(), v));
        t.put("cooldowns", cd);
        return t;
    }

    public void load(CompoundTag t) {
        divinityLevel = t.getInt("level");
        realityStrain = t.getFloat("strain");
        try { activePath = Path.valueOf(t.getString("path")); } catch (IllegalArgumentException e) { activePath = Path.NONE; }
        try { currentStance = Stance.valueOf(t.getString("stance")); } catch (IllegalArgumentException e) { currentStance = Stance.CREATION; }
        authorityModeActive = t.getBoolean("mode");
        lastCastTimestamp = t.getLong("lastTs");
        lastCastAuthority = t.contains("last") ? ResourceLocation.tryParse(t.getString("last")) : null;
        unlockedAuthorities.clear();
        for (Tag s : t.getList("unlocked", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(s.getAsString());
            if (id != null) unlockedAuthorities.add(id);
        }
        cooldownEnds.clear();
        CompoundTag cd = t.getCompound("cooldowns");
        for (String k : cd.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(k);
            if (id != null) cooldownEnds.put(id, cd.getLong(k));
        }
    }

    public void copyFrom(DivinityData o) { load(o.save()); }
}
