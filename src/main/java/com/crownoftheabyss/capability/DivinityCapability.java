package com.crownoftheabyss.capability;

import com.crownoftheabyss.CrownOfTheAbyss;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DivinityCapability {
    public static final Capability<DivinityData> DIVINITY = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation ID = new ResourceLocation(CrownOfTheAbyss.MODID, "divinity");

    public static DivinityData get(Player p) {
        return p.getCapability(DIVINITY).orElseGet(DivinityData::new);
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final DivinityData data = new DivinityData();
        private final LazyOptional<DivinityData> opt = LazyOptional.of(() -> data);

        @NotNull @Override
        public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return DIVINITY.orEmpty(cap, opt);
        }
        @Override public CompoundTag serializeNBT() { return data.save(); }
        @Override public void deserializeNBT(CompoundTag nbt) { data.load(nbt); }
        public void invalidate() { opt.invalidate(); }
    }
}
