package com.crownoftheabyss.authority;

import com.crownoftheabyss.CrownOfTheAbyss;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;

import java.util.function.Supplier;

public class ModAuthorities {
    public static final DeferredRegister<AbstractAuthority> AUTHORITIES =
            DeferredRegister.create(new ResourceLocation(CrownOfTheAbyss.MODID, "authority"), CrownOfTheAbyss.MODID);

    public static final Supplier<IForgeRegistry<AbstractAuthority>> REGISTRY =
            AUTHORITIES.makeRegistry(() -> new RegistryBuilder<AbstractAuthority>());

    public static AbstractAuthority get(ResourceLocation id) { return REGISTRY.get().getValue(id); }
}
