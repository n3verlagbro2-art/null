package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.entity.NullGear;
import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

public class ShieldBreakAxe implements Ability {
    private final NullWarrior warrior;
    private long axeUntil;

    public ShieldBreakAxe(NullWarrior warrior) { this.warrior = warrior; }

    @Override public boolean passive() { return true; }
    @Override public boolean usable() { return !warrior.eatingApple; }

    @Override
    public void passiveTick() {
        long now = warrior.level().getGameTime();
        LivingEntity target = warrior.getTarget();
        if (target != null && target.isAlive() && target.isBlocking() && warrior.distanceToSqr(target) < 36.0) {
            axeUntil = now + 40L;
        }
        if (now < axeUntil) {
            if (warrior.getMainHandItem().is(Items.NETHERITE_SWORD)) NullGear.giveAxe(warrior);
        } else if (warrior.getMainHandItem().is(Items.NETHERITE_AXE)) {
            NullGear.giveWeapon(warrior);
        }
    }
}
