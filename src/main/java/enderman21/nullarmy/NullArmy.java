package enderman21.nullarmy;

import enderman21.nullarmy.entity.NullGear;
import enderman21.nullarmy.entity.NullWarrior;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class NullArmy {
    private NullArmy() {}

    /** Loaded warriors of this player in this dimension. */
    public static List<NullWarrior> of(ServerLevel level, Player owner) {
        List<NullWarrior> result = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof NullWarrior w && w.isAlive() && owner.getUUID().equals(w.getOwnerUuid())) result.add(w);
        }
        return result;
    }

    public static void assignSlots(ServerLevel level, Player owner) {
        List<NullWarrior> army = of(level, owner);
        for (int i = 0; i < army.size(); i++) army.get(i).setSlot(i, army.size());
    }

    public static boolean hasTotem(Player player) {
        return player.getInventory().contains(EndermanSNull.TOTEM.get().getDefaultInstance());
    }

    public static void summon(ServerPlayer player) {
        ServerLevel server = player.serverLevel();
        List<NullWarrior> army = of(server, player);
        int have = army.size();
        long generals = army.stream().filter(w -> w.getRank() == NullWarrior.Rank.GENERAL).count();
        int add = Math.min(NullConfig.summonBatch, NullConfig.maxArmy - have);
        for (int i = 0; i < add; i++) {
            NullWarrior warrior = EndermanSNull.NULL_WARRIOR.get().create(server);
            if (warrior == null) break;
            double angle = Math.PI * 2 * i / add;
            warrior.moveTo(player.getX() + Math.cos(angle) * 2, player.getY(),
                    player.getZ() + Math.sin(angle) * 2, player.getYRot(), 0);
            if (!server.noCollision(warrior)) warrior.moveTo(player.position());
            warrior.enlist(player);
            boolean general = generals * 10 < have + i + 1;
            if (general) generals++;
            NullGear.equip(warrior, general ? NullWarrior.Rank.GENERAL : NullWarrior.Rank.SOLDIER);
            server.addFreshEntity(warrior);
        }
        assignSlots(server, player);
    }

    public enum Order { BEHAVIOR, MODE, FORMATION, SUMMON, DISMISS }

    /** Shared by the commands and the G menu. Runs on the server. */
    public static int order(ServerPlayer player, Order order, int value) {
        if (!hasTotem(player)) {
            player.displayClientMessage(Component.translatable("message.endermans_null.need_totem"), true);
            return 0;
        }
        if (order == Order.SUMMON) {
            summon(player);
        } else {
            Consumer<NullWarrior> action = action(order, value);
            if (action == null) return 0;
            of(player.serverLevel(), player).forEach(action);
        }
        int size = of(player.serverLevel(), player).size();
        player.displayClientMessage(Component.translatable("message.endermans_null.army_size", size), true);
        return size;
    }

    private static Consumer<NullWarrior> action(Order order, int value) {
        if (value < 0) return null;
        switch (order) {
            case BEHAVIOR -> {
                NullWarrior.Behavior[] all = NullWarrior.Behavior.values();
                if (value >= all.length) return null;
                return w -> {
                    w.setBehavior(all[value]);
                    w.setTarget(null);
                };
            }
            case MODE -> {
                NullWarrior.Mode[] all = NullWarrior.Mode.values();
                if (value >= all.length) return null;
                return w -> {
                    w.setMode(all[value]);
                    w.setGuardPos(w.blockPosition());
                };
            }
            case FORMATION -> {
                NullWarrior.Formation[] all = NullWarrior.Formation.values();
                if (value >= all.length) return null;
                return w -> w.setFormation(all[value]);
            }
            case DISMISS -> { return NullWarrior::discard; }
            default -> { return null; }
        }
    }
}
