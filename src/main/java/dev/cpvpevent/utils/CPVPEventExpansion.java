package dev.cpvpevent.utils;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * PlaceholderAPI expansion for CPVPEvent.
 *
 * Register this if PlaceholderAPI is on the server.
 * Provides the following placeholders for use in TAB, scoreboards, etc:
 *
 *   %cpvpevent_alive%          – alive player count
 *   %cpvpevent_spectators%     – spectator count
 *   %cpvpevent_total%          – total participants
 *   %cpvpevent_kills%          – the viewing player's kills
 *   %cpvpevent_state%          – IDLE / COUNTDOWN / RUNNING / ENDED
 *   %cpvpevent_top1_name%      – name of kill leader #1
 *   %cpvpevent_top1_kills%     – kill count of leader #1
 *   %cpvpevent_top2_name%
 *   %cpvpevent_top2_kills%
 *   %cpvpevent_top3_name%
 *   %cpvpevent_top3_kills%
 *   %cpvpevent_team%           – the viewing player's team name (colored)
 *   %cpvpevent_in_event%       – true / false
 *   %cpvpevent_is_spectator%   – true / false
 *   %cpvpevent_border_start%   – initial world border size
 *   %cpvpevent_border_end%     – final world border size
 */
public class CPVPEventExpansion {

    private final CPVPEventPlugin plugin;

    public CPVPEventExpansion(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Main resolve method. Called by the inner PAPI class below, or
     * you can call it directly if you handle PAPI registration yourself.
     */
    public String onPlaceholderRequest(Player player, String identifier) {
        var em = plugin.getEventManager();

        return switch (identifier.toLowerCase()) {
            case "alive" -> String.valueOf(em.getAliveCount());
            case "spectators" -> String.valueOf(em.getSpectatorCount());
            case "total" -> String.valueOf(em.getEventPlayers().size());
            case "state" -> em.getState().name();
            case "kills" -> {
                if (player == null) yield "0";
                EventPlayer ep = em.getEventPlayers().get(player.getUniqueId());
                yield ep != null ? String.valueOf(ep.getKills()) : "0";
            }
            case "in_event" -> {
                if (player == null) yield "false";
                yield String.valueOf(em.getEventPlayers().containsKey(player.getUniqueId()));
            }
            case "is_spectator" -> {
                if (player == null) yield "false";
                EventPlayer ep = em.getEventPlayers().get(player.getUniqueId());
                yield ep != null ? String.valueOf(ep.isSpectator()) : "false";
            }
            case "team" -> {
                if (player == null) yield "None";
                EventPlayer ep = em.getEventPlayers().get(player.getUniqueId());
                yield (ep != null && ep.getTeamName() != null) ? ep.getTeamName() : "None";
            }
            case "top1_name" -> getTopName(0);
            case "top1_kills" -> getTopKills(0);
            case "top2_name" -> getTopName(1);
            case "top2_kills" -> getTopKills(1);
            case "top3_name" -> getTopName(2);
            case "top3_kills" -> getTopKills(2);
            case "border_start" -> String.valueOf((int) plugin.getWorldBorderManager().getInitialSize());
            case "border_end" -> String.valueOf((int) plugin.getWorldBorderManager().getFinalSize());
            default -> null;
        };
    }

    private List<EventPlayer> getSortedAlive() {
        return plugin.getEventManager().getEventPlayers().values().stream()
                .filter(ep -> !ep.isSpectator())
                .sorted((a, b) -> b.getKills() - a.getKills())
                .toList();
    }

    private String getTopName(int index) {
        List<EventPlayer> sorted = getSortedAlive();
        return index < sorted.size() ? sorted.get(index).getName() : "---";
    }

    private String getTopKills(int index) {
        List<EventPlayer> sorted = getSortedAlive();
        return index < sorted.size() ? String.valueOf(sorted.get(index).getKills()) : "0";
    }

    /**
     * Inner class that extends PlaceholderAPI's PlaceholderExpansion.
     * Only instantiate this if PlaceholderAPI is present on the server.
     * The main plugin class checks for PAPI before registering.
     */
    public static class PAPIHook extends me.clip.placeholderapi.expansion.PlaceholderExpansion {

        private final CPVPEventExpansion expansion;
        private final CPVPEventPlugin plugin;

        public PAPIHook(CPVPEventPlugin plugin) {
            this.plugin = plugin;
            this.expansion = new CPVPEventExpansion(plugin);
        }

        @Override public String getIdentifier() { return "cpvpevent"; }
        @Override public String getAuthor() { return "CPVPEvent"; }
        @Override public String getVersion() { return plugin.getDescription().getVersion(); }
        @Override public boolean persist() { return true; }

        @Override
        public String onPlaceholderRequest(Player player, String params) {
            return expansion.onPlaceholderRequest(player, params);
        }
    }
}
