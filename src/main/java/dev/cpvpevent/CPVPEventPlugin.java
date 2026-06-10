package dev.cpvpevent;

import dev.cpvpevent.commands.EventCommand;
import dev.cpvpevent.commands.EventStatusCommand;
import dev.cpvpevent.listeners.EventListener;
import dev.cpvpevent.listeners.PlayerListener;
import dev.cpvpevent.managers.ArenaManager;
import dev.cpvpevent.managers.BlockDropManager;
import dev.cpvpevent.managers.EventManager;
import dev.cpvpevent.managers.KitManager;
import dev.cpvpevent.managers.ScoreboardManager;
import dev.cpvpevent.managers.TeamManager;
import dev.cpvpevent.managers.WorldBorderManager;
import dev.cpvpevent.utils.MessageUtil;
import org.bukkit.plugin.java.JavaPlugin;

public class CPVPEventPlugin extends JavaPlugin {

    private static CPVPEventPlugin instance;

    private EventManager eventManager;
    private KitManager kitManager;
    private ArenaManager arenaManager;
    private TeamManager teamManager;
    private ScoreboardManager scoreboardManager;
    private WorldBorderManager worldBorderManager;
    private BlockDropManager blockDropManager;
    private MessageUtil messageUtil;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        // Init utilities
        messageUtil = new MessageUtil(this);

        // Init managers
        arenaManager = new ArenaManager(this);
        kitManager = new KitManager(this);
        teamManager = new TeamManager(this);
        scoreboardManager = new ScoreboardManager(this);
        worldBorderManager = new WorldBorderManager(this);
        blockDropManager = new BlockDropManager(this); // self-registers as listener
        eventManager = new EventManager(this);

        // Register commands
        getCommand("event").setExecutor(new EventCommand(this));
        getCommand("eventstatus").setExecutor(new EventStatusCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new EventListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        getLogger().info("CPVPEvent has been enabled!");
    }

    @Override
    public void onDisable() {
        if (eventManager != null && eventManager.isEventRunning()) {
            eventManager.stopEvent(null);
        }
        getLogger().info("CPVPEvent has been disabled.");
    }

    public static CPVPEventPlugin getInstance() {
        return instance;
    }

    public EventManager getEventManager() { return eventManager; }
    public KitManager getKitManager() { return kitManager; }
    public ArenaManager getArenaManager() { return arenaManager; }
    public TeamManager getTeamManager() { return teamManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public WorldBorderManager getWorldBorderManager() { return worldBorderManager; }
    public BlockDropManager getBlockDropManager() { return blockDropManager; }
    public MessageUtil getMessageUtil() { return messageUtil; }
}
