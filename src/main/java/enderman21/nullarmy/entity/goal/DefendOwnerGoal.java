package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

public class DefendOwnerGoal extends TargetGoal {
   private final NullWarrior warrior;
   private final boolean attackersOfOwner;
   private LivingEntity candidate;
   private int lastTimestamp;

   public DefendOwnerGoal(NullWarrior warrior, boolean attackersOfOwner) {
      super(warrior, false);
      this.warrior = warrior;
      this.attackersOfOwner = attackersOfOwner;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      Player owner = this.warrior.getOwner();
      if (owner != null && this.warrior.getBehavior() != NullWarrior.Behavior.PASSIVE && this.warrior.getBehavior() != NullWarrior.Behavior.PACIFIST) {
         this.candidate = this.attackersOfOwner ? owner.getLastHurtByMob() : owner.getLastHurtMob();
         int timestamp = this.attackersOfOwner ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
         return timestamp != this.lastTimestamp && this.candidate != null && this.canAttack(this.candidate, TargetingConditions.DEFAULT);
      } else {
         return false;
      }
   }

   public void start() {
      this.warrior.setTarget(this.candidate);
      Player owner = this.warrior.getOwner();
      if (owner != null) {
         this.lastTimestamp = this.attackersOfOwner ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
      }

      super.start();
   }
}
