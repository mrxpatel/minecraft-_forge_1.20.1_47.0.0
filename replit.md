# Minecraft Forge 1.20.1 Mod Development Kit

## Overview
This is a Minecraft Forge 1.20.1 mod called **ModGuardian** - an intelligent crash detection and mod management system. The mod automatically tracks loaded mods, detects crashes, analyzes which mods caused them, and helps identify problematic mods by tracking what changed since the last successful game load.

**Project Status**: Active development - ModGuardian crash detection mod fully implemented.

## Recent Changes
- **2025-11-19**: ModGuardian mod development completed
  - Created complete ModGuardian crash detection and mod tracking system
  - Implemented automatic mod list tracking with JSON persistence
  - Built crash detection with stack trace analysis
  - Added new mod detection (mods added since last successful load)
  - Implemented load history tracking (successful and failed loads)
  - Created in-game command system for mod management
  - Added comprehensive crash reporting and analysis
  - Generated detailed documentation for end users
  
- **2025-11-19**: Initial Forge setup
  - Downloaded and extracted Forge MDK 1.20.1-47.0.0
  - Installed Java 17 (OpenJDK 17.0.15) via Nix
  - Configured Gradle build system (version 8.1.1)
  - Verified Forge server successfully loads and runs

## Project Architecture

### Build System
- **Build Tool**: Gradle 8.1.1 with Gradle Wrapper
- **Java Version**: Java 17 (required by Minecraft 1.20.1)
- **Forge Version**: 47.0.0
- **Minecraft Version**: 1.20.1
- **Mappings**: Official Mojang mappings

### Project Structure
```
/
├── src/main/
│   ├── java/              # Java source code for mods
│   │   └── com/example/examplemod/
│   │       └── ExampleMod.java
│   └── resources/         # Mod resources, assets, and configuration
├── build.gradle           # Gradle build configuration
├── gradle.properties      # Gradle and mod properties
├── gradlew               # Gradle wrapper script (Unix)
├── gradlew.bat           # Gradle wrapper script (Windows)
└── run/                  # Runtime directory for development server
```

### ModGuardian Features

#### Automatic Mod Tracking
- Scans all loaded mods on game start
- Records mod IDs, names, versions, and timestamps
- Saves detailed mod lists to `config/modguardian/current_mods.json`

#### New Mod Detection
- Compares current mods with last successful load
- Highlights newly added mods in logs
- Helps identify which mods might be causing issues

#### Crash Detection & Analysis
- Monitors for crashes and exceptions
- Analyzes stack traces to identify suspected mods
- Creates detailed crash reports with recommendations
- Saves reports to `config/modguardian/crash_analysis.json`

#### Load History
- Tracks successful and failed game loads
- Records which mods were present for each attempt
- Maintains historical data for troubleshooting

#### In-Game Commands
```
/modguardian status   - Show ModGuardian status
/modguardian list     - List all loaded mods
/modguardian new      - Show newly added mods
/modguardian history  - View load history
/modguardian crashes  - View crash reports
/modguardian help     - Show command help
```

### Configuration
- **Mod ID**: modguardian
- **Mod Name**: ModGuardian
- **Mod Version**: 1.0.0
- **License**: MIT
- **Group ID**: com.modguardian

## Development

### Running the Development Server
The Forge development server is configured to run via the workflow:
```bash
./gradlew runServer --no-daemon
```

### Available Gradle Tasks
- `./gradlew build` - Build the mod JAR file
- `./gradlew runServer` - Run the Minecraft server with the mod loaded
- `./gradlew runClient` - Run the Minecraft client (requires GUI, not supported in Replit)
- `./gradlew clean` - Clean build artifacts

### Memory Considerations
Minecraft Forge development requires significant memory for:
- Minecraft decompilation and remapping
- Gradle build processes
- Running the development server

Current allocation: 2GB (configurable in `gradle.properties`)

## Known Limitations
- **No GUI Support**: Replit doesn't support GUI applications, so only the headless server (`runServer`) can be used
- **Resource Intensive**: First build requires downloading and processing Minecraft sources, which can take several minutes
- **Memory Constraints**: Forge development typically requires 3GB RAM; configured for 2GB to work within Replit limits

## Resources
- [Minecraft Forge Documentation](https://docs.minecraftforge.net/)
- [Forge Community Wiki](https://forge.gemwire.uk/wiki/Main_Page)
- [Official Mojang Mappings License](https://github.com/MinecraftForge/MCPConfig/blob/master/Mojang.md)
- [Forge Forums](https://forums.minecraftforge.net/)
- [Forge Discord](https://discord.gg/UvedJ9m)

## ModGuardian Data Files

All mod tracking data is stored in `config/modguardian/`:
- `current_mods.json` - Currently loaded mods
- `last_successful.json` - Mods from last successful session
- `mod_history.json` - Complete load history
- `crash_analysis.json` - Detailed crash reports
- `config.json` - ModGuardian configuration

See `MODGUARDIAN_README.md` for complete user documentation.

## Notes
- The original GitHub repository was empty; this project was built from official Forge MDK
- All dependencies are managed through Gradle
- The Minecraft EULA has been automatically accepted
- ModGuardian provides comprehensive crash detection and mod management
- Crash reports include suspected mods and newly added mods to help troubleshooting
