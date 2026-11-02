package com.rendra.nexocustomplantx;

import com.rendra.nexocustomplantx.api.BotanyManager;
import com.rendra.nexocustomplantx.buff.BuffManager;
import com.rendra.nexocustomplantx.commands.AdminBotanyCommand;
import com.rendra.nexocustomplantx.commands.PlayerBotanyCommand;
import com.rendra.nexocustomplantx.gem.GemFusionManager;
import com.rendra.nexocustomplantx.gui.GuiManager;
import com.rendra.nexocustomplantx.hooks.NexoHook;
import com.rendra.nexocustomplantx.hooks.VaultHook;
import com.rendra.nexocustomplantx.hooks.WorldGuardHook;
import com.rendra.nexocustomplantx.listeners.CropHarvestListener;
import com.rendra.nexocustomplantx.listeners.FoodConsumeListener;
import com.rendra.nexocustomplantx.listeners.MobKillListener;
import com.rendra.nexocustomplantx.listeners.PvpDuelListener;
import com.rendra.nexocustomplantx.util.BannerUtil;
import com.rendra.nexocustomplantx.util.TextUtil;
import com.rendra.nexocustomplantx.world.BotanyWorldManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

/**
 * NexoCustomPlantX Main Entry Point.
 * High-performance enterprise Spigot/Paper plugin supporting Minecraft 1.21.x to 26.x and Java 21-25+.
 * 
 * @author Rendra
 * @version 1.0.0
 */
public class NexoCustomPlantX extends JavaPlugin {

    private static NexoCustomPlantX instance;

    // Managers & Hooks
    private BotanyManager botanyManager;
    private BuffManager buffManager;
    private GemFusionManager gemFusionManager;
    private BotanyWorldManager worldManager;
    private GuiManager guiManager;
    private NexoHook nexoHook;
    private WorldGuardHook worldGuardHook;
    private VaultHook vaultHook;

    // Localization
    private FileConfiguration messagesConfig;
    private String prefix = "&8[&x&2&e&c&c&7&1Nexo&x&2&7&a&e&6&0Botany&8] &f";

    @Override
    public void onEnable() {
        instance = this;

        // 1. Save default resource files
        saveDefaultConfig();
        saveResourceIfNotExists("messages.yml");
        saveResourceIfNotExists("guis.yml");
        saveResourceIfNotExists("worlds.yml");
        loadMessagesConfig();

        // 2. Initialize Hooks safely
        this.nexoHook = new NexoHook(this);
        this.worldGuardHook = new WorldGuardHook(this);
        this.vaultHook = new VaultHook(this);

        // 3. Print Startup Banner (Configurable)
        if (getConfig().getBoolean("settings.startup-banner", true)) {
            BannerUtil.printStartupBanner(
                getDescription().getVersion(),
                System.getProperty("java.version"),
                nexoHook.isEnabled(),
                worldGuardHook.isEnabled()
            );
        }

        // 4. Initialize Core Managers
        this.botanyManager = new BotanyManager(this);
        this.buffManager = new BuffManager(this);
        this.gemFusionManager = new GemFusionManager(this);
        this.worldManager = new BotanyWorldManager(this);
        this.guiManager = new GuiManager(this);

        this.worldManager.initializeWorlds();

        // 5. Register Commands
        registerCommands();

        // 6. Register Event Listeners
        registerListeners();

        getLogger().info("[NexoCustomPlantX] Initialized successfully with 5 custom worlds and 6 custom crops!");
    }

    @Override
    public void onDisable() {
        if (buffManager != null) {
            buffManager.shutdown();
        }
        BannerUtil.printShutdownBanner();
        instance = null;
    }

    public void reloadPlugin() {
        reloadConfig();
        loadMessagesConfig();
        if (gemFusionManager != null) {
            gemFusionManager.loadRecipes();
        }
    }

    private void registerCommands() {
        // Player Command (/botany, /plants, /crops, /farm)
        PluginCommand botanyCmd = getCommand("botany");
        if (botanyCmd != null) {
            PlayerBotanyCommand handler = new PlayerBotanyCommand(this);
            botanyCmd.setExecutor(handler);
            botanyCmd.setTabCompleter(handler);
        }

        // Admin Command (/ncpadmin, /plantsadmin, /botanyadmin)
        PluginCommand adminCmd = getCommand("ncpadmin");
        if (adminCmd != null) {
            AdminBotanyCommand handler = new AdminBotanyCommand(this);
            adminCmd.setExecutor(handler);
            adminCmd.setTabCompleter(handler);
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new CropHarvestListener(this), this);
        getServer().getPluginManager().registerEvents(new FoodConsumeListener(this), this);
        getServer().getPluginManager().registerEvents(new MobKillListener(this), this);
        getServer().getPluginManager().registerEvents(new PvpDuelListener(this), this);
        getServer().getPluginManager().registerEvents(guiManager, this);
    }

    private void saveResourceIfNotExists(String resourcePath) {
        File file = new File(getDataFolder(), resourcePath);
        if (!file.exists()) {
            saveResource(resourcePath, false);
        }
    }

    private void loadMessagesConfig() {
        File file = new File(getDataFolder(), "messages.yml");
        if (!file.exists()) {
            saveResource("messages.yml", false);
        }
        this.messagesConfig = YamlConfiguration.loadConfiguration(file);
        this.prefix = this.messagesConfig.getString("prefix", "&8[&x&2&e&c&c&7&1Nexo&x&2&7&a&e&6&0Botany&8] &f");
    }

    public String getLanguageString(String path, String fallback) {
        if (messagesConfig == null) return fallback;
        return messagesConfig.getString(path, fallback);
    }

    public static NexoCustomPlantX getInstance() { return instance; }
    public BotanyManager getBotanyManager() { return botanyManager; }
    public BuffManager getBuffManager() { return buffManager; }
    public GemFusionManager getGemFusionManager() { return gemFusionManager; }
    public BotanyWorldManager getWorldManager() { return worldManager; }
    public GuiManager getGuiManager() { return guiManager; }
    public NexoHook getNexoHook() { return nexoHook; }
    public WorldGuardHook getWorldGuardHook() { return worldGuardHook; }
    public VaultHook getVaultHook() { return vaultHook; }
    public String getPrefix() { return prefix; }
}
