package enderman21.nullarmy.entity.goal;

import enderman21.nullarmy.NullConfig;
import enderman21.nullarmy.entity.NullWarrior;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class SquadTactics {
   private static final int TTL = 10;
   private static final int REBALANCE = 20;
   private static final double BLOCKS_PER_SLOT = 12.0;
   private static final double SWITCH_MARGIN = 0.75;
   private static final Map<SquadTactics.Key, SquadTactics.Squad> CACHE = new HashMap<>();
   private static final Map<NullWarrior, WeakReference<LivingEntity>> ASSIGNED = new WeakHashMap<>();
   private static long epoch = Long.MIN_VALUE;

   private SquadTactics() {
   }

   public static LivingEntity pick(NullWarrior var0) {
      SquadTactics.Squad var1 = squad(var0);
      LivingEntity var2 = best(var0, var1, null, Double.MAX_VALUE);
      if (var2 != null) {
         var1.load.merge(var2, 1, Integer::sum);
         ASSIGNED.put(var0, new WeakReference<>(var2));
      }

      return var2;
   }

   public static LivingEntity choose(NullWarrior var0, LivingEntity var1) {
      if (!var0.takesPartInGroupAggro()) {
         return var1;
      } else {
         LivingEntity var2 = pick(var0);
         return var2 != null ? var2 : var1;
      }
   }

   public static void rebalance(NullWarrior var0) {
      if (Math.floorMod(var0.tickCount + var0.getId(), 20) == 0 && var0.takesPartInGroupAggro()) {
         LivingEntity var1 = var0.getTarget();
         WeakReference var2 = ASSIGNED.get(var0);
         if (var1 != null && var2 != null && var2.get() == var1) {
            Player var3 = var0.getOwner();
            if (var3 == null || var3.getLastHurtMob() != var1) {
               SquadTactics.Squad var4 = squad(var0);
               double var5 = score(var0, var4, var1, var4.load.getOrDefault(var1, 1));
               LivingEntity var7 = best(var0, var4, var1, var5 - 0.75);
               if (var7 != null) {
                  var4.load.merge(var1, -1, Integer::sum);
                  var4.load.merge(var7, 1, Integer::sum);
                  ASSIGNED.put(var0, new WeakReference<>(var7));
                  var0.setTarget(var7);
               }
            }
         }
      }
   }

   private static double score(NullWarrior var0, SquadTactics.Squad var1, LivingEntity var2, int var3) {
      double var4 = Math.max(1.0, Math.min(6.0, var2.getMaxHealth() / 20.0));
      return var3 / var4 + var0.distanceTo(var2) / 12.0 - (var0.getLastHurtByMob() == var2 ? 0.5 : 0.0);
   }

   private static LivingEntity best(NullWarrior var0, SquadTactics.Squad var1, LivingEntity var2, double var3) {
      NullWarrior.Behavior var5 = var0.getBehavior();
      boolean var6 = var5 == NullWarrior.Behavior.AGGRESSIVE || var5 == NullWarrior.Behavior.RAID;
      SeekTargetsGoal var7 = var6 ? new SeekTargetsGoal(var0) : null;
      double var8 = NullConfig.assistRange * NullConfig.assistRange;
      double var10 = NullConfig.targetSearchRange * NullConfig.targetSearchRange;
      LivingEntity var12 = null;

      for (LivingEntity var14 : var1.others) {
         if (var14 != var2 && var14 != var0 && var14.isAlive() && !var14.isRemoved() && !var14.isSpectator() && var14.level() == var0.level()) {
            boolean var15 = var1.threats.contains(var14)
               || var1.allyTargets.contains(var14)
                  && (var14 instanceof Enemy || var14 instanceof Player)
                  && !(var14 instanceof TamableAnimal var16 && var16.isTame());
            if (var15 || var6) {
               double var20 = var0.distanceToSqr(var14);
               if (!(var20 > (var15 ? var8 : var10))) {
                  double var18 = score(var0, var1, var14, var1.load.getOrDefault(var14, 0) + 1);
                  if (!(var18 >= var3)
                     && var0.canAttack(var14)
                     && NullMeleeGoal.canEngage(var0, var14)
                     && (var15 ? var2 == null || var0.hasLineOfSight(var14) : var7.valid(var14))) {
                     var12 = var14;
                     var3 = var18;
                  }
               }
            }
         }
      }

      return var12;
   }

   private static SquadTactics.Squad squad(NullWarrior var0) {
      Level var1 = var0.level();
      long var2 = var1.getGameTime() / 10L;
      if (var2 != epoch) {
         CACHE.clear();
         epoch = var2;
      }

      AABB var4 = var0.getBoundingBox();
      SquadTactics.Key var5 = new SquadTactics.Key(var1, var0.getArmyId(), cell(var0, 0), cell(var0, 1), cell(var0, 2));
      SquadTactics.Squad var6 = CACHE.get(var5);
      if (var6 != null) {
         return var6;
      } else {
         var6 = new SquadTactics.Squad();
         double var7 = Math.max(NullConfig.assistRange, NullConfig.targetSearchRange) + 16.0;
         Player var9 = var0.getOwner();
         if (var9 != null) {
            threat(var6, var9);
         }

         for (LivingEntity var11 : var1.getEntitiesOfClass(LivingEntity.class, var4.inflate(var7), var0x -> var0x.isAlive())) {
            if (var11 instanceof NullWarrior var12 && var0.sameArmy(var12)) {
               threat(var6, var12);
               LivingEntity var13 = var12.getTarget();
               if (var13 != null) {
                  var6.allyTargets.add(var13);
                  var6.load.merge(var13, 1, Integer::sum);
               }
            } else {
               var6.others.add(var11);
            }
         }

         CACHE.put(var5, var6);
         return var6;
      }
   }

   private static int cell(NullWarrior var0, int var1) {
      return (int)Math.floor((var1 == 0 ? var0.getX() : (var1 == 1 ? var0.getY() : var0.getZ())) / 16.0);
   }

   private static void threat(SquadTactics.Squad var0, LivingEntity var1) {
      LivingEntity var2 = var1.getLastHurtByMob();
      if (var2 != null && var1.tickCount - var1.getLastHurtByMobTimestamp() <= 100) {
         var0.threats.add(var2);
      }
   }

   private record Key(Level level, String army, int x, int y, int z) {
   }

   private static final class Squad {
      final List<LivingEntity> others = new ArrayList<>();
      final Set<LivingEntity> threats = Collections.newSetFromMap(new IdentityHashMap<>());
      final Set<LivingEntity> allyTargets = Collections.newSetFromMap(new IdentityHashMap<>());
      final Map<LivingEntity, Integer> load = new IdentityHashMap<>();
   }
}
