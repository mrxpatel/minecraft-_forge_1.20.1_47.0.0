package com.modguardian.config;

import com.modguardian.ModGuardian;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.*;

public class ModGuardianConfig {
    private static final String CONFIG_FILE = "config/modguardian/config.json";
    
    private transient final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    public boolean trackNewMods = true;
    public boolean logCrashes = true;
    public boolean autoBackupOnCrash = true;
    public int maxHistoryEntries = 20;
    public int maxCrashReports = 10;
    public boolean verboseLogging = true;
    
    public boolean enableWebServer = true;
    public int webServerPort = 5000;
    public boolean autoDisableProblematicMods = false;
    public int crashThresholdForAutoDisable = 3;
    public boolean enableModValidation = true;
    public boolean trackModPerformance = true;

    public ModGuardianConfig() {
        load();
    }

    private void load() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            save();
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            ModGuardianConfig loaded = gson.fromJson(reader, ModGuardianConfig.class);
            if (loaded != null) {
                this.trackNewMods = loaded.trackNewMods;
                this.logCrashes = loaded.logCrashes;
                this.autoBackupOnCrash = loaded.autoBackupOnCrash;
                this.maxHistoryEntries = loaded.maxHistoryEntries;
                this.maxCrashReports = loaded.maxCrashReports;
                this.verboseLogging = loaded.verboseLogging;
                this.enableWebServer = loaded.enableWebServer;
                this.webServerPort = loaded.webServerPort;
                this.autoDisableProblematicMods = loaded.autoDisableProblematicMods;
                this.crashThresholdForAutoDisable = loaded.crashThresholdForAutoDisable;
                this.enableModValidation = loaded.enableModValidation;
                this.trackModPerformance = loaded.trackModPerformance;
            }
            ModGuardian.getLogger().info("Configuration loaded");
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load configuration, using defaults", e);
            save();
        }
    }

    public void save() {
        try {
            Files.createDirectories(Paths.get("config/modguardian"));
            try (Writer writer = new FileWriter(CONFIG_FILE)) {
                gson.toJson(this, writer);
                ModGuardian.getLogger().info("Configuration saved");
            }
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save configuration", e);
        }
    }
}
