package enderman21.nullarmy.client;

import com.mojang.blaze3d.platform.InputConstants;
import enderman21.nullarmy.EndermanSNull;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientKeys {
    private static final KeyMapping MENU = new KeyMapping("key.endermans_null.menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.endermans_null");

    private ClientKeys() {}

    @Mod.EventBusSubscriber(modid = EndermanSNull.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Register {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(MENU);
        }
    }

    @Mod.EventBusSubscriber(modid = EndermanSNull.MOD_ID, value = Dist.CLIENT)
    public static final class Tick {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (MENU.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.screen == null) mc.setScreen(new NullMenuScreen());
            }
        }
    }
}
