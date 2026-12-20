package dev.toka.anchor.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParamType;
import cn.nukkit.command.data.CommandParameter;
import dev.toka.anchor.Main;
import dev.toka.anchor.run.PendingRuns;
import dev.toka.anchor.upkeep.Readable;
import dev.toka.anchor.upkeep.RestartPlan;
import dev.toka.anchor.upkeep.RestartReason;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** /anchor: help for everything in tokaAnchor, its status, and the upkeep commands (restart, clean, maintenance). */
public final class AnchorCommand extends Command {
    private final Main plugin;
    private final HelpPages help;
    private final AdminMenu menu;
    private final java.util.Map<BanCommand.Kind, BanCommand> banCommands;

    public AnchorCommand(Main plugin, dev.toka.anchor.ban.BanService bans, BanActions actions, java.util.Map<BanCommand.Kind, BanCommand> banCommands) {
        super("anchor", plugin.text(null, "desc.anchor"), "/anchor help");
        this.plugin = plugin;
        setPermission("tokaanchor.use;tokaanchor.ban;tokaanchor.admin");
        getCommandParameters().clear();
        addCommandParameters("help", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"help"})), CommandParameter.newType("page", true, CommandParamType.INT)});
        addCommandParameters("admin", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"admin"}))});
        addCommandParameters("reload", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"reload"}))});
        addCommandParameters("access", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"access"})), CommandParameter.newEnum("mode", unique(new String[]{"open", "linked"}))});
        addCommandParameters("ban", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"ban"})), CommandParameter.newType("player", CommandParamType.TARGET),
                CommandParameter.newEnum("length", unique(dev.toka.anchor.ban.Span.PRESETS)), CommandParameter.newType("reason", CommandParamType.MESSAGE)});
        addCommandParameters("banTimed", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"ban"})), CommandParameter.newType("player", CommandParamType.TARGET),
                CommandParameter.newType("length", CommandParamType.STRING), CommandParameter.newType("reason", CommandParamType.MESSAGE)});
        addCommandParameters("banForever", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"ban"})), CommandParameter.newType("player", CommandParamType.TARGET),
                CommandParameter.newType("reason", CommandParamType.MESSAGE)});
        addCommandParameters("unban", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"unban", "link"})), CommandParameter.newType("player", CommandParamType.TARGET)});
        addCommandParameters("list", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"list"})), CommandParameter.newType("page", true, CommandParamType.INT)});
        addCommandParameters("status", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"status"}))});
        addCommandParameters("restartIn", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"restart"})), CommandParameter.newType("seconds", CommandParamType.INT)});
        // The reason is free text; the common ones are offered as a list in a second form.
        addCommandParameters("restartWhy", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"restart"})), CommandParameter.newType("seconds", CommandParamType.INT),
                CommandParameter.newType("reason", true, CommandParamType.MESSAGE)});
        addCommandParameters("restartPick", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"restart"})), CommandParameter.newType("seconds", CommandParamType.INT),
                CommandParameter.newEnum("reason", true, unique(new String[]{plugin.text(null, "restart.reason.update"), plugin.text(null, "restart.reason.maintenance"), plugin.text(null, "restart.reason.fix")}))});
        addCommandParameters("reloadIn", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"reload"})), CommandParameter.newType("seconds", CommandParamType.INT),
                CommandParameter.newType("reason", true, CommandParamType.MESSAGE)});
        addCommandParameters("reloadCancel", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"reload"})), CommandParameter.newEnum("what", unique(new String[]{"cancel", "plan"}))});
        addCommandParameters("restartOther", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"restart"})), CommandParameter.newEnum("what", unique(new String[]{"cancel", "status", "plan"}))});
        addCommandParameters("clean", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"clean"})), CommandParameter.newType("seconds", true, cn.nukkit.command.data.CommandParamType.INT)});
        addCommandParameters("cleanCancel", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"clean"})), CommandParameter.newEnum("cancel", unique(new String[]{"cancel"}))});
        addCommandParameters("kill", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"kill"})), CommandParameter.newType("player", CommandParamType.TARGET)});
        addCommandParameters("run", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"run"})), CommandParameter.newType("player", CommandParamType.TARGET),
                CommandParameter.newType("command", CommandParamType.RAWTEXT)});
        addCommandParameters("runList", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"run"})), CommandParameter.newEnum("what", unique(new String[]{"list"})), CommandParameter.newType("player", true, CommandParamType.TARGET)});
        addCommandParameters("runCancel", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"run"})), CommandParameter.newEnum("what", unique(new String[]{"cancel"})), CommandParameter.newType("player", CommandParamType.TARGET)});
        addCommandParameters("maintenance", new CommandParameter[]{CommandParameter.newEnum("action", unique(new String[]{"maintenance"})),
                CommandParameter.newEnum("state", unique(new String[]{"on", "off"})), CommandParameter.newType("message", true, CommandParamType.MESSAGE)});
        this.banCommands = banCommands;
        help = new HelpPages("anchor", List.of(
                new HelpPages.Section("basics", null, List.of("helpCmd")),
                new HelpPages.Section("ban", "tokaanchor.ban", List.of("b", "bTimed", "ub", "list", "status", "fallback")),
                new HelpPages.Section("link", "tokaanchor.ban", List.of("link", "linkRule")),
                new HelpPages.Section("upkeep", "tokaanchor.admin", List.of("restart", "restartStatus", "restartCancel", "reloadPlan", "clean", "maintenance", "kill", "run", "runList", "runCancel", "access", "reload")),
                new HelpPages.Section("settings", "tokaanchor.admin", List.of("accessCfg", "enterPerm", "keepmode", "cleanCfg", "afkCfg", "restartCfg", "maintCfg")),
                new HelpPages.Section("perms", "tokaanchor.admin", List.of("permList"))), plugin::text);
        menu = new AdminMenu(plugin, bans, actions, this, help);
    }

    public Ui ui() { return menu.ui(); }

    private void send(CommandSender to, String key, Object... args) { to.sendMessage(plugin.text(to, key, args)); }

    private boolean admin(CommandSender sender) {
        if (sender.hasPermission("tokaanchor.admin")) return true;
        send(sender, "cmd.denied");
        return false;
    }

    @Override public boolean execute(CommandSender sender, String label, String[] args) {
        if (!testPermissionSilent(sender)) { send(sender, "cmd.denied"); return true; }
        if (args.length == 0) {
            send(sender,"entry.description");
            send(sender,"entry.help");
            if (sender instanceof cn.nukkit.Player && (sender.hasPermission("tokaanchor.admin"))) send(sender,"entry.admin");
            return true;
        }
        String action = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (action) {
            case "ban", "unban", "list", "link" -> {
                var kind = switch (action) { case "ban" -> BanCommand.Kind.BAN; case "unban" -> BanCommand.Kind.LIFT; case "list" -> BanCommand.Kind.LIST; default -> BanCommand.Kind.LINK; };
                banCommands.get(kind).execute(sender, label, Arrays.copyOfRange(args, 1, args.length));
            }
            case "reload" -> {
                if (!admin(sender)) break;
                if (args.length > 1) { reloadPlugins(sender, args); break; }
                { plugin.reload(); plugin.log("reloaded"); send(sender, "reload.done"); } }
            case "access" -> { if (admin(sender)) access(sender, args.length > 1 ? args[1] : ""); }
            case "admin" -> {
                if (!admin(sender)) break;
                if (args.length != 1) { send(sender,"entry.help"); break; }
                if (sender instanceof Player player) menu.open(player); else send(sender,"entry.playerOnly");
            }
            case "help" -> help.show(sender, args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new String[0]);
            case "status" -> {
                if (!sender.hasPermission("tokaanchor.ban")) { send(sender, "cmd.denied"); break; }
                send(sender, "status", Readable.number(plugin.bans().book().list(System.currentTimeMillis()).size()), Readable.number(plugin.bans().sightings().snapshot().size()));
            }
            case "restart" -> { if (admin(sender)) restart(sender, args); }
            case "clean" -> { if (admin(sender)) clean(sender, args); }
            case "kill" -> { if (admin(sender)) kill(sender, args); }
            case "run" -> {
                if (!admin(sender)) break;
                String[] rest = Arrays.copyOfRange(args, 1, args.length);
                if (rest.length >= 1 && rest.length <= 2 && rest[0].equalsIgnoreCase("list")) runList(plugin, sender, rest.length > 1 ? rest[1] : null);
                else if (rest.length == 2 && rest[0].equalsIgnoreCase("cancel")) runCancel(plugin, sender, rest[1]);
                else runAs(plugin, sender, rest);
            }
            case "maintenance" -> { if (admin(sender)) maintenance(sender, args); }
            default -> send(sender, "cmd.usage");
        }
        return true;
    }

    /** Switches the login rule while the server runs and keeps it in config.yml. */
    void access(CommandSender sender, String mode) {
        if (!mode.equalsIgnoreCase("open") && !mode.equalsIgnoreCase("linked")) { send(sender, "access.usage"); return; }
        try {
            plugin.setAccessMode(mode.equalsIgnoreCase("linked"));
            plugin.log("accessMode", sender.getName(), mode.toLowerCase(Locale.ROOT));
            send(sender, "access.set", mode.toLowerCase(Locale.ROOT));
        } catch (java.io.IOException failure) {
            send(sender, "cmd.failed", failure.getMessage());
        }
    }

    /** /anchor reload <seconds> [reason] plans a reload of all plugins; /anchor reload cancel drops it. */
    void reloadPlugins(CommandSender sender, String[] args) {
        var planned = plugin.pluginReload();
        if (args[1].equalsIgnoreCase("cancel")) {
            if (!planned.cancel()) { send(sender, "reload.none"); return; }
            plugin.log("reloadCancelled", sender.getName());
            plugin.broadcast("reload.cancelled");
            plugin.discordChat(plugin.text(null, "reload.discordCancelled"));
            return;
        }
        long seconds;
        if (args[1].equalsIgnoreCase("plan")) seconds = plugin.defaultNotice();
        else try { seconds = Long.parseLong(args[1]); } catch (NumberFormatException notANumber) { send(sender, "reload.usage"); return; }
        if (seconds < 1 || seconds > 3600) { send(sender, "reload.usage"); return; }
        String reason = RestartReason.orDefault(String.join(" ", Arrays.copyOfRange(args, 2, args.length)), plugin.text(null, "reload.reasonDefault"));
        plugin.log("reloadPlanned", sender.getName(), Readable.number(seconds));
        planned.planIn(seconds, reason);
        send(sender, "reload.set", Readable.number(seconds));
    }

    void restart(CommandSender sender, String[] args) {
        var restarter = plugin.restarter();
        if (restarter == null) { send(sender, "restart.off"); return; }
        String what = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "status";
        switch (what) {
            case "status" -> restarter.target().ifPresentOrElse(t -> {
                long left = RestartPlan.secondsLeft(t, Instant.now());
                send(sender, "restart.next", Main.restartTime(t, restarter.zone()));
                send(sender, "restart.in", plugin.duration(sender, left), Readable.number(left));
            }, () -> send(sender, "restart.none"));
            case "cancel" -> {
                restarter.cancel();
                plugin.log("restartCancelled", sender.getName());
                plugin.discord(plugin.text(null, "restart.discordCancelled"));
                plugin.discordChat(plugin.text(null, "restart.discordCancelled"));
                send(sender, "restart.cancelled");
            }
            default -> {
                long seconds;
                if (what.equals("plan")) seconds = plugin.defaultNotice();
                else try { seconds = Long.parseLong(what); } catch (NumberFormatException notANumber) { send(sender, "cmd.usage"); return; }
                if (seconds < 1 || seconds > 86_400) { send(sender, "cmd.usage"); return; }
                String reason = RestartReason.orDefault(String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length)), plugin.text(null, "restart.reason.default"));
                restarter.restartIn(seconds, reason);
                plugin.log("restartPlanned", sender.getName(), Readable.number(seconds));
                plugin.discord(plugin.text(null, "restart.discordPlanned", plugin.duration(null, seconds), reason));
                plugin.discordChat(plugin.text(null, "restart.discordPlanned", plugin.duration(null, seconds), reason));
                send(sender, "restart.set", Readable.number(seconds));
            }
        }
    }

    private void kill(CommandSender sender, String[] args) {
        Player target = args.length < 2 ? null : plugin.getServer().getPlayerExact(args[1]);
        if (target == null) { send(sender, "run.noPlayer"); return; }
        target.kill();
        plugin.log("killed", sender.getName(), target.getName());
        send(sender, "kill.done", target.getName());
    }

    /** Carries a command out as an online player: the administrator's way of doing for someone what only they can do. */
    static void runAs(Main plugin, CommandSender sender, String[] args) {
        if (args.length < 2) { sender.sendMessage(plugin.text(sender, "run.usage")); return; }
        Player target = plugin.getServer().getPlayer(args[0]);
        String command = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        if (target == null) { queue(plugin, sender, args[0], command); return; }
        plugin.log("ranAs", sender.getName(), target.getName(), command);
        sender.sendMessage(plugin.text(sender, "run.done", target.getName(), command));
        plugin.getServer().dispatchCommand(target, command);
    }

    /** The player is offline: keeps the command for their next login when they are known to tokaProfiles. */
    private static void queue(Main plugin, CommandSender sender, String name, String command) {
        java.util.UUID id = plugin.knownPlayer(name);
        if (id == null) { sender.sendMessage(plugin.text(sender, "run.noPlayer")); return; }
        long now = System.currentTimeMillis();
        var added = plugin.pendingRuns().add(id, name, new PendingRuns.Entry(command, sender.getName(), now), now);
        switch (added.result()) {
            case TOO_LONG -> sender.sendMessage(plugin.text(sender, "run.tooLong", Readable.number(plugin.getConfig().getInt("run.queue.max-length", 256))));
            case FULL -> sender.sendMessage(plugin.text(sender, "run.full", name, Readable.number(plugin.getConfig().getInt("run.queue.max-per-player", 10))));
            case QUEUED -> {
                plugin.log("queued", sender.getName(), name, command);
                sender.sendMessage(plugin.text(sender, "run.queued", name, command, Readable.number(added.waiting())));
            }
        }
    }

    /** /anchor run list [player]: who has commands waiting, or one player's commands with their age. */
    static void runList(Main plugin, CommandSender sender, String name) {
        var all = plugin.pendingRuns().snapshot();
        long now = System.currentTimeMillis();
        if (name == null) {
            if (all.isEmpty()) { sender.sendMessage(plugin.text(sender, "run.list.none")); return; }
            sender.sendMessage(plugin.text(sender, "run.list.head", Readable.number(all.size())));
            all.values().stream().sorted(java.util.Comparator.comparing(q -> q.name().toLowerCase(Locale.ROOT))).forEach(queue ->
                    sender.sendMessage(plugin.text(sender, "run.list.row", queue.name(), Readable.number(queue.entries().size()), age(plugin, sender, queue.entries().get(0).at(), now))));
            return;
        }
        java.util.UUID id = runTarget(plugin, name);
        var queue = id == null ? null : all.get(id);
        if (queue == null || queue.entries().isEmpty()) { sender.sendMessage(plugin.text(sender, "run.list.empty", name)); return; }
        sender.sendMessage(plugin.text(sender, "run.list.player", queue.name(), Readable.number(queue.entries().size())));
        int number = 1;
        for (var entry : queue.entries())
            sender.sendMessage(plugin.text(sender, "run.list.entry", number++, entry.command(), entry.by(), age(plugin, sender, entry.at(), now)));
    }

    /** /anchor run cancel &lt;player&gt;: drops everything waiting for that player. */
    static void runCancel(Main plugin, CommandSender sender, String name) {
        java.util.UUID id = runTarget(plugin, name);
        int dropped = id == null ? 0 : plugin.pendingRuns().cancel(id);
        if (dropped == 0) { sender.sendMessage(plugin.text(sender, "run.list.empty", name)); return; }
        plugin.log("queueCancelled", sender.getName(), name, Readable.number(dropped));
        sender.sendMessage(plugin.text(sender, "run.cancelled", name, Readable.number(dropped)));
    }

    /** The account a typed name means: one with a queue under that name, an online player, or one tokaProfiles knows. May be null. */
    private static java.util.UUID runTarget(Main plugin, String name) {
        var queued = plugin.pendingRuns().find(name);
        if (queued.isPresent()) return queued.get();
        Player online = plugin.getServer().getPlayerExact(name);
        return online != null ? online.getUniqueId() : plugin.knownPlayer(name);
    }

    private static String age(Main plugin, CommandSender sender, long at, long now) { return plugin.duration(sender, Math.max(0, now - at) / 1000); }

    void clean(CommandSender sender, String[] args) {
        var countdown = plugin.cleanCountdown();
        if (args.length > 1 && args[1].equalsIgnoreCase("cancel")) {
            if (!countdown.cancel()) send(sender, "clean.none");
            return;
        }
        int seconds = 0;
        if (args.length > 1) {
            try { seconds = Integer.parseInt(args[1]); } catch (NumberFormatException bad) { send(sender, "cmd.usage"); return; }
        }
        if (!countdown.start(seconds)) send(sender, "clean.already");
    }

    void maintenance(CommandSender sender, String[] args) {
        if (args.length < 2) { send(sender, "cmd.usage"); return; }
        var mode = plugin.maintenanceMode();
        boolean on = args[1].equalsIgnoreCase("on");
        if (!on && !args[1].equalsIgnoreCase("off")) { send(sender, "cmd.usage"); return; }
        mode.set(on, args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : null);
        plugin.log(on ? "maintenanceOn" : "maintenanceOff", sender.getName());
        if (on) {
            for (Player player : plugin.getServer().getOnlinePlayers().values())
                if (player != sender && !player.hasPermission("tokaanchor.admin") && !mode.admits(player.getName())) player.kick(plugin.text(player, "maintenance.kick", mode.message()), false);
            send(sender, "maintenance.on");
        } else {
            send(sender, "maintenance.off");
        }
    }

    /** The client merges enums by name, so the name is made from the values. */
    private static cn.nukkit.command.data.CommandEnum unique(String... values) {
        return new cn.nukkit.command.data.CommandEnum("toka_" + String.join("_", values), values);
    }
}
