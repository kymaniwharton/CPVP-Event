package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.scheduler.BukkitTask;

public class WorldBorderManager {

    private final CPVPEventPlugin plugin;
    private BukkitTask shrinkTask;
    private World eventWorld;
    private double centerX, centerZ;
    private double initialSize;
    private double finalSize;
    private long shrinkDurationSeconds;

    public WorldBorderManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    private void loadConfig() {
        initialSize = plugin.getConfig().getDouble("worldborder.initial-size", 300.0);
        finalSize = plugin.getConfig().getDouble("worldborder.final-size", 50.0);
        shrinkDurationSeconds = plugin.getConfig().getLong("worldborder.shrink-duration-seconds", 300);
        centerX = plugin.getConfig().getDouble("worldborder.center-x", 0.0);
        centerZ = plugin.getConfig().getDouble("worldborder.center-z", 0.0);
        String worldName = plugin.getConfig().getString("worldborder.world", "world");
        eventWorld = Bukkit.getWorld(worldName);
    }

    /**
     * Called when the event starts. Sets the world border and begins shrinking.
     */
    public void startBorder(World world) {
        this.eventWorld = world;

        WorldBorder border = world.getWorldBorder();
        border.setCenter(centerX, centerZ);
        border.setSize(initialSize);
        border.setDamageAmount(0.5);
        border.setDamageBuffer(0.0);
        border.setWarningDistance(5);
        border.setWarningTime(15);

        // Smoothly shrink border over the configured duration
        border.setSize(finalSize, shrinkDurationSeconds);

        plugin.getMessageUtil().broadcast("worldborder-shrinking",
                "{time}", String.valueOf(shrinkDurationSeconds / 60));
    }

    /**
     * Reset the world border back to a large default when event ends.
     */
    public void resetBorder(World world) {
        if (world == null) return;
        WorldBorder border = world.getWorldBorder();
        border.setSize(60000000); // Minecraft default
        border.setCenter(0, 0);
        if (shrinkTask != null) {
            shrinkTask.cancel();
            shrinkTask = null;
        }
    }

    public void setCenter(Location location) {
        this.centerX = location.getX();
        this.centerZ = location.getZ();
        this.eventWorld = location.getWorld();

        plugin.getConfig().set("worldborder.center-x", centerX);
        plugin.getConfig().set("worldborder.center-z", centerZ);
        plugin.getConfig().set("worldborder.world", location.getWorld().getName());
        plugin.saveConfig();
    }

    public void setInitialSize(double size) {
        this.initialSize = size;
        plugin.getConfig().set("worldborder.initial-size", size);
        plugin.saveConfig();
    }

    public void setFinalSize(double size) {
        this.finalSize = size;
        plugin.getConfig().set("worldborder.final-size", size);
        plugin.saveConfig();
    }

    public void setShrinkDuration(long seconds) {
        this.shrinkDurationSeconds = seconds;
        plugin.getConfig().set("worldborder.shrink-duration-seconds", seconds);
        plugin.saveConfig();
    }

    public double getInitialSize() { return initialSize; }
    public double getFinalSize() { return finalSize; }
    public long getShrinkDuration() { return shrinkDurationSeconds; }
    public double getCenterX() { return centerX; }
    public double getCenterZ() { return centerZ; }
    public World getEventWorld() { return eventWorld; }
}
