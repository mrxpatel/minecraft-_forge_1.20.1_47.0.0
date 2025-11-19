package com.modguardian.crash;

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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CrashDetector {
    private static final String CRASH_LOG_FILE = "config/modguardian/crash_analysis.json";
    private static final Pattern MOD_ERROR_PATTERN = Pattern.compile("(\\w+).*?(?:Exception|Error|Crash)", Pattern.CASE_INSENSITIVE);
    
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final ModGuardianConfig config;
    private final ModTracker modTracker;
    
    private boolean crashed = false;
    private List<CrashReport> crashHistory = new ArrayList<>();

    public CrashDetector(ModGuardianConfig config, ModTracker modTracker) {
        this.config = config;
        this.modTracker = modTracker;
        loadCrashHistory();
        
        setupCrashDetection();
    }

    private void setupCrashDetection() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            onCrashDetected(throwable);
        });
    }

    public void onServerStart() {
        crashed = false;
        ModGuardian.getLogger().info("Crash detector initialized");
    }

    public void onServerStop() {
        if (!crashed) {
            ModGuardian.getLogger().info("Server stopped normally - no crash detected");
        }
    }

    private void onCrashDetected(Throwable throwable) {
        crashed = true;
        
        ModGuardian.getLogger().error("========================================");
        ModGuardian.getLogger().error("CRASH DETECTED by ModGuardian!");
        ModGuardian.getLogger().error("========================================");
        
        CrashAnalysis analysis = analyzeCrash(throwable);
        
        ModGuardian.getLogger().error("Crash Analysis:");
        ModGuardian.getLogger().error("  Error Type: {}", analysis.errorType);
        ModGuardian.getLogger().error("  Error Message: {}", analysis.errorMessage);
        
        if (!analysis.suspectedMods.isEmpty()) {
            ModGuardian.getLogger().error("  Suspected Mods:");
            for (String modId : analysis.suspectedMods) {
                ModGuardian.getLogger().error("    - {}", modId);
            }
        }
        
        Set<ModTracker.ModInfo> newMods = modTracker.getNewMods();
        if (!newMods.isEmpty()) {
            ModGuardian.getLogger().error("  New mods added since last successful load:");
            for (ModTracker.ModInfo mod : newMods) {
                ModGuardian.getLogger().error("    - {} ({})", mod.displayName, mod.modId);
            }
            ModGuardian.getLogger().error("");
            ModGuardian.getLogger().error("  RECOMMENDATION: Consider removing these new mods to restore stability");
        }
        
        saveCrashReport(analysis);
    }

    private CrashAnalysis analyzeCrash(Throwable throwable) {
        CrashAnalysis analysis = new CrashAnalysis();
        analysis.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        analysis.errorType = throwable.getClass().getSimpleName();
        analysis.errorMessage = throwable.getMessage() != null ? throwable.getMessage() : "No message";
        
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        analysis.stackTrace = sw.toString();
        
        analysis.suspectedMods = new ArrayList<>();
        
        for (StackTraceElement element : throwable.getStackTrace()) {
            String className = element.getClassName();
            
            for (ModTracker.ModInfo mod : modTracker.getCurrentMods()) {
                String modPackage = mod.modId.toLowerCase();
                if (className.toLowerCase().contains(modPackage) && 
                    !analysis.suspectedMods.contains(mod.modId)) {
                    analysis.suspectedMods.add(mod.modId);
                }
            }
        }
        
        analysis.newMods = new ArrayList<>(modTracker.getNewMods());
        analysis.totalModsLoaded = modTracker.getCurrentMods().size();
        
        return analysis;
    }

    private void saveCrashReport(CrashAnalysis analysis) {
        CrashReport report = new CrashReport();
        report.timestamp = analysis.timestamp;
        report.analysis = analysis;
        report.allMods = new ArrayList<>(modTracker.getCurrentMods());
        
        crashHistory.add(0, report);
        
        if (crashHistory.size() > 10) {
            crashHistory = crashHistory.subList(0, 10);
        }
        
        try (Writer writer = new FileWriter(CRASH_LOG_FILE)) {
            gson.toJson(crashHistory, writer);
            ModGuardian.getLogger().info("Crash report saved to {}", CRASH_LOG_FILE);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to save crash report", e);
        }
    }

    private void loadCrashHistory() {
        File file = new File(CRASH_LOG_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<List<CrashReport>>() {}.getType();
            crashHistory = gson.fromJson(reader, type);
            if (crashHistory == null) {
                crashHistory = new ArrayList<>();
            }
            ModGuardian.getLogger().info("Loaded {} previous crash reports", crashHistory.size());
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to load crash history", e);
            crashHistory = new ArrayList<>();
        }
    }

    public boolean hasCrashed() {
        return crashed;
    }

    public List<CrashReport> getCrashHistory() {
        return new ArrayList<>(crashHistory);
    }

    public static class CrashAnalysis {
        public String timestamp;
        public String errorType;
        public String errorMessage;
        public String stackTrace;
        public List<String> suspectedMods;
        public List<ModTracker.ModInfo> newMods;
        public int totalModsLoaded;
    }

    public static class CrashReport {
        public String timestamp;
        public CrashAnalysis analysis;
        public List<ModTracker.ModInfo> allMods;
    }
}
