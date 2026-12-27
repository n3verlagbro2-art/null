package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class FollowOwnerGoal extends Goal {
   private static final double SLOT_TOLERANCE = 2.5;
   private static final double MAX_LEG = 28.0;
   private final NullWarrior warrior;
   private final double speed;
   private int recalc;
   private static final double SPACING = 2.0;

   public FollowOwnerGoal(NullWarrior warrior, double speed) {
      this.warrior = warrior;
      this.speed = speed;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   private Vec3 slot(Player owner) {
      Vec3 center = owner.position();
      {
         int n = Math.max(1, this.warrior.getSlotCount());
         int i = Math.min(this.warrior.getSlotIndex(), n - 1);
         double d = 6.0;
         if (this.warrior.getMode() == NullWarrior.Mode.SCATTER) {
            double r = 2.0 + d * 1.5 * Math.sqrt((i + 0.5) / n);
            double a = i * 2.399963;
            return center.add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
         } else {
            double yaw = Math.toRadians(owner.getYRot());
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            double rx = -Math.cos(yaw);
            double rz = -Math.sin(yaw);
            double back;
            double side;
            switch (this.warrior.getFormation()) {
               case SQUARE: {
                  int cols = (int)Math.ceil(Math.sqrt(n));
                  int row = i / cols;
                  int col = i % cols;
                  int inRow = Math.min(cols, n - row * cols);
                  side = (col - (inRow - 1) / 2.0) * 2.0;
                  back = d * 0.5 + row * 2.0;
                  break;
               }
               case LINE:
                  side = (i - (n - 1) / 2.0) * 2.0;
                  back = -d;
                  break;
               case COLUMN: {
                  int row = i / 2;
                  int col = i % 2;
                  int inRow = Math.min(2, n - row * 2);
                  side = (col - (inRow - 1) / 2.0) * 2.0;
                  back = d * 0.5 + row * 2.0;
                  break;
               }
               case TRIANGLE: {
                  int row = 0;

                  int start;
                  for (start = 0; i >= start + row + 1; row++) {
                     start += row + 1;
                  }

                  side = (i - start - row / 2.0) * 2.0;
                  back = d * 0.5 + row * 2.0;
                  break;
               }
               default:
                  double a = (Math.PI * 2) * i / n;
                  side = Math.cos(a) * d;
                  back = -Math.sin(a) * d;
            }

            return center.add(-fx * back + rx * side, 0.0, -fz * back + rz * side);
         }
      }
   }

   private boolean following() {
      NullWarrior.Mode mode = this.warrior.getMode();
      return mode == NullWarrior.Mode.FOLLOW || mode == NullWarrior.Mode.CHASE || mode == NullWarrior.Mode.SCATTER;
   }

   public boolean canUse() {
      Player owner = this.warrior.getOwner();
      if (this.following() && owner != null && !owner.isSpectator()) {
         Vec3 slot = this.slot(owner);
         double dx = this.warrior.getX() - slot.x;
         double dz = this.warrior.getZ() - slot.z;
         return dx * dx + dz * dz > 6.25;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      Player owner = this.warrior.getOwner();
      return this.following() && owner != null && !this.warrior.getNavigation().isDone();
   }

   public void start() {
      this.recalc = 0;
   }

   public void stop() {
      this.warrior.getNavigation().stop();
   }

   public void tick() {
      Player owner = this.warrior.getOwner();
      if (owner != null && --this.recalc <= 0) {
         this.recalc = 10;
         Vec3 slot = this.slot(owner);
         double dx = slot.x - this.warrior.getX();
         double dz = slot.z - this.warrior.getZ();
         double dist = Math.sqrt(dx * dx + dz * dz);
         double tx = slot.x;
         double tz = slot.z;
         if (dist > 28.0) {
            tx = this.warrior.getX() + dx / dist * 28.0;
            tz = this.warrior.getZ() + dz / dist * 28.0;
         }

         double ty = owner.getY();
         this.warrior.getNavigation().moveTo(tx, ty, tz, this.speed);
      }
   }
}
