package dev.evicuo;

import org.bukkit.plugin.java.JavaPlugin;


public class AgentPlugin extends JavaPlugin {

    @Override
    public void onEnable(){
        getLogger().info("Hello world");
    }

}
