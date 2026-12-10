package dev.evicuo.agent;

import org.springframework.web.socket.WebSocketSession;

/**
 * Represents the single agent connected to the panel
 * Singleton enum - only one client should ever have a websocket with the panel
 * Validation and assigning values for this agent occurs in <code>panel.src.main.java.dev.evicuo.agent.AgentConnectionHandshake</code>
 */
public enum Agent{
    /**
     * The agent instance
     */
    INSTANCE;

    private int protocolVersion;
    private String token;
    private WebSocketSession session;

    /*
            Getters and Setters
     */

    /**
     * Get the protocol version of the connected agent.
     * @return Protocol version of connnected agent.
     */
    public int getProtocolVersion() {
        return protocolVersion;
    }

    /**
     * Sets the protocol version of the connected agent
     * @param protocolVersion Protocol version of connected agent.
     */
    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    /**
     * Get the token of the connected agent.
     * @return Token of connected agent.
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the token of the connected agent
     * @param token Token of connected agent.
     */
    public void setToken(String token) {
        this.token = token;
    }


    public WebSocketSession getSession() {
        return session;
    }

    public void setSession(WebSocketSession session) {
        this.session = session;
    }

    /**
     * Reset values for the agent instance.
     * Called upon the disconnection of a <bold>valid</bold> agent
     */
    public void validAgentDisconnect(){
        protocolVersion = 0;
        String token = null;
        session = null;
    }



}
