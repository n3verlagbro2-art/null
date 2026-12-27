package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class ShieldGuard implements Ability {
    private final NullWarrior warrior;
    private boolean ours;
    private long disabledUntil;

    public ShieldGuard(NullWarrior warrior) { this.warrior = warrior; }

    @Override public boolean passive() { return true; }
    @Override public boolean usable() { return true; }

    @Override
    public void passiveTick() {
        long now = warrior.level().getGameTime();
        boolean using = warrior.isUsingItem() && warrior.getUsedItemHand() == InteractionHand.OFF_HAND;
        if (ours && !using) {
            disabledUntil = now + 100L;
            ours = false;
        }
        boolean want = warrior.getOffhandItem().is(Items.SHIELD) && now >= disabledUntil
                && now >= warrior.shieldDisabledUntil && !warrior.eatingApple && threatened(now);
        if (want && !warrior.isUsingItem()) {
            warrior.startUsingItem(InteractionHand.OFF_HAND);
            ours = true;
        } else if (!want && using && ours) {
            warrior.stopUsingItem();
            ours = false;
        }
    }

    private boolean threatened(long now) {
        LivingEntity target = warrior.getTarget();
        if (target != null && target.isAlive() && warrior.distanceToSqr(target) <= 30.25 && now % 30L < 24L) {
            return true;
        }
        List<Projectile> near = warrior.level().getEntitiesOfClass(Projectile.class,
                warrior.getBoundingBox().inflate(10.0), x -> x.getOwner() != warrior);
        for (Projectile p : near) {
            Vec3 v = p.getDeltaMovement();
            Vec3 to = warrior.getEyePosition().subtract(p.position());
            if (v.lengthSqr() >= 0.04 && v.normalize().dot(to.normalize()) > 0.8) return true;
        }
        return false;
    }
}
