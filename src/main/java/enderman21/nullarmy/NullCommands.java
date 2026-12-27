package enderman21.nullarmy;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import enderman21.nullarmy.entity.NullWarrior;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class NullCommands {
    private NullCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("nullarmy")
                .then(group("behavior", NullArmy.Order.BEHAVIOR, NullWarrior.Behavior.values()))
                .then(group("mode", NullArmy.Order.MODE, NullWarrior.Mode.values()))
                .then(group("formation", NullArmy.Order.FORMATION, NullWarrior.Formation.values()))
                .then(option("dismiss", NullArmy.Order.DISMISS, 0)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> group(String name, NullArmy.Order order, Enum<?>[] values) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(name);
        for (Enum<?> value : values) root.then(option(value.name(), order, value.ordinal()));
        return root;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> option(String name, NullArmy.Order order, int value) {
        return Commands.literal(name.toLowerCase(Locale.ROOT))
                .executes(ctx -> NullArmy.order(ctx.getSource().getPlayerOrException(), order, value));
    }
}
