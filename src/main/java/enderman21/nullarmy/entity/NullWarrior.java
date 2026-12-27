package enderman21.nullarmy.entity;

import enderman21.nullarmy.entity.goal.*;
import enderman21.nullarmy.entity.goal.FollowOwnerGoal;
import enderman21.nullarmy.entity.ability.Ability;
import enderman21.nullarmy.entity.ability.AbilityRegistry;
import java.util.UUID;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.AxeItem;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NullWarrior extends PathfinderMob {
    public enum Rank { SOLDIER, GENERAL }
    public enum Behavior { PASSIVE, NEUTRAL, AGGRESSIVE, RAID, PACIFIST }
    public enum Mode { FOLLOW, HOLD, GUARD, CHASE, SCATTER }
    public enum Formation { CIRCLE, SQUARE, TRIANGLE, LINE, COLUMN }

    private UUID ownerUuid;
    private Rank rank = Rank.SOLDIER;
    private java.util.List<Ability> abilities;
    public boolean eatingApple;
    public long shieldDisabledUntil;
    private String armyId = "";
    private Behavior behavior = Behavior.NEUTRAL;
    private Mode mode = Mode.FOLLOW;
    private Formation formation = Formation.CIRCLE;
    private BlockPos guardPos;
    private int slotIndex;
    private int slotCount = 1;

    public NullWarrior(EntityType<? extends NullWarrior> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (getNavigation() instanceof GroundPathNavigation ground) ground.setCanOpenDoors(true);
        abilities = AbilityRegistry.create(this);
        goalSelector.addGoal(0, new AbilityGoal(this, abilities));
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        goalSelector.addGoal(1, new NullMeleeGoal(this, 1.2));
        goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.15));
        goalSelector.addGoal(3, new GuardPointGoal(this, 1.0));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new ChaseOwnerTargetGoal(this));
        targetSelector.addGoal(1, new DefendOwnerGoal(this, true));
        targetSelector.addGoal(2, new DefendOwnerGoal(this, false));
        targetSelector.addGoal(3, new HurtByTargetGoal(this, NullWarrior.class));
        targetSelector.addGoal(4, new AssistAllyGoal(this));
        targetSelector.addGoal(5, new SeekTargetsGoal(this));
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!level().isClientSide && isAlive() && !isNoAi()) {
            for (Ability ability : abilities) {
                if (ability.passive() && ability.usable()) ability.passiveTick();
            }
        }
        if (!level().isClientSide && tickCount % 40 == 0 && getHealth() < getMaxHealth()) heal(1.0F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean axeBreak = isBlocking() && source.getDirectEntity() instanceof LivingEntity striker
                && striker.getMainHandItem().getItem() instanceof AxeItem
                && striker.position().subtract(position()).dot(getLookAngle()) > 0.0;
        boolean hurt = super.hurt(source, amount);
        if (axeBreak && isAlive() && !level().isClientSide) {
            stopUsingItem();
            shieldDisabledUntil = level().getGameTime() + 100L;
            playSound(SoundEvents.SHIELD_BREAK, 0.8F, 1.0F);
        }
        return hurt;
    }

    public Rank getRank() { return rank; }
    public void setRank(Rank value) { rank = value; }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (behavior == Behavior.PACIFIST) return false;
        if (ownerUuid != null) {
            if (ownerUuid.equals(target.getUUID())) return false;
            if (target instanceof NullWarrior other && ownerUuid.equals(other.ownerUuid)) return false;
        }
        return super.canAttack(target);
    }

    public boolean takesPartInGroupAggro() {
        return !armyId.isEmpty() && behavior != Behavior.PASSIVE && behavior != Behavior.PACIFIST && mode != Mode.HOLD;
    }

    public boolean sameArmy(NullWarrior other) {
        return !armyId.isEmpty() && armyId.equals(other.armyId);
    }

    public void enlist(Player owner) {
        ownerUuid = owner.getUUID();
        armyId = ownerUuid.toString();
    }

    @Nullable public UUID getOwnerUuid() { return ownerUuid; }
    @Nullable public Player getOwner() { return ownerUuid == null ? null : level().getPlayerByUUID(ownerUuid); }
    public String getArmyId() { return armyId; }
    public Behavior getBehavior() { return behavior; }
    public void setBehavior(Behavior value) { behavior = value; }
    public Mode getMode() { return mode; }
    public void setMode(Mode value) { mode = value; }
    public Formation getFormation() { return formation; }
    public void setFormation(Formation value) { formation = value; }
    @Nullable public BlockPos getGuardPos() { return guardPos; }
    public void setGuardPos(BlockPos value) { guardPos = value; }
    public int getSlotIndex() { return slotIndex; }
    public int getSlotCount() { return slotCount; }
    public void setSlot(int index, int count) { slotIndex = index; slotCount = count; }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
        tag.putString("Army", armyId);
        tag.putString("Rank", rank.name());
        tag.putString("Behavior", behavior.name());
        tag.putString("Mode", mode.name());
        tag.putString("Formation", formation.name());
        if (guardPos != null) tag.putLong("Guard", guardPos.asLong());
        tag.putInt("Slot", slotIndex);
        tag.putInt("Slots", slotCount);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
        armyId = tag.getString("Army");
        rank = read(Rank.class, tag.getString("Rank"), Rank.SOLDIER);
        behavior = read(Behavior.class, tag.getString("Behavior"), Behavior.NEUTRAL);
        mode = read(Mode.class, tag.getString("Mode"), Mode.FOLLOW);
        formation = read(Formation.class, tag.getString("Formation"), Formation.CIRCLE);
        if (tag.contains("Guard")) guardPos = BlockPos.of(tag.getLong("Guard"));
        slotIndex = tag.getInt("Slot");
        slotCount = Math.max(1, tag.getInt("Slots"));
    }

    private static <E extends Enum<E>> E read(Class<E> type, String name, E fallback) {
        for (E value : type.getEnumConstants()) if (value.name().equals(name)) return value;
        return fallback;
    }
}
