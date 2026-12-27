package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import enderman21.nullarmy.entity.ability.Ability;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;

/** Picks and runs the most useful active ability. */
public class AbilityGoal extends Goal {
    private final NullWarrior warrior;
    private final List<Ability> abilities;
    private final long[] readyAt;
    private Ability current;
    private int currentIndex;
    private boolean finished;

    public AbilityGoal(NullWarrior warrior, List<Ability> abilities) {
        this.warrior = warrior;
        this.abilities = abilities;
        this.readyAt = new long[abilities.size()];
        java.util.Arrays.fill(readyAt, -1L);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (warrior.eatingApple) return false;
        long now = warrior.level().getGameTime();
        float bestUtility = 0.0F;
        current = null;
        for (int i = 0; i < abilities.size(); i++) {
            Ability ability = abilities.get(i);
            if (ability.passive() || !ability.usable()) continue;
            if (readyAt[i] < 0L) readyAt[i] = now + ability.initialDelay();
            if (now < readyAt[i]) continue;
            float utility = ability.utility();
            if (utility > bestUtility) {
                bestUtility = utility;
                current = ability;
                currentIndex = i;
            }
        }
        return current != null;
    }

    @Override
    public boolean canContinueToUse() {
        return current != null && !finished && current.usable() && current.canContinue();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        finished = false;
        current.start();
    }

    @Override
    public void tick() {
        if (current != null && current.tick()) finished = true;
    }

    @Override
    public void stop() {
        if (current != null) {
            current.stop();
            readyAt[currentIndex] = warrior.level().getGameTime() + current.cooldownAfter();
        }
        current = null;
    }
}
