package com.theskyhungry.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.theskyhungry.TheSkyHungry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

public final class SkyRenderer {
    private static final ResourceLocation SKY_EYE = new ResourceLocation(TheSkyHungry.MODID, "textures/environment/sky_eye.png");
    private SkyRenderer() {}
    public static void render(RenderLevelStageEvent event, float opacity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        // Fixo no céu, bem acima (zênite): gira junto com o mundo, não com a tela.
        pose.translate(0.0D, 72.0D, 0.0D);
        float half = 45.0F;
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(1000.0F);
        RenderSystem.setShaderFogEnd(2000.0F);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.entityTranslucent(SKY_EYE);
        VertexConsumer out = buffers.getBuffer(type);
        Matrix4f matrix = pose.last().pose();
        int light = 0x00F000F0;
        int alpha = (int) (255 * opacity); // o olho surge junto com a escuridão
        out.vertex(matrix, -half, 0, half).color(255,255,255,alpha).uv(0,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        out.vertex(matrix, half, 0, half).color(255,255,255,alpha).uv(1,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        out.vertex(matrix, half, 0, -half).color(255,255,255,alpha).uv(1,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        out.vertex(matrix, -half, 0, -half).color(255,255,255,alpha).uv(0,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        buffers.endBatch(type);
        RenderSystem.setShaderFogStart(fogStart);
        RenderSystem.setShaderFogEnd(fogEnd);
        pose.popPose();
    }
}
