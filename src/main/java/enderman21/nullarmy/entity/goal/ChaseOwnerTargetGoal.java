package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;

public class ChaseOwnerTargetGoal extends Goal {
   private static final int MEMORY = 600;
   private final NullWarrior warrior;
   private LivingEntity victim;

   public ChaseOwnerTargetGoal(NullWarrior warrior) {
      this.warrior = warrior;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   private LivingEntity ownerTarget() {
      Player owner = this.warrior.getOwner();
      if (owner != null
         && this.warrior.getMode() == NullWarrior.Mode.CHASE
         && this.warrior.getBehavior() != NullWarrior.Behavior.PASSIVE
         && this.warrior.getBehavior() != NullWarrior.Behavior.PACIFIST) {
         LivingEntity hit = owner.getLastHurtMob();
         if (hit != null && hit.isAlive() && hit != owner && hit.level() == this.warrior.level() && owner.tickCount - owner.getLastHurtMobTimestamp() <= 600) {
            return hit instanceof NullWarrior other && other.getOwner() == owner ? null : hit;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public boolean canUse() {
      this.victim = this.ownerTarget();
      return this.victim != null;
   }

   public boolean canContinueToUse() {
      return this.ownerTarget() == this.victim && this.victim != null;
   }

   public void start() {
      this.warrior.setTarget(this.victim);
   }

   public void stop() {
      if (this.warrior.getTarget() == this.victim) {
         this.warrior.setTarget(null);
      }

      this.victim = null;
   }
}
