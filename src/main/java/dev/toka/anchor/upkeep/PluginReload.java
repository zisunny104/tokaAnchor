package dev.toka.anchor.upkeep;

import dev.toka.anchor.Main;
import java.time.Instant;

/**
 * A plugin reload an administrator plans: told at once, again at 60, 30 and 10 seconds (the last ten at the top of the screen
 * only), in the game and in the Discord chat, and then the server reloads its plugins, like the console command "reload".
 */
public final class PluginReload {
    private final Main plugin;
    private Instant target;
    private String reason = "";
    private long announced = -1;
    private cn.nukkit.scheduler.TaskHandler task;

    public PluginReload(Main plugin) { this.plugin = plugin; }

    /** Plans the reload; a plan that is already there is replaced. */
    public synchronized void planIn(long seconds, String reason) {
        this.reason = reason;
        this.target = Instant.now().plusSeconds(Math.max(1, seconds));
        this.announced = -1;
        if (task == null) task = plugin.getServer().getScheduler().scheduleRepeatingTask(plugin, new cn.nukkit.scheduler.Task() {
            @Override public void onRun(int tick) { tick(); }
        }, 20);
        String span = plugin.duration(null, seconds);
        plugin.broadcast("reload.planned", span, reason);
        plugin.discordChat(plugin.text(null, "reload.discordPlanned", span, reason));
    }

    /** True when a plan was dropped. */
    public synchronized boolean cancel() {
        boolean had = target != null;
        target = null;
        if (task != null) task.cancel();
        task = null;
        return had;
    }

    public synchronized boolean planned() { return target != null; }

    private synchronized void tick() {
        if (target == null) return;
        long left = RestartPlan.secondsLeft(target, Instant.now());
        if (left > 0) {
            boolean last = left <= 10;
            if ((last || left == 60 || left == 30) && left != announced) {
                announced = left;
                String span = plugin.duration(null, left);
                if (!last || left == 10) {
                    plugin.broadcast("reload.countdown", span, reason);
                    plugin.discordChat(plugin.text(null, "reload.countdown", span, reason));
                }
                plugin.top("reload.top", span, reason);
            }
            return;
        }
        target = null;
        if (task != null) task.cancel();
        task = null;
        plugin.broadcast("reload.now");
        plugin.discordChat(plugin.text(null, "reload.now"));
        // On a later tick, so the last notices leave first; this is what the console command "reload" does, on the main thread
        plugin.getServer().getScheduler().scheduleDelayedTask(plugin, () -> plugin.getServer().reload(), 40);
    }
}
