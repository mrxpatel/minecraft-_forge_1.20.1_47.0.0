# ModGuardian - Crash Detection & Mod Management

ModGuardian is a Minecraft Forge 1.20.1 mod that automatically tracks mods, detects crashes, and helps you identify problematic mods.

## Features

### 🔍 **Automatic Mod Tracking**
- Scans and records all loaded mods every time the game starts
- Tracks mod IDs, display names, versions, and load times
- Saves detailed mod lists to JSON files for easy review

### 🎯 **New Mod Detection**
- Automatically detects mods added since the last successful game load
- Highlights new mods in logs and reports
- Helps identify which mods might be causing issues

### 💥 **Crash Detection & Analysis**
- Monitors for game crashes and exceptions
- Analyzes stack traces to identify suspected problematic mods
- Creates detailed crash reports with timestamps

### 📊 **Load History**
- Keeps a history of successful and failed game loads
- Records which mods were present during each attempt
- Maintains up to 20 historical entries (configurable)

### 🛡️ **Smart Recommendations**
- When a crash occurs, ModGuardian automatically:
  - Identifies mods in the crash stack trace
  - Highlights newly added mods
  - Provides recommendations on which mods to investigate

## Installation

1. Place `modguardian-1.0.0.jar` in your Minecraft `mods` folder
2. Launch Minecraft Forge 1.20.1
3. ModGuardian will automatically start tracking

## Usage

### In-Game Commands

Access ModGuardian features using these commands:

```
/modguardian status    - Show ModGuardian status
/modguardian list      - List all currently loaded mods  
/modguardian new       - Show mods added since last successful load
/modguardian history   - View load history
/modguardian crashes   - View crash reports
/modguardian help      - Show command help
```

### Data Files

All ModGuardian data is saved in `config/modguardian/`:

#### `current_mods.json`
- List of all mods currently loaded
- Updated every time the game starts
- Contains mod IDs, names, versions, and load timestamps

#### `last_successful.json`
- Snapshot of mods from the last successful game session
- Used to detect newly added mods
- Only updated when the game closes normally (no crash)

#### `mod_history.json`
- Complete history of game loads (successful and failed)
- Shows which mods were present for each attempt
- Highlights new mods for each load
- Keeps up to 20 entries

#### `crash_analysis.json`
- Detailed crash reports with timestamps
- Stack traces and error messages
- Lists of suspected mods based on stack trace analysis
- New mods present during the crash
- Keeps up to 10 crash reports

#### `config.json`
- ModGuardian configuration settings
- Customize tracking behavior and limits

## How It Works

### On Game Start
1. ModGuardian scans all loaded mods
2. Compares with last successful load
3. Identifies and logs any new mods
4. Saves current mod list

### During Gameplay
- Monitors for exceptions and crashes
- Tracks mod behavior
- Ready to analyze any crashes

### On Normal Exit
- Marks the session as successful
- Saves mod configuration as "last successful"
- Adds entry to history as successful load

### On Crash
- Captures crash information
- Analyzes stack trace for mod involvement
- Identifies suspected problematic mods
- Highlights newly added mods
- Saves detailed crash report
- **Does NOT save as successful load**

## Reading Crash Reports

When ModGuardian detects a crash, it provides:

### Suspected Mods
Mods that appear in the crash stack trace - these are the most likely causes

### New Mods
Mods added since last successful load - if you added mods and then crashed, these are prime suspects

### Recommendations
1. Check the "Suspected Mods" list first
2. If new mods are present, try removing them
3. Review the full stack trace in the crash report
4. Compare current mods with last successful load
5. Remove or update suspected mods one at a time

## Configuration

Edit `config/modguardian/config.json`:

```json
{
  "trackNewMods": true,           // Track mods added since last successful load
  "logCrashes": true,             // Log crash information  
  "autoBackupOnCrash": true,      // Future feature placeholder
  "maxHistoryEntries": 20,        // Max history entries to keep
  "maxCrashReports": 10,          // Max crash reports to keep
  "verboseLogging": true          // Detailed logging
}
```

## Example Workflow

### Scenario: Game Crashes After Adding Mods

1. **Game crashes** - ModGuardian captures the crash
2. **Check logs** - Look for ModGuardian crash analysis:
   ```
   [ModGuardian] CRASH DETECTED!
   [ModGuardian] Suspected Mods: example_mod, another_mod
   [ModGuardian] New mods since last successful load:
   [ModGuardian]   - Cool New Mod (coolnewmod)
   [ModGuardian]   - Another Addition (anotherone)
   [ModGuardian] RECOMMENDATION: Consider removing these new mods
   ```

3. **Review crash report** - Check `config/modguardian/crash_analysis.json` for details

4. **Take action**:
   - Remove "Cool New Mod" from mods folder
   - Restart game
   - If successful, ModGuardian saves new baseline
   - If still crashes, try removing other suspect

mods

5. **Verify** - Once stable, check `last_successful.json` to see your working configuration

## Technical Details

- **Platform**: Minecraft Forge 1.20.1 (Forge 47.0.0)
- **Java Version**: Java 17
- **Storage Format**: JSON
- **Thread Safety**: Handled via Forge event system
- **Performance Impact**: Minimal - tracking happens during load/unload only

## Troubleshooting

### ModGuardian not detecting mods
- Check that the mod is properly installed in the mods folder
- Verify logs show "ModGuardian initialized successfully!"

### Crash reports not being saved
- Ensure `config/modguardian/` directory has write permissions
- Check `config.json` has `logCrashes: true`

### Commands not working
- Ensure you have permission to use commands
- Commands are server-side only (use on dedicated servers or LAN)

## Future Features

Planned enhancements:
- Automatic mod disabling after repeated crashes
- Web-based crash report viewer
- Mod compatibility database integration
- Automatic backup/restore of mod configurations
- Player prompts for approving/removing new mods

## License

MIT License - Free to use and modify

## Support

- Check logs in `logs/latest.log`
- Review data files in `config/modguardian/`
- Report issues with crash analysis JSON attached

---

**ModGuardian** - Your Minecraft mod stability guardian! 🛡️
