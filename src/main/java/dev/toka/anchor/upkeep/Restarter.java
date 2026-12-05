package dev.toka.anchor.upkeep;

import cn.nukkit.Player;
import cn.nukkit.network.protocol.TransferPacket;
import cn.nukkit.scheduler.Task;
import dev.toka.anchor.Main;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Restarts the server at the configured daily times, or after a delay an administrator asks for, with a countdown told to
 * everyone. If an address is configured the players are sent back to it as the server stops, so their game reconnects by itself;
 * without one the server simply stops. One second is the finest the countdown needs, so it checks once a second.
 */
public final class Restarter {
    private final Main plugin;
    private final List<LocalTime> times;
    private final ZoneId zone;
    private final Set<Integer> steps;
    private final String transferAddress;
    private final int transferPort;
    private Instant target;
    private long announced = -1;
    /** What an administrator said about the planned manual restart; null for the daily ones. */
    private String reason;
    private cn.nukkit.scheduler.TaskHandler task;

    public Restarter(Main plugin, List<LocalTime> times, ZoneId zone, Set<Integer> steps, String transferAddress, int transferPort) {
        this.plugin = plugin;
        this.times = times;
        this.zone = zone;
        this.steps = Set.copyOf(steps);
        this.transferAddress = transferAddress;
        this.transferPort = transferPort;
        this.target = RestartPlan.next(times, zone, Instant.now()).orElse(null);
    }

    public void start() {
        task = plugin.getServer().getScheduler().scheduleRepeatingTask(plugin, new Task() {
            @Override public void onRun(int tick) { tick(); }
        }, 20);
    }

    /** Ends the checking; a reload builds a new Restarter from the new settings. */
    public void shutdown() {
        if (task != null) task.cancel();
        task = null;
    }

    public ZoneId zone() { return zone; }

    /** The next restart, or empty when none is planned. */
    public synchronized Optional<Instant> target() { return Optional.ofNullable(target); }

    public synchronized void restartIn(long seconds) { restartIn(seconds, null); }

    /** Same with the reason that goes into the countdown (already cleaned, see RestartReason). */
    public synchronized void restartIn(long seconds, String reason) {
        this.reason = reason == null || reason.isBlank() ? null : reason;
        target = Instant.now().plusSeconds(Math.max(1, seconds));
        announced = -1;
    }

    /** Drops the planned restart and goes back to the daily times. */
    public synchronized void cancel() {
        target = RestartPlan.next(times, zone, Instant.now()).orElse(null);
        reason = null;
        announced = -1;
    }

    private synchronized void tick() {
        if (target == null) return;
        long left = RestartPlan.secondsLeft(target, Instant.now());
        if (left > 0) {
            // the listed moments go to the chat as a record and to the top of the screen; the last ten seconds are top only, every second
            boolean last = left <= 10;
            if ((last || steps.contains((int) Math.min(left, Integer.MAX_VALUE))) && left != announced) {
                announced = left;
                String span = plugin.duration(null, left);
                if (!last) { if (reason == null) plugin.broadcast("restart.countdown", span); else plugin.broadcast("restart.countdownWhy", span, reason);
                    plugin.discordChat(reason == null ? plugin.text(null, "restart.countdown", span) : plugin.text(null, "restart.countdownWhy", span, reason)); }
                if (reason == null) plugin.top("restart.top", plugin.duration(null, left)); else plugin.top("restart.topWhy", plugin.duration(null, left), reason);
            }
            return;
        }
        target = null;
        reason = null;
        plugin.log("scheduledRestart");
        plugin.broadcast("restart.now");
        // Stop on the next tick so the last message is sent first.
        plugin.getServer().getScheduler().scheduleDelayedTask(plugin, this::stop, 20);
    }

    private void stop() {
        if (!transferAddress.isBlank()) {
            for (Player player : plugin.getServer().getOnlinePlayers().values()) {
                TransferPacket packet = new TransferPacket();
                packet.address = transferAddress;
                packet.port = transferPort;
                player.dataPacket(packet);
            }
        }
        // Give the transfer packets a moment to leave before the network stops. The server only stops: bringing it back up is up to
        // whatever launched it (a service, a script).
        plugin.getServer().getScheduler().scheduleDelayedTask(plugin, () -> plugin.getServer().shutdown(), transferAddress.isBlank() ? 1 : 40);
    }
}
