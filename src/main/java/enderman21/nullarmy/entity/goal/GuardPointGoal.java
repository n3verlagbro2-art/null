package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

public class GuardPointGoal extends Goal {
    private final NullWarrior warrior;
    private final double speed;

    public GuardPointGoal(NullWarrior warrior, double speed) {
        this.warrior = warrior;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        BlockPos post = warrior.getGuardPos();
        return warrior.getMode() == NullWarrior.Mode.GUARD && warrior.getTarget() == null
                && post != null && post.distToCenterSqr(warrior.position()) > 6.25;
    }

    @Override
    public void start() {
        BlockPos post = warrior.getGuardPos();
        warrior.getNavigation().moveTo(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, speed);
    }

    @Override
    public boolean canContinueToUse() {
        return warrior.getMode() == NullWarrior.Mode.GUARD && !warrior.getNavigation().isDone();
    }
}
