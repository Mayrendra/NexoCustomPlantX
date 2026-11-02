package com.rendra.nexocustomplantx.commands;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.api.CropData;
import com.rendra.nexocustomplantx.buff.BuffType;
import com.rendra.nexocustomplantx.util.TextUtil;
import com.rendra.nexocustomplantx.world.BotanyWorldType;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dedicated OP and Administrative Command.
 * Requires nexocustomplantx.admin or OP.
 * 
 * @author Rendra
 */
public class AdminBotanyCommand implements CommandExecutor, TabCompleter {

    private final NexoCustomPlantX plugin;
    private static final List<String> ADMIN_SUBS = Arrays.asList("reload", "give", "world", "buff", "version");

    public AdminBotanyCommand(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("nexocustomplantx.admin")) {
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("general.no-permission",
                "&cYou do not have permission to execute this command.")));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "reload":
                plugin.reloadPlugin();
                sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("general.plugin-reloaded",
                    "&aPlugin configurations, GUIs, translations, and worlds have been successfully reloaded!")));
                break;

            case "give":
                handleGive(sender, args);
                break;

            case "world":
                handleWorld(sender, args);
                break;

            case "buff":
                handleBuff(sender, args);
                break;

            case "version":
                sender.sendMessage(TextUtil.colorize("&2[NexoCustomPlantX] &fRunning version &a" + plugin.getDescription().getVersion() +
                    " &7by &eRendra &7on Java &b" + System.getProperty("java.version")));
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(TextUtil.colorize("&cUsage: /ncpadmin give <player> <item_id> [amount]"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("admin.invalid-player",
                "&cPlayer &e{player} &cis not currently online.").replace("{player}", args[1])));
            return;
        }

        String itemId = args[2].toLowerCase();
        int amount = 1;
        if (args.length >= 4) {
            try { amount = Integer.parseInt(args[3]); } catch (NumberFormatException ignored) {}
        }

        ItemStack item = null;
        CropData crop = plugin.getBotanyManager().getCrop(itemId);
        if (crop != null) {
            item = plugin.getBotanyManager().createSeedItem(crop, amount);
        } else {
            crop = plugin.getBotanyManager().getCropByDish(itemId);
            if (crop != null) {
                item = plugin.getBotanyManager().createDishItem(crop, amount);
            }
        }

        if (item != null) {
            target.getInventory().addItem(item);
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("admin.give-success",
                "&aGave &e{amount}x {item} &ato player &b{player}&a.")
                .replace("{amount}", String.valueOf(amount))
                .replace("{item}", itemId)
                .replace("{player}", target.getName())));
        } else {
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + "&cCould not recognize item ID: " + itemId));
        }
    }

    private void handleWorld(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(TextUtil.colorize("&cUsage: /ncpadmin world <create|tp> <world_type>"));
            return;
        }

        String action = args[1].toLowerCase();
        BotanyWorldType type = BotanyWorldType.fromName(args[2]);
        if (type == null) {
            sender.sendMessage(TextUtil.colorize("&cInvalid world type. Available: plains, desert, lush, tundra, ember"));
            return;
        }

        if ("create".equals(action)) {
            plugin.getWorldManager().loadOrCreateWorld(type);
            sender.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("worlds.world-created",
                "&aCustom botanical world &e{world} &acreated successfully!")
                .replace("{world}", type.getWorldName())));
        } else if ("tp".equals(action)) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(TextUtil.colorize("&cOnly players can teleport."));
                return;
            }
            plugin.getWorldManager().teleportPlayer((Player) sender, type);
        }
    }

    private void handleBuff(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(TextUtil.colorize("&cUsage: /ncpadmin buff <player> <buff_id> [durationSeconds]"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) return;

        BuffType buff = BuffType.fromDishId(args[2]);
        if (buff == null) {
            try { buff = BuffType.valueOf(args[2].toUpperCase()); } catch (Exception ignored) {}
        }

        if (buff == null) {
            sender.sendMessage(TextUtil.colorize("&cInvalid buff. Available: HASTE, REGENERATION, NIGHT_VISION, FIRE_RESISTANCE, SPEED, CRYSTAL_BOOST"));
            return;
        }

        int duration = 300;
        if (args.length >= 4) {
            try { duration = Integer.parseInt(args[3]); } catch (NumberFormatException ignored) {}
        }

        plugin.getBuffManager().applyBuff(target, buff, duration);
        sender.sendMessage(TextUtil.colorize("&aApplied buff " + buff.name() + " to " + target.getName() + " for " + duration + "s."));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(TextUtil.colorize("&2=== &aNexoCustomPlantX Admin Commands &2==="));
        sender.sendMessage(TextUtil.colorize("&e/ncpadmin reload &7- Reload all configurations and GUIs"));
        sender.sendMessage(TextUtil.colorize("&e/ncpadmin give <player> <item> [amount] &7- Give seed or dish"));
        sender.sendMessage(TextUtil.colorize("&e/ncpadmin world <create|tp> <world> &7- Manage 5 botanical worlds"));
        sender.sendMessage(TextUtil.colorize("&e/ncpadmin buff <player> <buff> [seconds] &7- Apply custom buff"));
        sender.sendMessage(TextUtil.colorize("&e/ncpadmin version &7- View plugin and runtime info"));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filterMatches(args[0], ADMIN_SUBS);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("world")) {
            return filterMatches(args[1], Arrays.asList("create", "tp"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("world")) {
            return filterMatches(args[2], Arrays.asList("plains", "desert", "lush", "tundra", "ember"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            List<String> items = new ArrayList<>();
            for (CropData crop : plugin.getBotanyManager().getAllCrops()) {
                items.add(crop.getId());
                items.add(crop.getDishId());
            }
            return filterMatches(args[2], items);
        }
        return List.of();
    }

    private List<String> filterMatches(String arg, List<String> candidates) {
        List<String> list = new ArrayList<>();
        for (String c : candidates) {
            if (c.toLowerCase().startsWith(arg.toLowerCase())) list.add(c);
        }
        return list;
    }
}
