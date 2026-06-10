package dev.cpvpevent.commands;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.gui.EventGUI;
import dev.cpvpevent.managers.EventManager;
import dev.cpvpevent.models.EventPlayer;
import dev.cpvpevent.models.EventState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EventCommand implements CommandExecutor, TabCompleter {

    private final CPVPEventPlugin plugin;
    private final EventGUI gui;

    public EventCommand(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        this.gui = new EventGUI(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "start" -> {
                if (!sender.hasPermission("cpvpevent.host")) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                if (plugin.getEventManager().isEventRunning()) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("event-already-running"));
                    return true;
                }
                plugin.getEventManager().startEvent(sender);
            }

            case "stop" -> {
                if (!sender.hasPermission("cpvpevent.host")) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                plugin.getEventManager().stopEvent(sender);
            }

            case "join" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.player")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                plugin.getEventManager().joinEvent(player);
            }

            case "leave" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                EventPlayer ep = plugin.getEventManager().getEventPlayers().get(player.getUniqueId());
                if (ep != null && ep.isSpectator()) {
                    plugin.getEventManager().leaveSpectate(player);
                } else {
                    plugin.getEventManager().leaveEvent(player);
                }
            }

            case "rekit" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                // Admins can rekit other players: /event rekit [player]
                if (args.length > 1 && sender.hasPermission("cpvpevent.host")) {
                    Player target = plugin.getServer().getPlayer(args[1]);
                    if (target == null) {
                        sender.sendMessage(plugin.getMessageUtil().format("&cPlayer not found."));
                        return true;
                    }
                    plugin.getKitManager().giveKit(target);
                    target.sendMessage(plugin.getMessageUtil().formatMessage("rekitted"));
                    sender.sendMessage(plugin.getMessageUtil().format("&aRekitted &e" + target.getName()));
                } else {
                    plugin.getEventManager().rekit(player);
                }
            }

            case "spectate", "spec" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.spectate")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                plugin.getEventManager().spectateEvent(player);
            }

            case "teams" -> {
                if (!sender.hasPermission("cpvpevent.host")) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                if (args.length > 1 && args[1].equalsIgnoreCase("auto")) {
                    plugin.getTeamManager().autoAssignTeams(plugin.getEventManager().getEventPlayers().values());
                    sender.sendMessage(plugin.getMessageUtil().format("&aAuto-assigned all players to teams!"));
                } else if (args.length > 1 && args[1].equalsIgnoreCase("reset")) {
                    plugin.getTeamManager().clearTeams();
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("teams-reset"));
                } else {
                    // Show teams
                    plugin.getTeamManager().getTeams().forEach((name, members) -> {
                        sender.sendMessage(plugin.getMessageUtil().format(name + " &7(" + members.size() + " players)"));
                    });
                }
            }

            case "gui" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.host")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                gui.openFor(player);
            }

            case "status" -> {
                EventManager em = plugin.getEventManager();
                sender.sendMessage(plugin.getMessageUtil().format("&8--- &b&lCPVP Event Status &8---"));
                sender.sendMessage(plugin.getMessageUtil().format("&7State: &e" + em.getState().name()));
                sender.sendMessage(plugin.getMessageUtil().format("&7Alive: &a" + em.getAliveCount()));
                sender.sendMessage(plugin.getMessageUtil().format("&7Spectators: &7" + em.getSpectatorCount()));
                sender.sendMessage(plugin.getMessageUtil().format("&7Arena Spawns: &e" + plugin.getArenaManager().getArenaSpawnCount()));
            }

            case "setarena" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.admin")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                int id = 1;
                if (args.length > 1) {
                    try { id = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
                }
                plugin.getArenaManager().setArenaSpawn(id, player.getLocation());
                player.sendMessage(plugin.getMessageUtil().formatMessage("arena-set", "{id}", String.valueOf(id)));
            }

            case "setkitroom" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.admin")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                plugin.getArenaManager().setKitRoom(player.getLocation());
                player.sendMessage(plugin.getMessageUtil().formatMessage("kitroom-set"));
            }

            case "setworldborder", "setwb" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.admin")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                // /event setworldborder center            - set center at your location
                // /event setworldborder size <start> <end> - set start/end size
                // /event setworldborder duration <seconds> - set shrink time
                if (args.length < 2) {
                    player.sendMessage(plugin.getMessageUtil().format("&eUsage:"));
                    player.sendMessage(plugin.getMessageUtil().format("  &e/event setwb center &8- &7Set border center to your location"));
                    player.sendMessage(plugin.getMessageUtil().format("  &e/event setwb size <start> <end> &8- &7e.g. /event setwb size 300 50"));
                    player.sendMessage(plugin.getMessageUtil().format("  &e/event setwb duration <seconds> &8- &7e.g. /event setwb duration 300"));
                    player.sendMessage(plugin.getMessageUtil().format("&7Current: &eStart=&f" + plugin.getWorldBorderManager().getInitialSize()
                            + " &eEnd=&f" + plugin.getWorldBorderManager().getFinalSize()
                            + " &eDuration=&f" + plugin.getWorldBorderManager().getShrinkDuration() + "s"));
                    return true;
                }
                switch (args[1].toLowerCase()) {
                    case "center" -> {
                        plugin.getWorldBorderManager().setCenter(player.getLocation());
                        player.sendMessage(plugin.getMessageUtil().format("&aWorld border center set to your location!"));
                    }
                    case "size" -> {
                        if (args.length < 4) {
                            player.sendMessage(plugin.getMessageUtil().format("&cUsage: /event setwb size <start> <end>"));
                            return true;
                        }
                        try {
                            double start = Double.parseDouble(args[2]);
                            double end = Double.parseDouble(args[3]);
                            plugin.getWorldBorderManager().setInitialSize(start);
                            plugin.getWorldBorderManager().setFinalSize(end);
                            player.sendMessage(plugin.getMessageUtil().format("&aBorder size set: &eStart=" + start + " &eEnd=" + end));
                        } catch (NumberFormatException e) {
                            player.sendMessage(plugin.getMessageUtil().format("&cInvalid numbers."));
                        }
                    }
                    case "duration" -> {
                        if (args.length < 3) {
                            player.sendMessage(plugin.getMessageUtil().format("&cUsage: /event setwb duration <seconds>"));
                            return true;
                        }
                        try {
                            long dur = Long.parseLong(args[2]);
                            plugin.getWorldBorderManager().setShrinkDuration(dur);
                            player.sendMessage(plugin.getMessageUtil().format("&aBorder shrink duration set to &e" + dur + "s"));
                        } catch (NumberFormatException e) {
                            player.sendMessage(plugin.getMessageUtil().format("&cInvalid number."));
                        }
                    }
                    default -> player.sendMessage(plugin.getMessageUtil().format("&cUnknown option. Use: center | size | duration"));
                }
            }

            case "placeholders", "ph" -> {
                sender.sendMessage(plugin.getMessageUtil().format("&8--- &b&lCPVPEvent TAB Placeholders &8---"));
                sender.sendMessage(plugin.getMessageUtil().format("&eUse these in TAB plugin config:"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_alive% &8- &7Number of alive players"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_spectators% &8- &7Number of spectators"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_total% &8- &7Total players in event"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_kills% &8- &7Your kill count"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_state% &8- &7Event state (IDLE/COUNTDOWN/RUNNING)"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top1_name% &8- &7Name of #1 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top1_kills% &8- &7Kills of #1 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top2_name% &8- &7Name of #2 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top2_kills% &8- &7Kills of #2 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top3_name% &8- &7Name of #3 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_top3_kills% &8- &7Kills of #3 killer"));
                sender.sendMessage(plugin.getMessageUtil().format("  &b%cpvpevent_team% &8- &7Your team color/name"));
                sender.sendMessage(plugin.getMessageUtil().format("&7These require PlaceholderAPI + CPVPEvent expansion."));
            }

            case "setlobby" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageUtil().formatMessage("player-only"));
                    return true;
                }
                if (!player.hasPermission("cpvpevent.admin")) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
                    return true;
                }
                plugin.getArenaManager().setLobby(player.getLocation());
                player.sendMessage(plugin.getMessageUtil().format("&aLobby location set!"));
            }

            default -> sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.getMessageUtil().format("&8--- &b&lCPVP Event Commands &8---"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event start &8- &7Start an event"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event stop &8- &7Stop the event"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event join &8- &7Join the event"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event leave &8- &7Leave the event"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event rekit &8- &7Get your kit again"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event spectate &8- &7Spectate the event"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event teams <auto|reset> &8- &7Manage teams"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event gui &8- &7Open the control GUI"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event status &8- &7View event status"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event setarena <id> &8- &7Set an arena spawn (stand at location)"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event setkitroom &8- &7Set kit room location"));
        sender.sendMessage(plugin.getMessageUtil().format("&e/event setlobby &8- &7Set lobby location"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("start", "stop", "join", "leave", "rekit", "spectate",
                            "teams", "gui", "status", "setarena", "setkitroom", "setlobby")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("teams")) {
            return Arrays.asList("auto", "reset").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
        }
        return List.of();
    }
}
