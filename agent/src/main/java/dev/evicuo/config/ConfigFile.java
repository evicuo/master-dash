package dev.evicuo.config;

import dev.evicuo.AgentPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

/**
 * Represents a single configuration file found in <code>resources</code>
 */
public class ConfigFile {

    private final AgentPlugin plugin;
    private final String name;
    private final File file;
    private FileConfiguration config;

    /**
     * Constructs a single configuration file
     * @param plugin Instance of this plugin
     * @param name Name of the configuration file, as specified in resources
     */
    public ConfigFile(AgentPlugin plugin, String name) {
        this.plugin = plugin;
        this.name = name;
        this.file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            plugin.saveResource(name, false);
        }
        reload();
    }


    /**
     * Returns the configuration of this file
     * @return
     */
    public FileConfiguration get() { return config; }

    /**
     * Reloads this file
     */
    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }

    /**
     * Saves this file
     * Note - NEVER call on main thread
     */
    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save " + name + ": " + e.getMessage());
        }
    }
}