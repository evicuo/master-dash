package dev.evicuo.config;

import dev.evicuo.AgentPlugin;

/**
 * Class to register and access configuration files
 */
public class ConfigManager {

    private final ConfigFile config;

    public ConfigManager(AgentPlugin plugin) {
        this.config = new ConfigFile(plugin, "config.yml");
    }


    public ConfigFile config() { return config; }

    public void reloadAll() { config.reload(); }
    public void saveAll()   { config.save(); }
}