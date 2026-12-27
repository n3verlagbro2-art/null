package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.entity.NullGear;
import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GoldenAppleEat implements Ability {
    private final NullWarrior warrior;
    private boolean eating;
    private long readyAt;
    private long startedAt;

    public GoldenAppleEat(NullWarrior warrior) { this.warrior = warrior; }

    @Override public boolean passive() { return true; }
    @Override public boolean usable() { return true; }

    @Override
    public void passiveTick() {
        long now = warrior.level().getGameTime();
        if (!eating) {
            if (now >= readyAt && warrior.isAlive() && !warrior.isUsingItem() && warrior.onGround()
                    && warrior.getHealth() < warrior.getMaxHealth() * 0.4F) {
                warrior.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_APPLE, 16));
                warrior.startUsingItem(InteractionHand.MAIN_HAND);
                warrior.eatingApple = true;
                eating = true;
                startedAt = now;
            }
            return;
        }
        boolean still = warrior.isUsingItem() && warrior.getUsedItemHand() == InteractionHand.MAIN_HAND
                && warrior.getMainHandItem().is(Items.GOLDEN_APPLE);
        if (!still) {
            eating = false;
            warrior.eatingApple = false;
            readyAt = now + 160L;
            NullGear.giveWeapon(warrior);
        } else if (now - startedAt > 80L) {
            warrior.stopUsingItem();
        }
    }
}
