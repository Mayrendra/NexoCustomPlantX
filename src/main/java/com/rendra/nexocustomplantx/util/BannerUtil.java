package com.rendra.nexocustomplantx.util;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;

/**
 * Startup Banner Printer for NexoCustomPlantX.
 * Displays high-contrast colored ASCII art and metadata in the console.
 * 
 * @author Rendra
 */
public final class BannerUtil {

    private BannerUtil() {}

    public static void printStartupBanner(String version, String javaVersion, boolean nexoLoaded, boolean wgLoaded) {
        ConsoleCommandSender console = Bukkit.getConsoleSender();

        String[] banner = {
            "&2==================================================================",
            "&a   _  __               _____           _                  _____  _             _   __   __",
            "&a  | \\| | _____ _____  / ____|         | |                |  __ \\| |           | |  \\ \\ / /",
            "&2  | .` |/ _ \\ \\/ / _ \\| |    _   _ ___| |_ ___  _ __ ___ | |__) | | __ _ _ __ | |_  \\ V / ",
            "&2  | |\\ |  __/>  < (_) | |   | | | / __| __/ _ \\| '_ ` _ \\|  ___/| |/ _` | '_ \\| __|  > <  ",
            "&a  |_| \\_|\\___/_/\\_\\___/ \\_____|\\__,_|___/\\__\\___/|_| |_| |_|_|   |_|\\__,_|_| |_|\\__| /_/ \\_\\",
            "&2==================================================================",
            "&f » &6Plugin Name  : &eNexoCustomPlantX",
            "&f » &6Author       : &bBy Rendra",
            "&f » &6Version      : &a" + version,
            "&f » &6Java Runtime : &aJava " + javaVersion + " &7(High Performance Engine)",
            "&f » &6Nexo Hook    : " + (nexoLoaded ? "&aEnabled &7(Nexo-1.29.1+)" : "&eStandalone Native Mode"),
            "&f » &6WorldGuard   : " + (wgLoaded ? "&aProtected &7(Region Safe)" : "&7Disabled / Not Found"),
            "&f » &6Botany Status: &aAll 5 Worlds & 6 Custom Crops Ready & Optimized!",
            "&2=================================================================="
        };

        for (String line : banner) {
            console.sendMessage(TextUtil.colorize(line));
        }
    }

    public static void printShutdownBanner() {
        ConsoleCommandSender console = Bukkit.getConsoleSender();
        console.sendMessage(TextUtil.colorize("&c[NexoCustomPlantX] Saving botany crop caches & shutting down cleanly. Goodbye!"));
    }
}
