package dev.evicuo;

import org.bukkit.plugin.java.JavaPlugin;

import java.net.http.WebSocket;

public class AgentPlugin extends JavaPlugin implements WebSocket.Listener {

    @Override
    public void onEnable(){
        this.getServer().getLogger().info("Hello World");
    }

}
