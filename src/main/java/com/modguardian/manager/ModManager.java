
package com.modguardian.manager;

import com.modguardian.ModGuardian;
import com.modguardian.config.ModGuardianConfig;
import com.modguardian.tracker.ModTracker;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ModManager {
    private static final String DISABLED_MODS_FILE = "config/modguardian/disabled_mods.json";
    private static final String MOD_METADATA_FILE = "config/modguardian/mod_metadata.json";
    private static final String PROBLEMATIC_MODS_FILE = "config/modguardian/problematic_mods.json";
    
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final ModGuardianConfig config;
    private final ModTracker modTracker;
    
    private Set<String> disabledMods = new HashSet<>();
    private Map<String, ModMetadata> modMetadata = new HashMap<>();
    private Map<String, ProblematicModData> problematicMods = new HashMap<>();

    public ModManager(ModGuardianConfig config, ModTracker modTracker) {
        this.config = config;
        this.modTracker = modTracker;
        ensureConfigDirectory();
        loadDisabledMods();
        loadModMetadata();
        loadProblematicMods();
    }

    private void ensureConfigDirectory() {
        try {
            Files.createDirectories(Paths.get("config/modguardian"));
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to create config directory", e);
        }
    }

    public void disableMod(String modId, String reason) {
        disabledMods.add(modId);
        ProblematicModData data = problematicMods.getOrDefault(modId, new ProblematicModData(modId));
        data.addDisableEvent(reason);
        problematicMods.put(modId, data);
        
        saveDisabledMods();
        saveProblematicMods();
        
        ModGuardian.getLogger().warn("Mod {} has been disabled. Reason: {}", modId, reason);
    }

    public void enableMod(String modId) {
        if (disabledMods.remove(modId)) {
            saveDisabledMods();
            ModGuardian.getLogger().info("Mod {} has been enabled", modId);
        }
    }

    public boolean isModDisabled(String modId) {
        return disabledMods.contains(modId);
    }

    public void recordModCrash(String modId) {
        ProblematicModData data = problematicMods.getOrDefault(modId, new ProblematicModData(modId));
        data.incrementCrashCount();
        problematicMods.put(modId, data);
        saveProblematicMods();
        
        if (config.autoDisableProblematicMods && data.crashCount >= config.crashThresholdForAutoDisable) {
            disableMod(modId, "Auto-disabled after " + data.crashCount + " crashes");
        }
    }

    public void updateModMetadata(String modId, String version, long loadTime) {
        ModMetadata metadata = modMetadata.getOrDefault(modId, new ModMetadata(modId));
        metadata.updateVersion(version);
        metadata.recordLoadTime(loadTime);
        modMetadata.put(modId, metadata);
        saveModMetadata();
    }

    public Map<String, ModMetadata> getModMetadata() {
        return new HashMap<>(modMetadata);
    }

    public Map<String, ProblematicModData> getProblematicMods() {
        return new HashMap<>(problematicMods);
    }

    public Set<String> getDisabledMods() {
        return new HashSet<>(disabledMods);
    }

    private void loadDisabledMods() {
        File file = new File(DISABLED_MODS_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<Set<String>>() {}.getType();
            Set<String> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                disabledMods = loaded;
            }
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load disabled mods", e);
        }
    }

    private void saveDisabledMods() {
        try (Writer writer = new FileWriter(DISABLED_MODS_FILE)) {
            gson.toJson(disabledMods, writer);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save disabled mods", e);
        }
    }

    private void loadModMetadata() {
        File file = new File(MOD_METADATA_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<Map<String, ModMetadata>>() {}.getType();
            Map<String, ModMetadata> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                modMetadata = loaded;
            }
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load mod metadata", e);
        }
    }

    private void saveModMetadata() {
        try (Writer writer = new FileWriter(MOD_METADATA_FILE)) {
            gson.toJson(modMetadata, writer);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save mod metadata", e);
        }
    }

    private void loadProblematicMods() {
        File file = new File(PROBLEMATIC_MODS_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<Map<String, ProblematicModData>>() {}.getType();
            Map<String, ProblematicModData> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                problematicMods = loaded;
            }
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load problematic mods", e);
        }
    }

    private void saveProblematicMods() {
        try (Writer writer = new FileWriter(PROBLEMATIC_MODS_FILE)) {
            gson.toJson(problematicMods, writer);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save problematic mods", e);
        }
    }

    public static class ModMetadata {
        public final String modId;
        public String currentVersion;
        public List<String> versionHistory = new ArrayList<>();
        public long totalLoadTime = 0;
        public int loadCount = 0;
        public double averageLoadTime = 0.0;

        public ModMetadata(String modId) {
            this.modId = modId;
        }

        public void updateVersion(String version) {
            if (!version.equals(currentVersion)) {
                if (currentVersion != null) {
                    versionHistory.add(currentVersion);
                }
                currentVersion = version;
            }
        }

        public void recordLoadTime(long loadTime) {
            totalLoadTime += loadTime;
            loadCount++;
            averageLoadTime = (double) totalLoadTime / loadCount;
        }
    }

    public static class ProblematicModData {
        public final String modId;
        public int crashCount = 0;
        public List<DisableEvent> disableHistory = new ArrayList<>();
        public String lastCrashTimestamp;

        public ProblematicModData(String modId) {
            this.modId = modId;
        }

        public void incrementCrashCount() {
            crashCount++;
            lastCrashTimestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        public void addDisableEvent(String reason) {
            disableHistory.add(new DisableEvent(
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                reason
            ));
        }
    }

    public static class DisableEvent {
        public final String timestamp;
        public final String reason;

        public DisableEvent(String timestamp, String reason) {
            this.timestamp = timestamp;
            this.reason = reason;
        }
    }
}
