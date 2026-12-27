package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.NullConfig;
import enderman21.nullarmy.entity.NullGear;
import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class FireworkCrossbow implements Ability {
    private final NullWarrior warrior;
    private int ticks;
    private int shots;

    public FireworkCrossbow(NullWarrior warrior) { this.warrior = warrior; }

    @Override
    public boolean usable() {
        return NullConfig.generalCrossbow && warrior.getRank() == NullWarrior.Rank.GENERAL;
    }

    @Override
    public float utility() {
        LivingEntity target = warrior.getTarget();
        if (target == null || !target.isAlive() || !warrior.onGround()) return 0.0F;
        double d = warrior.distanceTo(target);
        return d >= 8.0 && d <= 28.0 && warrior.hasLineOfSight(target) ? 0.65F : 0.0F;
    }

    @Override public int initialDelay() { return 40; }
    @Override public int cooldownAfter() { return 100 + warrior.getRandom().nextInt(60); }

    @Override
    public boolean canContinue() {
        LivingEntity target = warrior.getTarget();
        return shots < 2 && target != null && target.isAlive();
    }

    @Override
    public void start() {
        ticks = 0;
        shots = 0;
        warrior.getNavigation().stop();
        warrior.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
        warrior.startUsingItem(InteractionHand.MAIN_HAND);
    }

    @Override
    public boolean tick() {
        LivingEntity target = warrior.getTarget();
        if (target == null || !(warrior.level() instanceof ServerLevel level)) return true;
        warrior.getNavigation().stop();
        warrior.getLookControl().setLookAt(target, 30.0F, 30.0F);
        ticks++;
        if (ticks >= (shots == 0 ? 25 : 12)) {
            fire(level, target);
            shots++;
            ticks = 0;
        }
        return shots >= 2;
    }

    private void fire(ServerLevel level, LivingEntity target) {
        ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
        CompoundTag fireworks = rocket.getOrCreateTagElement("Fireworks");
        fireworks.putByte("Flight", (byte) 1);
        ListTag stars = new ListTag();
        for (int i = 0; i < 7; i++) {
            CompoundTag star = new CompoundTag();
            star.putByte("Type", (byte) 0);
            star.putIntArray("Colors", new int[]{1908001});
            stars.add(star);
        }
        fireworks.put("Explosions", stars);

        Vec3 from = warrior.getEyePosition();
        Vec3 d = target.position().add(0.0, target.getBbHeight() * 0.6, 0.0).subtract(from);
        FireworkRocketEntity projectile =
                new FireworkRocketEntity(level, rocket, warrior, from.x, from.y, from.z, true);
        projectile.shoot(d.x, d.y, d.z, 1.6F, 2.0F);
        level.addFreshEntity(projectile);
        warrior.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F);
    }

    @Override
    public void stop() {
        warrior.stopUsingItem();
        NullGear.giveWeapon(warrior);
    }
}
