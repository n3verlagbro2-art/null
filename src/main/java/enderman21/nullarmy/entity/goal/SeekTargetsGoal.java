package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.NullConfig;
import enderman21.nullarmy.entity.NullWarrior;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public class SeekTargetsGoal extends Goal {
   private final NullWarrior warrior;
   private LivingEntity found;
   private int cooldown;

   public SeekTargetsGoal(NullWarrior warrior) {
      this.warrior = warrior;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      NullWarrior.Behavior behavior = this.warrior.getBehavior();
      if ((behavior == NullWarrior.Behavior.AGGRESSIVE || behavior == NullWarrior.Behavior.RAID)
         && this.warrior.getMode() != NullWarrior.Mode.HOLD
         && this.warrior.getTarget() == null) {
         if (--this.cooldown > 0) {
            return false;
         } else {
            this.cooldown = 15;
            List<LivingEntity> candidates = this.warrior
               .level()
               .getEntitiesOfClass(LivingEntity.class, this.warrior.getBoundingBox().inflate(NullConfig.targetSearchRange), this::valid);
            this.found = candidates.stream().min(Comparator.comparingDouble(this.warrior::distanceToSqr)).orElse(null);
            return this.found != null;
         }
      } else {
         return false;
      }
   }

   public boolean valid(LivingEntity e) {
      if (e != this.warrior && e.isAlive() && !e.isSpectator() && this.warrior.canAttack(e) && this.warrior.hasLineOfSight(e)) {
         if (this.warrior.getBehavior() == NullWarrior.Behavior.AGGRESSIVE) {
            return e instanceof Enemy;
         } else {
            String type = ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getPath();
            boolean playersAllowed = NullConfig.raidAttacksPlayers;
            return (playersAllowed || !(e instanceof Player))
               && !type.equals("villager")
               && !type.equals("wandering_trader")
               && !(e instanceof ArmorStand)
               && !(e instanceof TamableAnimal pet && pet.isTame());
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return false;
   }

   public void start() {
      this.warrior.setTarget(SquadTactics.choose(this.warrior, this.found));
   }
}
