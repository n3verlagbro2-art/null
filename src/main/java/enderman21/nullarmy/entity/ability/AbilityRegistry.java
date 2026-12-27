package enderman21.nullarmy.entity.ability;

import enderman21.nullarmy.entity.NullWarrior;
import java.util.List;

public final class AbilityRegistry {
    private AbilityRegistry() {}

    public static List<Ability> create(NullWarrior w) {
        return List.of(new PearlDash(w), new FireworkCrossbow(w), new ShieldGuard(w),
                new ShieldBreakAxe(w), new GoldenAppleEat(w));
    }
}
