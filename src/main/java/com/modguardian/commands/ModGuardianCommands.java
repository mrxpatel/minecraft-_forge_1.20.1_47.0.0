package com.modguardian.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ModGuardianCommands {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("modguardian")
                .then(Commands.literal("status")
                    .executes(ModGuardianCommands::showStatus))
                .then(Commands.literal("list")
                    .executes(ModGuardianCommands::listMods))
                .then(Commands.literal("new")
                    .executes(ModGuardianCommands::listNewMods))
                .then(Commands.literal("history")
                    .executes(ModGuardianCommands::showHistory))
                .then(Commands.literal("crashes")
                    .executes(ModGuardianCommands::showCrashes))
                .then(Commands.literal("help")
                    .executes(ModGuardianCommands::showHelp))
        );
    }

    private static int showStatus(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§a§lModGuardian Status§r\n" +
                "§7Mod tracking and crash detection active\n" +
                "§7Use /modguardian help for commands"), false);
        return 1;
    }

    private static int listMods(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§a§lCurrent Mods§r\n" +
                "§7Check logs for detailed mod list\n" +
                "§7Or view config/modguardian/current_mods.json"), false);
        return 1;
    }

    private static int listNewMods(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§e§lNew Mods§r\n" +
                "§7Mods added since last successful load\n" +
                "§7Check logs or config/modguardian/current_mods.json"), false);
        return 1;
    }

    private static int showHistory(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§b§lLoad History§r\n" +
                "§7View config/modguardian/mod_history.json\n" +
                "§7for complete load history"), false);
        return 1;
    }

    private static int showCrashes(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§c§lCrash Reports§r\n" +
                "§7View config/modguardian/crash_analysis.json\n" +
                "§7for detailed crash information"), false);
        return 1;
    }

    private static int showHelp(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> 
            Component.literal("§6§lModGuardian Commands§r\n" +
                "§7/modguardian status §f- Show status\n" +
                "§7/modguardian list §f- List all mods\n" +
                "§7/modguardian new §f- Show new mods\n" +
                "§7/modguardian history §f- Show load history\n" +
                "§7/modguardian crashes §f- Show crash reports\n\n" +
                "§eAll data saved in config/modguardian/"), false);
        return 1;
    }
}
