package com.theskyhungry.event;

import com.theskyhungry.TheSkyHungry;
import com.theskyhungry.client.SkyRenderer;
import com.theskyhungry.particle.AshParticle;
import com.theskyhungry.registry.ModItems;
import com.theskyhungry.registry.ModParticles;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheSkyHungry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean eventActive;
    private static int skyCorruptionStage;
    // Animação: 0 = céu normal, 1 = totalmente escuro.
    private static float darkness;
    private static float lastDarkness;
    private static final float FADE_IN_TICKS = 100.0F;  // 5 segundos
    private static final float FADE_OUT_TICKS = 60.0F;  // 3 segundos
    private static final ResourceLocation BLINDFOLD_OVERLAY = new ResourceLocation(TheSkyHungry.MODID, "textures/misc/blindfold_overlay.png");
    private ClientEvents() {}
    public static void setEventActive(boolean active) { eventActive = active; }
    public static boolean isEventActive() { return eventActive; }
    public static void setSkyCorruptionStage(int stage) {
        skyCorruptionStage = Mth.clamp(stage, 0, 5);
    }

    @SubscribeEvent public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        eventActive = false;
        skyCorruptionStage = 0;
        darkness = lastDarkness = 0.0F;
    }

    private static float darkness(double partialTick) {
        return Mth.lerp((float) partialTick, lastDarkness, darkness);
    }

    @SubscribeEvent public static void fogColor(ViewportEvent.ComputeFogColor event) {
        float t = darkness(event.getPartialTick());
        if (t <= 0.0F && skyCorruptionStage <= 0) return;
        if (t > 0.0F) {
            event.setRed(Mth.lerp(t, event.getRed(), 0.035F));
            event.setGreen(Mth.lerp(t, event.getGreen(), 0.0F));
            event.setBlue(Mth.lerp(t, event.getBlue(), 0.006F));
        }
        float corruption = skyCorruptionStage / 5.0F;
        if (corruption > 0.0F) {
            event.setRed(Mth.lerp(corruption, event.getRed(), 0.42F));
            event.setGreen(Mth.lerp(corruption, event.getGreen(), 0.012F));
            event.setBlue(Mth.lerp(corruption, event.getBlue(), 0.018F));
        }
    }

    @SubscribeEvent public static void renderFog(ViewportEvent.RenderFog event) {
        float t = darkness(event.getPartialTick());
        if (t <= 0.0F && skyCorruptionStage <= 0) return;
        // Interpolação geométrica: a neblina se aproxima de forma perceptível e perto < longe sempre.
        float corruption = skyCorruptionStage / 5.0F;
        float near = (float) Math.pow(Math.max(event.getNearPlaneDistance(), 1.0F), 1.0F - t);
        float far = t > 0.0F
                ? (float) (Math.pow(event.getFarPlaneDistance(), 1.0F - t) * Math.pow(18.0D, t))
                : event.getFarPlaneDistance();
        if (corruption > 0.0F) {
            float corruptedFar = Math.max(12.0F,
                    event.getFarPlaneDistance() * (1.0F - 0.12F * skyCorruptionStage));
            far = Mth.lerp(corruption, far, corruptedFar);
        }
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent public static void renderEye(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        float t = darkness(event.getPartialTick());
        if (t > 0.0F) SkyRenderer.render(event, t);
    }

    @SubscribeEvent public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        lastDarkness = darkness;
        darkness = Mth.clamp(darkness + (eventActive ? 1.0F / FADE_IN_TICKS : -1.0F / FADE_OUT_TICKS), 0.0F, 1.0F);
        if (!eventActive) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        for (int i = 0; i < 3; i++) {
            double x = mc.player.getX() + (mc.level.random.nextDouble() - 0.5D) * 20.0D;
            double y = mc.player.getY() + mc.level.random.nextDouble() * 2.0D;
            double z = mc.player.getZ() + (mc.level.random.nextDouble() - 0.5D) * 20.0D;
            mc.level.addParticle(ModParticles.ASH_PARTICLE.get(), x, y, z,
                    (mc.level.random.nextDouble() - 0.5D) * 0.012D, 0.025D,
                    (mc.level.random.nextDouble() - 0.5D) * 0.012D);
        }
    }

    @SubscribeEvent public static void blindfoldOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TINTED_BLINDFOLD.get())) return;
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // estica a textura 64x64 pela tela inteira (antes ela era repetida em mosaico)
        event.getGuiGraphics().blit(BLINDFOLD_OVERLAY, 0, 0, width, height, 0.0F, 0.0F, 64, 64, 64, 64);
        RenderSystem.disableBlend();
    }

    @Mod.EventBusSubscriber(modid = TheSkyHungry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ClientModEvents {
        private ClientModEvents() {}
        @SubscribeEvent public static void registerParticles(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.ASH_PARTICLE.get(), AshParticle.Provider::new);
        }
    }
}
