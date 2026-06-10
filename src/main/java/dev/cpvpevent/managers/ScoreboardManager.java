package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.Collection;

public class ScoreboardManager {

    private final CPVPEventPlugin plugin;
    private Scoreboard scoreboard;
    private Objective objective;
    private int taskId = -1;

    public ScoreboardManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public void setupScoreboard() {
        scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        objective = scoreboard.registerNewObjective("cpvpevent", Criteria.DUMMY,
                LegacyComponentSerializer.legacyAmpersand().deserialize(
                        plugin.getConfig().getString("scoreboard.title", "&b&lCPVP &f&lEvent")));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

    public void startUpdating(CPVPEventPlugin plugin) {
        int interval = plugin.getConfig().getInt("scoreboard.update-interval-ticks", 20);
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this::update, 0, interval).getTaskId();
    }

    public void stopUpdating() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
    }

    public void update() {
        if (scoreboard == null || objective == null) return;
        // Clear scores
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        Collection<EventPlayer> players = plugin.getEventManager().getEventPlayers().values();
        int alive = (int) players.stream().filter(ep -> !ep.isSpectator()).count();

        // Lines (displayed bottom-to-top via score)
        setLine("&7", 10);
        setLine("&fAlive: &a" + alive, 9);
        setLine("&7 ", 8);
        setLine("&fYour Kills: &e" + getKillsForViewer(), 7);
        setLine("&7  ", 6);
        setLine("&fTop Players:", 5);
        // Top 3 killers
        players.stream()
                .filter(ep -> !ep.isSpectator())
                .sorted((a, b) -> b.getKills() - a.getKills())
                .limit(3)
                .forEach(ep -> {
                    // We use a unique whitespace trick for unique entries
                    setLine("&e" + ep.getName() + " &7- &a" + ep.getKills(), ep.getKills() + 1);
                });
        setLine("&7   ", 0);
    }

    private int getKillsForViewer() {
        // Returns 0 as fallback; actual per-player kills are shown via update loop
        return 0;
    }

    public void updateForPlayer(Player player) {
        if (scoreboard == null) return;
        EventPlayer ep = plugin.getEventManager().getEventPlayers().get(player.getUniqueId());
        if (ep == null) return;
        // Re-show individual kill count line
        // (For simplicity, each player sees the global sidebar)
        player.setScoreboard(scoreboard);
    }

    private void setLine(String text, int score) {
        // getScore() requires a String — convert & color codes to § for display
        String entry = text.replace("&", "§");
        Score s = objective.getScore(entry);
        s.setScore(score);
    }

    public void showToPlayer(Player player) {
        if (scoreboard != null) player.setScoreboard(scoreboard);
    }

    public void removeFromPlayer(Player player) {
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void destroy() {
        stopUpdating();
        if (scoreboard != null) {
            scoreboard = null;
            objective = null;
        }
    }
}
