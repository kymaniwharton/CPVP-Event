package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArenaManager {

    private final CPVPEventPlugin plugin;
    private final Map<Integer, Location> arenaSpawns = new HashMap<>();
    private Location kitRoomLocation;
    private Location lobbyLocation;

    public ArenaManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        loadLocations();
    }

    private void loadLocations() {
        ConfigurationSection arenas = plugin.getConfig().getConfigurationSection("arenas");
        if (arenas != null) {
            for (String key : arenas.getKeys(false)) {
                try {
                    int id = Integer.parseInt(key);
                    Location loc = deserializeLocation(arenas.getConfigurationSection(key));
                    if (loc != null) arenaSpawns.put(id, loc);
                } catch (NumberFormatException ignored) {}
            }
        }

        ConfigurationSection kitRoom = plugin.getConfig().getConfigurationSection("kit-room");
        if (kitRoom != null) {
            kitRoomLocation = deserializeLocation(kitRoom);
        }

        ConfigurationSection lobby = plugin.getConfig().getConfigurationSection("lobby");
        if (lobby != null) {
            lobbyLocation = deserializeLocation(lobby);
        }
    }

    public void setArenaSpawn(int id, Location location) {
        arenaSpawns.put(id, location);
        saveLocation("arenas." + id, location);
        plugin.saveConfig();
    }

    public void setKitRoom(Location location) {
        this.kitRoomLocation = location;
        saveLocation("kit-room", location);
        plugin.saveConfig();
    }

    public void setLobby(Location location) {
        this.lobbyLocation = location;
        saveLocation("lobby", location);
        plugin.saveConfig();
    }

    public Location getArenaSpawn(int id) {
        return arenaSpawns.get(id);
    }

    public List<Location> getAllArenaSpawns() {
        return new ArrayList<>(arenaSpawns.values());
    }

    public int getArenaSpawnCount() {
        return arenaSpawns.size();
    }

    public Location getKitRoomLocation() {
        return kitRoomLocation;
    }

    public Location getLobbyLocation() {
        return lobbyLocation;
    }

    public boolean hasArenas() {
        return !arenaSpawns.isEmpty();
    }

    public boolean hasKitRoom() {
        return kitRoomLocation != null;
    }

    private void saveLocation(String path, Location loc) {
        plugin.getConfig().set(path + ".world", loc.getWorld().getName());
        plugin.getConfig().set(path + ".x", loc.getX());
        plugin.getConfig().set(path + ".y", loc.getY());
        plugin.getConfig().set(path + ".z", loc.getZ());
        plugin.getConfig().set(path + ".yaw", loc.getYaw());
        plugin.getConfig().set(path + ".pitch", loc.getPitch());
    }

    private Location deserializeLocation(ConfigurationSection section) {
        if (section == null) return null;
        String worldName = section.getString("world");
        if (worldName == null) return null;
        World world = plugin.getServer().getWorld(worldName);
        if (world == null) return null;
        double x = section.getDouble("x");
        double y = section.getDouble("y");
        double z = section.getDouble("z");
        float yaw = (float) section.getDouble("yaw");
        float pitch = (float) section.getDouble("pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }
}
