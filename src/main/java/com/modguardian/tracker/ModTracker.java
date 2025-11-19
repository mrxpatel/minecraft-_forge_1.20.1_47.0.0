package com.modguardian.tracker;

import com.modguardian.ModGuardian;
import com.modguardian.config.ModGuardianConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModInfo;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ModTracker {
    private static final String CURRENT_MODS_FILE = "config/modguardian/current_mods.json";
    private static final String LAST_SUCCESSFUL_FILE = "config/modguardian/last_successful.json";
    private static final String HISTORY_FILE = "config/modguardian/mod_history.json";
    
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final ModGuardianConfig config;
    
    private Set<ModInfo> currentMods = new HashSet<>();
    private Set<ModInfo> lastSuccessfulMods = new HashSet<>();
    private Set<ModInfo> newMods = new HashSet<>();
    private List<ModLoadHistory> history = new ArrayList<>();

    public ModTracker(ModGuardianConfig config) {
        this.config = config;
        ensureConfigDirectory();
        loadLastSuccessfulState();
        loadHistory();
    }

    private void ensureConfigDirectory() {
        try {
            Files.createDirectories(Paths.get("config/modguardian"));
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to create config directory", e);
        }
    }

    public void scanLoadingMods() {
        currentMods.clear();
        
        for (IModInfo modInfo : ModList.get().getMods()) {
            ModInfo mod = new ModInfo(
                modInfo.getModId(),
                modInfo.getDisplayName(),
                modInfo.getVersion().toString(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
            currentMods.add(mod);
        }
        
        ModGuardian.getLogger().info("Scanned {} mods during loading", currentMods.size());
        
        detectNewMods();
        
        saveCurrentMods();
    }

    private void detectNewMods() {
        newMods.clear();
        
        if (!lastSuccessfulMods.isEmpty()) {
            for (ModInfo mod : currentMods) {
                boolean isNew = lastSuccessfulMods.stream()
                    .noneMatch(lastMod -> lastMod.modId.equals(mod.modId));
                if (isNew) {
                    newMods.add(mod);
                }
            }
            
            if (!newMods.isEmpty()) {
                ModGuardian.getLogger().warn("Detected {} new mods since last successful load:", newMods.size());
                for (ModInfo mod : newMods) {
                    ModGuardian.getLogger().warn("  - {} ({}) v{}", mod.displayName, mod.modId, mod.version);
                }
            }
        }
    }

    public void onServerStart() {
        ModGuardian.getLogger().info("Server started successfully with {} mods loaded", currentMods.size());
    }

    public void onServerStop(boolean crashed) {
        if (!crashed) {
            saveSuccessfulLoad();
            addToHistory(true);
            ModGuardian.getLogger().info("Server stopped cleanly - saved as successful load");
        } else {
            addToHistory(false);
            ModGuardian.getLogger().error("Server crashed - NOT saving as successful load");
        }
    }

    private void saveSuccessfulLoad() {
        try (Writer writer = new FileWriter(LAST_SUCCESSFUL_FILE)) {
            gson.toJson(currentMods, writer);
            ModGuardian.getLogger().info("Saved successful mod configuration");
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save successful configuration", e);
        }
    }

    private void saveCurrentMods() {
        try (Writer writer = new FileWriter(CURRENT_MODS_FILE)) {
            gson.toJson(currentMods, writer);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save current mods", e);
        }
    }

    private void loadLastSuccessfulState() {
        File file = new File(LAST_SUCCESSFUL_FILE);
        if (!file.exists()) {
            ModGuardian.getLogger().info("No previous successful load found - this appears to be first run");
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<Set<ModInfo>>() {}.getType();
            lastSuccessfulMods = gson.fromJson(reader, type);
            if (lastSuccessfulMods == null) {
                lastSuccessfulMods = new HashSet<>();
            }
            ModGuardian.getLogger().info("Loaded last successful configuration with {} mods", lastSuccessfulMods.size());
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load last successful state", e);
            lastSuccessfulMods = new HashSet<>();
        }
    }

    private void addToHistory(boolean successful) {
        ModLoadHistory entry = new ModLoadHistory(
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
            successful,
            new ArrayList<>(currentMods),
            new ArrayList<>(newMods)
        );
        
        history.add(0, entry);
        
        if (history.size() > 20) {
            history = history.subList(0, 20);
        }
        
        saveHistory();
    }

    private void saveHistory() {
        try (Writer writer = new FileWriter(HISTORY_FILE)) {
            gson.toJson(history, writer);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save history", e);
        }
    }

    private void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<List<ModLoadHistory>>() {}.getType();
            history = gson.fromJson(reader, type);
            if (history == null) {
                history = new ArrayList<>();
            }
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load history", e);
            history = new ArrayList<>();
        }
    }

    public Set<ModInfo> getCurrentMods() {
        return new HashSet<>(currentMods);
    }

    public Set<ModInfo> getNewMods() {
        return new HashSet<>(newMods);
    }

    public Set<ModInfo> getLastSuccessfulMods() {
        return new HashSet<>(lastSuccessfulMods);
    }

    public List<ModLoadHistory> getHistory() {
        return new ArrayList<>(history);
    }

    public static class ModInfo {
        public final String modId;
        public final String displayName;
        public final String version;
        public final String loadedAt;

        public ModInfo(String modId, String displayName, String version, String loadedAt) {
            this.modId = modId;
            this.displayName = displayName;
            this.version = version;
            this.loadedAt = loadedAt;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ModInfo modInfo = (ModInfo) o;
            return Objects.equals(modId, modInfo.modId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(modId);
        }
    }

    public static class ModLoadHistory {
        public final String timestamp;
        public final boolean successful;
        public final List<ModInfo> mods;
        public final List<ModInfo> newMods;

        public ModLoadHistory(String timestamp, boolean successful, List<ModInfo> mods, List<ModInfo> newMods) {
            this.timestamp = timestamp;
            this.successful = successful;
            this.mods = mods;
            this.newMods = newMods;
        }
    }
}
