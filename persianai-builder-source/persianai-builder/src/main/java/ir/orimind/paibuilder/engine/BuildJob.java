package ir.orimind.paibuilder.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BuildJob {
    public static class Op {
        public BlockPos pos;
        public BlockState state;
        public BlockState previous;
    }

    public String description;
    public UUID owner;
    public List<Op> blocks = new ArrayList<>();
    public int cursor = 0;
    public volatile boolean paused = false;
    public volatile boolean cancelled = false;

    public BuildJob(String description) {
        this.description = description;
    }

    public void put(BlockPos pos, BlockState state) {
        Op op = new Op();
        op.pos = pos.immutable();
        op.state = state;
        blocks.add(op);
    }
}
