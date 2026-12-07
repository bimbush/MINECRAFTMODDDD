package com.crownoftheabyss;

import com.crownoftheabyss.authority.ModAuthorities;
import com.crownoftheabyss.network.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CrownOfTheAbyss.MODID)
public class CrownOfTheAbyss {
    public static final String MODID = "crownoftheabyss";

    public CrownOfTheAbyss() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModAuthorities.AUTHORITIES.register(bus);
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(ModNetwork::register));
    }
}
