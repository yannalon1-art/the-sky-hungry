package com.theskyhungry.client;

import com.theskyhungry.TheSkyHungry;
import com.theskyhungry.registry.ModEntities;
import com.theskyhungry.client.model.SkyDevourerFinalModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheSkyHungry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ObserverModel.LAYER_LOCATION, ObserverModel::createBodyLayer);
        event.registerLayerDefinition(SkyDevourerFinalModel.LAYER_LOCATION,
                SkyDevourerFinalModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.OBSERVER.get(), ObserverRenderer::new);
        event.registerEntityRenderer(ModEntities.DEVOURER.get(), DevourerRenderer::new);
        event.registerEntityRenderer(ModEntities.SKY_DEVOURER_FINAL.get(),
                SkyDevourerFinalRenderer::new);
    }
}
