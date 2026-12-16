package dev.mitowlock.goal;

import dev.mitowlock.MitowLock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class GoalEntity extends BlockEntity {
    public GoalEntity(BlockPos pos, BlockState state) { super(MitowLock.GOAL_ENTITY.get(),pos,state); }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(10,0,10).expandTowards(0,8,0);
    }
}
