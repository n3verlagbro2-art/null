package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.NullConfig;
import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class NullMeleeGoal extends MeleeAttackGoal {
   private static final double HOLD_RANGE = 6.0;
   private static final double GUARD_RANGE = 20.0;
   private final NullWarrior warrior;

   public NullMeleeGoal(NullWarrior warrior, double speed) {
      super(warrior, speed, true);
      this.warrior = warrior;
   }

   public boolean canUse() {
      return this.allowed() && super.canUse();
   }

   public boolean canContinueToUse() {
      return this.allowed() && super.canContinueToUse();
   }

   public void tick() {
      SquadTactics.rebalance(this.warrior);
      super.tick();
      LivingEntity target = this.warrior.getTarget();
      if (target != null
         && NullConfig.critHits
         && this.warrior.onGround()
         && !this.warrior.isInWater()
         && !this.warrior.isFallFlying()
         && !this.warrior.isPassenger()
         && this.warrior.distanceToSqr(target) <= 20.0) {
         this.warrior.getJumpControl().jump();
      }
   }

   private boolean allowed() {
      LivingEntity target = this.warrior.getTarget();
      return target != null && canEngage(this.warrior, target);
   }

   public static boolean canEngage(NullWarrior warrior, LivingEntity target) {
      return switch (warrior.getMode()) {
         case HOLD -> warrior.distanceToSqr(target) <= 36.0;
         case GUARD -> {
            BlockPos guard = warrior.getGuardPos();
            double range = 20.0;
            yield guard == null || guard.distToCenterSqr(target.position()) <= range * range;
         }
         default -> true;
      };
   }
}
