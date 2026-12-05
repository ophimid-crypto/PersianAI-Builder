package ir.orimind.paibuilder.engine;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.ArrayDeque;
import java.util.Deque;

public class BuildEngine {
    private final MinecraftServer server;
    private final Deque<BuildJob> queue = new ArrayDeque<>();
    public int blocksPerTick = 150;

    public BuildEngine(MinecraftServer server) {
        this.server = server;
    }

    public synchronized void enqueue(BuildJob job) { queue.add(job); }
    public synchronized void pauseAll() { for (BuildJob j : queue) j.paused = true; }
    public synchronized void resumeAll() { for (BuildJob j : queue) j.paused = false; }
    public synchronized void cancelAll() { for (BuildJob j : queue) j.cancelled = true; queue.clear(); }
    public synchronized int queueSize() { return queue.size(); }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;

        BuildJob job;
        synchronized (this) { job = queue.peek(); }
        if (job == null || job.paused) return;
        if (job.cancelled) {
            synchronized (this) { queue.poll(); }
            return;
        }

        ServerLevel level = server.overworld();
        if (job.owner != null) {
            ServerPlayer p = server.getPlayerList().getPlayer(job.owner);
            if (p != null) level = p.serverLevel();
        }

        int n = 0;
        while (job.cursor < job.blocks.size() && n < blocksPerTick) {
            BuildJob.Op op = job.blocks.get(job.cursor++);
            op.previous = level.getBlockState(op.pos);
            level.setBlock(op.pos, op.state, 3);
            n++;
        }

        if (job.cursor >= job.blocks.size()) {
            synchronized (this) { queue.poll(); }
        }
    }
}
