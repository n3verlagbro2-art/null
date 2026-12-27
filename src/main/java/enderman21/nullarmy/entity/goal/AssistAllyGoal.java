package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class AssistAllyGoal extends Goal {
   private static final int THREAT_MEMORY = 100;
   private static final int UNSEEN_LIMIT = 200;
   private static final double UNSEEN_MIN_DIST = 12.0;
   private static final double DROP_RANGE = 48.0;
   private static final int PERIOD = 8;
   private final NullWarrior warrior;
   private int cooldown = 0;
   private int unseenTicks = 0;
   private LivingEntity found;

   public AssistAllyGoal(NullWarrior warrior) {
      this.warrior = warrior;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      if (!this.warrior.takesPartInGroupAggro()) {
         return false;
      } else if (--this.cooldown > 0) {
         return false;
      } else {
         this.cooldown = 8;
         this.keepOrDropTarget();
         if (this.warrior.getTarget() != null) {
            return false;
         } else {
            this.found = this.pick();
            return this.found != null;
         }
      }
   }

   public boolean canContinueToUse() {
      return false;
   }

   public void start() {
      this.warrior.setTarget(this.found);
      this.unseenTicks = 0;
      this.found = null;
   }

   private void keepOrDropTarget() {
      LivingEntity target = this.warrior.getTarget();
      if (target == null) {
         this.unseenTicks = 0;
      } else {
         double dist = this.warrior.distanceTo(target);
         if (target.isAlive() && !target.isRemoved() && target.level() == this.warrior.level() && this.warrior.canAttack(target) && !(dist > 48.0)) {
            if (this.warrior.hasLineOfSight(target)) {
               this.unseenTicks = 0;
            } else {
               this.unseenTicks += 8;
               if (this.unseenTicks > 200 && dist > 12.0) {
                  this.warrior.setTarget(null);
                  this.unseenTicks = 0;
               }
            }
         } else {
            this.warrior.setTarget(null);
            this.unseenTicks = 0;
         }
      }
   }

   private LivingEntity pick() {
      return SquadTactics.pick(this.warrior);
   }
}
