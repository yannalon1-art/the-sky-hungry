package com.theskyhungry.client;

import com.theskyhungry.entity.ObserverEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class ObserverRenderer extends MobRenderer<ObserverEntity, ObserverModel<ObserverEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("theskyhungry", "textures/entity/observer.png");
    private static final RenderType EYES = RenderType.eyes(
            new ResourceLocation("theskyhungry", "textures/entity/observer_eyes.png"));

    public ObserverRenderer(EntityRendererProvider.Context context) {
        super(context, new ObserverModel<>(context.bakeLayer(ObserverModel.LAYER_LOCATION)), 0.4F);
        addLayer(new EyesLayer<ObserverEntity, ObserverModel<ObserverEntity>>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(ObserverEntity entity) {
        return TEXTURE;
    }
}
