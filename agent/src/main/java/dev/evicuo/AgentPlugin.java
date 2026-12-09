package dev.evicuo;

import dev.evicuo.config.ConfigManager;
import dev.evicuo.connection.PanelConnection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.HashMap;
import java.util.Map;


public class AgentPlugin extends JavaPlugin {
    public ConfigManager cfgManager;
    public static AgentPlugin plugin;
    public PanelConnection panelConnection;

    @Override
    public void onEnable(){
        cfgManager = new ConfigManager(this);
        plugin = this;

        panelConnection = new PanelConnection();
        panelConnection.connect();
    }

    @Override
    public void onDisable(){
        panelConnection.close();

    }


}
