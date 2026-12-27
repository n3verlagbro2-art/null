package enderman21.nullarmy.entity.ability;


public interface Ability {
    default boolean passive() { return false; }
    default void passiveTick() {}
    boolean usable();
    default float utility() { return 0.0F; }
    default int initialDelay() { return 0; }
    default int cooldownAfter() { return 0; }
    default void start() {}
    default boolean tick() { return true; }
    default boolean canContinue() { return true; }
    default void stop() {}
}
