package dev.evicuo.config;

import dev.evicuo.AgentPlugin;

/**
 * Class to register and access configuration files
 */
public class ConfigManager {

    private final ConfigFile config;

    /**
     * Registers all configuration files
     * @param plugin
     */
    public ConfigManager(AgentPlugin plugin) {
        this.config = new ConfigFile(plugin, "config.yml");
    }


    /**
     * Returns the ConfigFile object of <code>config.yml</code>
     */
    public ConfigFile config() { return config; }

    /**
     * Reloads all configuration files stored in this ConfigManager
     */
    public void reloadAll() { config.reload(); }

    /**
     * Saves all configuration files stored in this ConfigManager
     */
    public void saveAll()   { config.save(); }
}