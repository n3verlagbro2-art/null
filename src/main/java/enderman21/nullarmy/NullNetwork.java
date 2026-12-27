package enderman21.nullarmy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NullNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            EndermanSNull.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public record OrderPacket(NullArmy.Order order, int value) {}

    private NullNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(OrderPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((packet, buf) -> {
                    buf.writeEnum(packet.order());
                    buf.writeVarInt(packet.value());
                })
                .decoder(buf -> new OrderPacket(buf.readEnum(NullArmy.Order.class), buf.readVarInt()))
                .consumerMainThread((packet, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) NullArmy.order(player, packet.order(), packet.value());
                })
                .add();
    }
}
