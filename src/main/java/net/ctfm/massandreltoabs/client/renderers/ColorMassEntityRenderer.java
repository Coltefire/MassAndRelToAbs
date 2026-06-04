package net.ctfm.massandreltoabs.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.ctfm.massandreltoabs.client.model.ColorMassEntityModel;
import net.ctfm.massandreltoabs.client.model.MassAndRelToAbsModelLayers;
import net.ctfm.massandreltoabs.entity.ColorMassEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ColorMassEntityRenderer extends EntityRenderer<ColorMassEntity> {
    public static final ResourceLocation TEXTURE = ResourceLocation.parse("massandreltoabs:textures/entity/white.png");
    private final ColorMassEntityModel model;

    public ColorMassEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ColorMassEntityModel(context.bakeLayer(MassAndRelToAbsModelLayers.COLOR_MASS_ENTITY));
    }

    @Override
    public void render(ColorMassEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 90.0F));

        // 获取实体颜色（RGB），转为 ARGB（Alpha=0xFF）
        int color = entity.getColor();
        int argbColor = 0xFF000000 | color;  // 确保不透明

        // 全亮光照（自发光效果）
        int fullBright = 0xF000F0;

        VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(
                buffer, this.model.renderType(this.getTextureLocation(entity)), false, false
        );
        this.model.renderToBuffer(poseStack, vertexConsumer, fullBright, OverlayTexture.NO_OVERLAY, argbColor);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ColorMassEntity entity) {
        return TEXTURE;
    }
}