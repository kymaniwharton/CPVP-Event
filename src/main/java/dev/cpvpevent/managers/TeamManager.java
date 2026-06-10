package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;

public class TeamManager {

    private final CPVPEventPlugin plugin;
    private final Map<String, List<UUID>> teams = new HashMap<>();
    private List<String> teamNames;
    private Scoreboard scoreboard;

    public TeamManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        loadTeamNames();
    }

    private void loadTeamNames() {
        teamNames = plugin.getConfig().getStringList("teams.team-names");
        if (teamNames.isEmpty()) {
            teamNames = Arrays.asList("&cRed", "&9Blue", "&aGreen", "&eYellow");
        }
    }

    public void setupTeams(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
        teams.clear();
        for (String name : teamNames) {
            teams.put(name, new ArrayList<>());
            Team team = scoreboard.getTeam(stripColor(name));
            if (team == null) team = scoreboard.registerNewTeam(stripColor(name));
            team.prefix(LegacyComponentSerializer.legacyAmpersand().deserialize(name + " "));
            team.setAllowFriendlyFire(false);
        }
    }

    public void autoAssignTeams(Collection<EventPlayer> players) {
        // Clear all team assignments
        for (List<UUID> members : teams.values()) members.clear();

        List<EventPlayer> playerList = new ArrayList<>(players);
        Collections.shuffle(playerList);

        int teamCount = Math.min(teamNames.size(), plugin.getConfig().getInt("teams.max-teams", 4));
        int idx = 0;
        for (EventPlayer ep : playerList) {
            String team = teamNames.get(idx % teamCount);
            teams.get(team).add(ep.getUuid());
            ep.setTeamName(team);
            idx++;
        }
    }

    public void assignPlayerToTeam(Player player, String teamName, EventPlayer ep) {
        // Remove from old team
        for (List<UUID> members : teams.values()) members.remove(player.getUniqueId());
        teams.computeIfAbsent(teamName, k -> new ArrayList<>()).add(player.getUniqueId());
        ep.setTeamName(teamName);

        if (scoreboard != null) {
            Team team = scoreboard.getTeam(stripColor(teamName));
            if (team != null) team.addPlayer(player);
        }
    }

    public void removePlayerFromTeams(Player player) {
        for (List<UUID> members : teams.values()) members.remove(player.getUniqueId());
        if (scoreboard != null) {
            for (Team team : scoreboard.getTeams()) {
                team.removePlayer(player);
            }
        }
    }

    public String getPlayerTeam(UUID uuid) {
        for (Map.Entry<String, List<UUID>> entry : teams.entrySet()) {
            if (entry.getValue().contains(uuid)) return entry.getKey();
        }
        return null;
    }

    public List<String> getTeamNames() {
        return teamNames;
    }

    public Map<String, List<UUID>> getTeams() {
        return teams;
    }

    public int getTeamSize(String teamName) {
        List<UUID> members = teams.get(teamName);
        return members != null ? members.size() : 0;
    }

    public void clearTeams() {
        teams.clear();
        if (scoreboard != null) {
            for (Team team : new ArrayList<>(scoreboard.getTeams())) {
                team.unregister();
            }
        }
    }

    private String stripColor(String s) {
        return s.replaceAll("&[0-9a-fA-FrRkKlLmMnNoO]", "");
    }
}
