package net.milanchik.simpleClicker;

import net.milanchik.simpleClicker.commands.ClickerCMD;
import org.bukkit.plugin.java.JavaPlugin;

public final class SimpleClicker extends JavaPlugin {
    private ConfigManager configManager;
    private ClickerCMD clickerCMD;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);

        if (configManager.getConfig() == null) {
            getLogger().severe("Failed to load configuration! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.clickerCMD = new ClickerCMD(this, configManager);
        getCommand("clicker").setExecutor(clickerCMD);
    }

    @Override
    public void onDisable() {
    }
}