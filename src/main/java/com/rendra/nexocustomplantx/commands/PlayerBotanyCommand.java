package com.rendra.nexocustomplantx.commands;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.buff.FoodBuff;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dedicated Player Command for Botany exploration.
 * Name: /botany (Aliases: /plants, /crops, /farm) - Intentionally NOT the plugin name.
 * 
 * @author Rendra
 */
public class PlayerBotanyCommand implements CommandExecutor, TabCompleter {

    private final NexoCustomPlantX plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList("menu", "worlds", "guide", "gemfuse", "buff");

    public PlayerBotanyCommand(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("general.player-only",
                "&cThis command can only be executed by in-game players.")));
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("nexocustomplantx.use")) {
            player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("general.no-permission",
                "&cYou do not have permission to execute this command.")));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("menu")) {
            plugin.getGuiManager().getHubGui().open(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "worlds":
            case "world":
                plugin.getGuiManager().getWorldsGui().open(player);
                break;
            case "guide":
            case "book":
            case "help":
                plugin.getGuiManager().getGuideGui().open(player, 1);
                break;
            case "gemfuse":
            case "gem":
            case "altar":
                plugin.getGuiManager().getGemFusionGui().open(player);
                break;
            case "buff":
            case "status":
                showBuffStatus(player);
                break;
            default:
                player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("general.unknown-subcommand",
                    "&cUnknown subcommand. Type &e/botany &cfor available commands.")));
                break;
        }

        return true;
    }

    private void showBuffStatus(Player player) {
        FoodBuff buff = plugin.getBuffManager().getActiveBuff(player.getUniqueId());
        if (buff == null || buff.isExpired()) {
            player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("buffs.none-active",
                "&7You do not have any active food buff right now. Eat a botanical dish!")));
            return;
        }

        String status = plugin.getLanguageString("buffs.active-status",
            "&aActive Buff: &e{food} &7| Remaining: &b{time}s")
            .replace("{food}", buff.getBuffType().getColorCode() + buff.getBuffType().getDishName())
            .replace("{time}", String.valueOf(buff.getRemainingSeconds()));
        player.sendMessage(TextUtil.colorize(plugin.getPrefix() + status));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> matches = new ArrayList<>();
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    matches.add(sub);
                }
            }
            return matches;
        }
        return List.of();
    }
}
