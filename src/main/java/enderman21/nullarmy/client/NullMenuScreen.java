package enderman21.nullarmy.client;

import enderman21.nullarmy.NullArmy;
import enderman21.nullarmy.NullNetwork;
import enderman21.nullarmy.entity.NullWarrior;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NullMenuScreen extends Screen {
    private static final int WIDTH = 92;
    private static final int STEP = 22;
    private boolean confirmDismiss;

    public NullMenuScreen() {
        super(Component.translatable("screen.endermans_null.menu"));
    }

    @Override
    protected void init() {
        column(0, NullArmy.Order.BEHAVIOR, NullWarrior.Behavior.values());
        column(1, NullArmy.Order.MODE, NullWarrior.Mode.values());
        column(2, NullArmy.Order.FORMATION, NullWarrior.Formation.values());

        int y = top() + 5 * STEP + 8;
        addRenderableWidget(Button.builder(Component.translatable("screen.endermans_null.summon"),
                b -> send(NullArmy.Order.SUMMON, 0)).bounds(width / 2 - 102, y, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.endermans_null.dismiss"), b -> {
            if (confirmDismiss) {
                send(NullArmy.Order.DISMISS, 0);
                b.setMessage(Component.translatable("screen.endermans_null.dismiss"));
            } else {
                b.setMessage(Component.translatable("screen.endermans_null.confirm"));
            }
            confirmDismiss = !confirmDismiss;
        }).bounds(width / 2 + 2, y, 100, 20).build());
    }

    private int top() {
        return height / 2 - 70;
    }

    private int columnX(int column) {
        return width / 2 - (WIDTH * 3 + 8) / 2 + column * (WIDTH + 4);
    }

    private void column(int column, NullArmy.Order order, Enum<?>[] values) {
        for (int i = 0; i < values.length; i++) {
            int value = values[i].ordinal();
            String key = "screen.endermans_null." + values[i].name().toLowerCase(Locale.ROOT);
            addRenderableWidget(Button.builder(Component.translatable(key), b -> send(order, value))
                    .bounds(columnX(column), top() + i * STEP, WIDTH, 20).build());
        }
    }

    private void send(NullArmy.Order order, int value) {
        NullNetwork.CHANNEL.sendToServer(new NullNetwork.OrderPacket(order, value));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, top() - 30, 0xFFFFFF);
        String[] heads = {"behavior", "mode", "formation"};
        for (int i = 0; i < heads.length; i++) {
            graphics.drawCenteredString(font, Component.translatable("screen.endermans_null." + heads[i]),
                    columnX(i) + WIDTH / 2, top() - 12, 0xAAAAAA);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
