package com.soulprogress;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SoulProgress.MOD_ID)
public class SoulProgress {
    public static final String MOD_ID = "soulprogress";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SoulProgress() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SoulConfig.SPEC);
        NetworkHandler.register();
        MinecraftForge.EVENT_BUS.register(new ProgressEvents());
        MinecraftForge.EVENT_BUS.register(new MightyStrike());
        MinecraftForge.EVENT_BUS.register(new SoulProgressCommands());
        LOGGER.info("SoulProgress initialized");
    }
}
