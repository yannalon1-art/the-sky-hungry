package com.theskyhungry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.theskyhungry.client.model.SkyDevourerFinalModel;
import com.theskyhungry.entity.SkyDevourerFinalEntity;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class SkyDevourerFinalRenderer
        extends MobRenderer<SkyDevourerFinalEntity, SkyDevourerFinalModel<SkyDevourerFinalEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("theskyhungry", "textures/entity/sky_devourer_final.png");
    private static final ResourceLocation EYE_TEXTURE =
            new ResourceLocation("theskyhungry", "textures/environment/sky_eye.png");
    private static final float BOSS_SCALE = 1.6F;

    public SkyDevourerFinalRenderer(EntityRendererProvider.Context context) {
        super(context, new SkyDevourerFinalModel<>(
                context.bakeLayer(SkyDevourerFinalModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(SkyDevourerFinalEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(SkyDevourerFinalEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(BOSS_SCALE, BOSS_SCALE, BOSS_SCALE);
    }

    @Override
    public void render(SkyDevourerFinalEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        poseStack.scale(BOSS_SCALE, BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, 1.72D, 0.35D);

        float size = 0.35F;
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer vertex = buffer.getBuffer(
                RenderType.entityTranslucentEmissive(EYE_TEXTURE));
        vertex.vertex(matrix, -size, -size, 0.0F)
                .color(255, 255, 255, 255)
                .uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(poseStack.last().normal(), 0.0F, 0.0F, 1.0F).endVertex();
        vertex.vertex(matrix, size, -size, 0.0F)
                .color(255, 255, 255, 255)
                .uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(poseStack.last().normal(), 0.0F, 0.0F, 1.0F).endVertex();
        vertex.vertex(matrix, size, size, 0.0F)
                .color(255, 255, 255, 255)
                .uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(poseStack.last().normal(), 0.0F, 0.0F, 1.0F).endVertex();
        vertex.vertex(matrix, -size, size, 0.0F)
                .color(255, 255, 255, 255)
                .uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(poseStack.last().normal(), 0.0F, 0.0F, 1.0F).endVertex();
        poseStack.popPose();
    }
}
