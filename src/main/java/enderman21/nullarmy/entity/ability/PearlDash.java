package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.entity.NullGear;
import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PearlDash implements Ability {
    private final NullWarrior warrior;
    private int windup;
    private boolean done;
    private Vec3 landing;

    public PearlDash(NullWarrior warrior) { this.warrior = warrior; }

    @Override
    public boolean usable() { return warrior.getRank() != NullWarrior.Rank.SOLDIER; }

    @Override
    public float utility() {
        LivingEntity target = warrior.getTarget();
        if (target == null || !target.isAlive() || !warrior.onGround() || warrior.isInWater()) return 0.0F;
        double d = warrior.distanceTo(target);
        boolean far = d >= 18.0 && d <= 45.0;
        boolean high = target.getY() - warrior.getY() >= 6.0 && d <= 30.0;
        return (far || high) && landingNear(target) != null ? 0.55F : 0.0F;
    }

    @Override public int cooldownAfter() { return 300; }

    @Override
    public boolean canContinue() {
        LivingEntity target = warrior.getTarget();
        return !done && target != null && target.isAlive();
    }

    @Override
    public void start() {
        done = false;
        windup = 8;
        LivingEntity target = warrior.getTarget();
        landing = target == null ? null : landingNear(target);
        warrior.getNavigation().stop();
        warrior.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.ENDER_PEARL));
        warrior.playSound(SoundEvents.ENDER_PEARL_THROW, 0.8F, 1.0F);
    }

    @Override
    public boolean tick() {
        LivingEntity target = warrior.getTarget();
        if (target == null) return true;
        warrior.getNavigation().stop();
        warrior.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (--windup > 0) return false;
        Vec3 point = landing != null ? landing : landingNear(target);
        if (point != null && warrior.level() instanceof ServerLevel level) {
            burst(level, warrior.position());
            warrior.teleportTo(point.x, point.y, point.z);
            warrior.setDeltaMovement(Vec3.ZERO);
            warrior.fallDistance = 0.0F;
            burst(level, point);
        }
        done = true;
        return true;
    }

    @Override public void stop() { NullGear.giveWeapon(warrior); }

    private void burst(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 1.0, at.z, 40, 0.4, 0.9, 0.4, 0.4);
        warrior.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
    }

    private Vec3 landingNear(LivingEntity target) {
        for (int tries = 0; tries < 12; tries++) {
            double angle = warrior.getRandom().nextDouble() * Math.PI * 2.0;
            double r = 2.5 + warrior.getRandom().nextDouble() * 1.5;
            double x = target.getX() + Math.cos(angle) * r;
            double z = target.getZ() + Math.sin(angle) * r;
            for (int dy = 2; dy >= -3; dy--) {
                double y = target.getY() + dy;
                AABB box = warrior.getBoundingBox().move(x - warrior.getX(), y - warrior.getY(), z - warrior.getZ());
                BlockPos below = BlockPos.containing(x, y - 0.5, z);
                if (warrior.level().noCollision(warrior, box)
                        && !warrior.level().getBlockState(below).getCollisionShape(warrior.level(), below).isEmpty()) {
                    return new Vec3(x, y, z);
                }
            }
        }
        return null;
    }
}
