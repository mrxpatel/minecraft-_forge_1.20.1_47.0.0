package com.modguardian;

import com.modguardian.tracker.ModTracker;
import com.modguardian.crash.CrashDetector;
import com.modguardian.config.ModGuardianConfig;
import com.modguardian.commands.ModGuardianCommands;
import com.modguardian.web.MonitoringWebServer;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ModGuardian.MODID)
public class ModGuardian {
    public static final String MODID = "modguardian";
    private static final Logger LOGGER = LogUtils.getLogger();
    
    private final ModTracker modTracker;
    private final CrashDetector crashDetector;
    private final ModGuardianConfig config;
    private final MonitoringWebServer webServer;

    public ModGuardian() {
        LOGGER.info("ModGuardian initializing...");
        
        this.config = new ModGuardianConfig();
        this.modTracker = new ModTracker(config);
        this.crashDetector = new CrashDetector(config, modTracker);
        this.webServer = new MonitoringWebServer(modTracker, crashDetector, config);
        
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
        
        modTracker.scanLoadingMods();
        
        if (config.enableWebServer) {
            webServer.start();
            LOGGER.info("Web monitoring dashboard started at http://0.0.0.0:{}", config.webServerPort);
            LOGGER.info("Access the monitor to view real-time mod information");
        }
        
        LOGGER.info("ModGuardian initialized successfully!");
        LOGGER.info("Press 'I' key to open Item Browser");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("ModGuardian common setup");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("ModGuardian: Server starting - tracking mods and monitoring for crashes");
        ModGuardianCommands.register(event.getServer().getCommands().getDispatcher());
        
        modTracker.onServerStart();
        crashDetector.onServerStart();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        LOGGER.info("ModGuardian: Server stopping - saving mod state");
        
        modTracker.onServerStop(crashDetector.hasCrashed());
        crashDetector.onServerStop();
        webServer.stop();
    }

    public static Logger getLogger() {
        return LOGGER;
    }
}
