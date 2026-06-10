package dev.cpvpevent.models;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class EventPlayer {

    private final UUID uuid;
    private final String name;
    private ItemStack[] savedInventory;
    private ItemStack[] savedArmor;
    private int kills;
    private boolean spectator;
    private String teamName;
    private long lastRekitTime;

    public EventPlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.kills = 0;
        this.spectator = false;
        this.teamName = null;
        this.lastRekitTime = 0;
    }

    public void saveInventory(Player player) {
        this.savedInventory = player.getInventory().getContents().clone();
        this.savedArmor = player.getInventory().getArmorContents().clone();
    }

    public void restoreInventory(Player player) {
        player.getInventory().setContents(savedInventory != null ? savedInventory : new ItemStack[36]);
        player.getInventory().setArmorContents(savedArmor != null ? savedArmor : new ItemStack[4]);
        player.updateInventory();
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public int getKills() { return kills; }
    public void addKill() { this.kills++; }
    public void setKills(int kills) { this.kills = kills; }
    public boolean isSpectator() { return spectator; }
    public void setSpectator(boolean spectator) { this.spectator = spectator; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public long getLastRekitTime() { return lastRekitTime; }
    public void setLastRekitTime(long lastRekitTime) { this.lastRekitTime = lastRekitTime; }
}
