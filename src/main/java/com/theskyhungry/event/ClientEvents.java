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
    private static final ResourceLocation BLINDFOLD_OVERLAY = new ResourceLocation(TheSkyHungry.MODID, "textures/misc/blindfold_overlay.png");
    private ClientEvents() {}
    public static void setEventActive(boolean active) { eventActive = active; }
    public static boolean isEventActive() { return eventActive; }

    @SubscribeEvent public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        eventActive = false;
    }

    @SubscribeEvent public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (!eventActive) return;
        event.setRed(0.035F); event.setGreen(0.0F); event.setBlue(0.006F);
    }

    @SubscribeEvent public static void renderFog(ViewportEvent.RenderFog event) {
        if (!eventActive) return;
        event.setNearPlaneDistance(1.0F); event.setFarPlaneDistance(18.0F);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent public static void renderEye(RenderLevelStageEvent event) {
        if (eventActive && event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) SkyRenderer.render(event);
    }

    @SubscribeEvent public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !eventActive) return;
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
