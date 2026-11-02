package com.rendra.nexocustomplantx.gui;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

/**
 * Handles inventory events and delegates clicks safely.
 * 
 * @author Rendra
 */
public class GuiManager implements Listener {

    private final NexoCustomPlantX plugin;
    private final BotanyHubGui hubGui;
    private final WorldsGui worldsGui;
    private final GuideGui guideGui;
    private final GemFusionGui gemFusionGui;

    public GuiManager(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        this.hubGui = new BotanyHubGui(plugin);
        this.worldsGui = new WorldsGui(plugin);
        this.guideGui = new GuideGui(plugin);
        this.gemFusionGui = new GemFusionGui(plugin);
    }

    public BotanyHubGui getHubGui() { return hubGui; }
    public WorldsGui getWorldsGui() { return worldsGui; }
    public GuideGui getGuideGui() { return guideGui; }
    public GemFusionGui getGemFusionGui() { return gemFusionGui; }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        Inventory top = event.getView().getTopInventory();
        String title = event.getView().getTitle();

        if (title.contains("Botanical Sanctuary Hub")) {
            event.setCancelled(true);
            hubGui.handleClick(player, event.getRawSlot());
        } else if (title.contains("Select Botanical Realm")) {
            event.setCancelled(true);
            worldsGui.handleClick(player, event.getRawSlot());
        } else if (title.contains("Botanist Encyclopedia")) {
            event.setCancelled(true);
            guideGui.handleClick(player, event.getRawSlot());
        } else if (title.contains("Gem Fusion Altar")) {
            event.setCancelled(true);
            gemFusionGui.handleClick(player, event.getRawSlot());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = event.getView().getTitle();
        if (title.contains("Botanical Sanctuary Hub") ||
            title.contains("Select Botanical Realm") ||
            title.contains("Botanist Encyclopedia") ||
            title.contains("Gem Fusion Altar")) {
            event.setCancelled(true);
        }
    }
}
