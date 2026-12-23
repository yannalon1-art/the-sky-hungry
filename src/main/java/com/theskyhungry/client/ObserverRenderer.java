package com.theskyhungry.client;

import com.theskyhungry.entity.ObserverEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ObserverRenderer extends MobRenderer<ObserverEntity, ObserverModel<ObserverEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("theskyhungry", "textures/entity/observer.png");

    public ObserverRenderer(EntityRendererProvider.Context context) {
        super(context, new ObserverModel<>(context.bakeLayer(ObserverModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ObserverEntity entity) {
        return TEXTURE;
    }
}
