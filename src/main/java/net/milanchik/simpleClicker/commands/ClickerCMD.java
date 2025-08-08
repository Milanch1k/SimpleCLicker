package net.milanchik.simpleClicker.commands;

import net.milanchik.simpleClicker.ConfigManager;
import net.milanchik.simpleClicker.SimpleClicker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class ClickerCMD implements Listener, CommandExecutor {
    private final String invName;
    public final HashMap<Player, Integer> playerClicks = new HashMap<>();
    private final ConfigManager configManager;
    private final SimpleClicker plugin;

    public ClickerCMD(SimpleClicker plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.invName = configManager.getConfig().getString("clicker.inventory-name", "§Clicker");

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage(configManager.getConfig().getString("messages.only-player", "§cOnly players can use this command!"));
            return true;
        }

        Player player = (Player) commandSender;
        int clicks = playerClicks.getOrDefault(player, 0);

        Inventory menu = Bukkit.createInventory(null, 54, invName);

        Material clickMaterial = Material.matchMaterial(
                configManager.getConfig().getString("clicker.items.click-item.material", "GOLD_NUGGET")
        );
        Material displayMaterial = Material.matchMaterial(
                configManager.getConfig().getString("clicker.items.display-item.material", "PAPER")
        );
        Material leaveMaterial = Material.matchMaterial(
                configManager.getConfig().getString("clicker.items.leave-item.material", "IRON_DOOR")
        );

        ItemStack clickItem = new ItemStack(clickMaterial != null ? clickMaterial : Material.GOLD_NUGGET);
        ItemStack displayItem = new ItemStack(displayMaterial != null ? displayMaterial : Material.PAPER);
        ItemStack leaveItem = new ItemStack(leaveMaterial != null ? leaveMaterial : Material.IRON_DOOR);

        ItemMeta clickItemMeta = clickItem.getItemMeta();
        ItemMeta displayItemMeta = displayItem.getItemMeta();
        ItemMeta leaveItemMeta = leaveItem.getItemMeta();

        clickItemMeta.setDisplayName(configManager.getConfig().getString("clicker.items.click-item.name", "§fTap!"));
        leaveItemMeta.setDisplayName(configManager.getConfig().getString("clicker.items.leave-item.name", "§cClose"));
        displayItemMeta.setDisplayName(configManager.getConfig().getString("clicker.items.display-item.format", "§bClicks: %clicks%")
                .replace("%clicks%", String.valueOf(clicks)));

        clickItem.setItemMeta(clickItemMeta);
        leaveItem.setItemMeta(leaveItemMeta);
        displayItem.setItemMeta(displayItemMeta);

        menu.setItem(31, clickItem);
        menu.setItem(13, displayItem);
        menu.setItem(53, leaveItem);

        player.openInventory(menu);
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(invName)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        event.setCancelled(true);

        if (slot == 31) {
            int clicks = playerClicks.getOrDefault(player, 0) + 1;
            playerClicks.put(player, clicks);

            ItemStack displayItem = event.getInventory().getItem(13);
            if (displayItem != null && displayItem.getItemMeta() != null) {
                ItemMeta meta = displayItem.getItemMeta();
                meta.setDisplayName(configManager.getConfig().getString("clicker.items.display-item.format", "§bClicks: %clicks%")
                        .replace("%clicks%", String.valueOf(clicks)));
                displayItem.setItemMeta(meta);
            }
            savePlayerClicks();
        } else if (slot == 53) {
            player.closeInventory();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        playerClicks.putIfAbsent(event.getPlayer(), 0);
        loadPlayerClicks();
    }

    private void savePlayerClicks() {
        // Сохраняем клики всех игроков в конфиг
        for (Player player : playerClicks.keySet()) {
            configManager.getConfig().set("player-data." + player.getUniqueId(), playerClicks.get(player));
        }
        configManager.saveConfig();
    }

    private void loadPlayerClicks() {
        if (configManager.getConfig().contains("player-data")) {
            for (String uuid : configManager.getConfig().getConfigurationSection("player-data").getKeys(false)) {
                Player player = Bukkit.getPlayer(java.util.UUID.fromString(uuid));
                if (player != null) {
                    playerClicks.put(player, configManager.getConfig().getInt("player-data." + uuid));
                }
            }
        }
    }
}