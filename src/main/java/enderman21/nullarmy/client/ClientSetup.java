package enderman21.nullarmy.client;

import enderman21.nullarmy.EndermanSNull;
import enderman21.nullarmy.entity.NullWarrior;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EndermanSNull.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EndermanSNull.NULL_WARRIOR.get(), Renderer::new);
    }

    private static final class Renderer extends HumanoidMobRenderer<NullWarrior, PlayerModel<NullWarrior>> {
        private static final ResourceLocation TEXTURE = EndermanSNull.id("textures/entity/null_warrior.png");

        Renderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            addLayer(new HumanoidArmorLayer<>(this,
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                    context.getModelManager()));
        }

        @Override
        public void render(NullWarrior warrior, float yaw, float partialTick, PoseStack pose,
                           MultiBufferSource buffers, int light) {
            model.rightArmPose = HumanoidModel.ArmPose.ITEM;
            model.leftArmPose = HumanoidModel.ArmPose.ITEM;
            if (warrior.isUsingItem()) {
                if (warrior.getUsedItemHand() == InteractionHand.OFF_HAND) {
                    model.leftArmPose = HumanoidModel.ArmPose.BLOCK;
                } else if (warrior.getMainHandItem().is(Items.CROSSBOW)) {
                    model.rightArmPose = HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }
            }
            if (warrior.getOffhandItem().isEmpty()) model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
            super.render(warrior, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(NullWarrior warrior) {
            return TEXTURE;
        }
    }
}
