package com.theskyhungry.client;

import com.theskyhungry.entity.ObserverEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class ObserverModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("theskyhungry", "observer"), "main");
    private final ModelPart main;

    public ObserverModel(ModelPart root) {
        main = root.getChild("main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition main = root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(66, 8).addBox(-1, -28, -0.5F, 2, 14, 2)
                .texOffs(32, 64).addBox(-1, -15, 1, 2, 15, 2)
                .texOffs(64, 50).addBox(-1, -15, -2, 2, 15, 2)
                .texOffs(66, 24).addBox(-1, -28, 1, 2, 5, 4)
                .texOffs(66, 33).addBox(-1, -28, -4, 2, 5, 4)
                .texOffs(66, 42).addBox(0, -11, 4, 1, 3, 3)
                .texOffs(66, 73).addBox(0, -8, 7, 1, 4, 1)
                .texOffs(74, 8).addBox(0, -8, 5, 1, 4, 1)
                .texOffs(74, 13).addBox(0, -8, 3, 1, 4, 1)
                .texOffs(24, 64).addBox(0, -31, 5, 1, 21, 1)
                .texOffs(28, 64).addBox(0, -31, -5, 1, 21, 1)
                .texOffs(62, 67).addBox(0, -11, -6, 1, 3, 3)
                .texOffs(74, 18).addBox(0, -8, -3, 1, 4, 1)
                .texOffs(74, 42).addBox(0, -8, -5, 1, 4, 1)
                .texOffs(40, 75).addBox(0, -8, -7, 1, 4, 1)
                .texOffs(46, 52).addBox(-2, -37, -3, 2, 7, 7)
                .texOffs(40, 66).addBox(-1, -33, -1, 2, 6, 3)
                .texOffs(70, 67).addBox(-1, -29, 3, 2, 2, 2)
                .texOffs(70, 71).addBox(-1, -29, -4, 2, 2, 2)
                .texOffs(54, 0).addBox(-6, -40, 3, 11, 2, 2)
                .texOffs(54, 4).addBox(-5, -40, -5, 10, 2, 2)
                .texOffs(0, 52).addBox(-6, -40, -5, 2, 2, 10)
                .texOffs(24, 52).addBox(4, -40, -5, 1, 2, 10)
                .texOffs(54, 8).addBox(2, -36, 23, 1, 19, 2)
                .texOffs(54, 29).addBox(2, -33, 17, 1, 19, 2)
                .texOffs(60, 8).addBox(2, -31, 12, 1, 19, 2)
                .texOffs(60, 29).addBox(2, -28, 7, 1, 19, 2)
                .texOffs(0, 64).addBox(2, -30, -10, 1, 19, 2)
                .texOffs(6, 64).addBox(2, -32, -15, 1, 19, 2)
                .texOffs(12, 64).addBox(2, -35, -20, 1, 19, 2)
                .texOffs(18, 64).addBox(2, -37, -25, 1, 19, 2), PartPose.offset(0, 24, 0));

        main.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(0, 26)
                        .addBox(-1, -1, -1, 2, 1, 25),
                PartPose.offsetAndRotation(2, -27, -2, 2.6678F, 0.1059F, 0.1162F));
        main.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1, -1, -1, 2, 1, 25),
                PartPose.offsetAndRotation(2, -26, 4, 0.4363F, 0, 0));
        main.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(56, 66)
                        .addBox(-1, -8, -1, 2, 8, 1),
                PartPose.offsetAndRotation(0, -12, -2, -0.3054F, 0, 0));
        main.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(50, 66)
                        .addBox(-1, -8, -1, 2, 8, 1),
                PartPose.offsetAndRotation(0, -12, 4, 0.2618F, 0, 0));
        main.addOrReplaceChild("detail_1", CubeListBuilder.create().texOffs(62, 73)
                        .addBox(0, -1, 0, 1, 5, 1),
                PartPose.offsetAndRotation(-1, -22, -3, 0.7418F, 0.0873F, 0));
        main.addOrReplaceChild("detail_2", CubeListBuilder.create().texOffs(72, 60)
                        .addBox(0, -1, 0, 1, 5, 1),
                PartPose.offsetAndRotation(-1, -23, -3, 0.7418F, 0.0873F, 0));
        main.addOrReplaceChild("detail_3", CubeListBuilder.create().texOffs(72, 54)
                        .addBox(0, -1, 0, 1, 5, 1),
                PartPose.offsetAndRotation(-1, -23, 4, -0.8727F, 0.0873F, 0));
        main.addOrReplaceChild("detail_4", CubeListBuilder.create().texOffs(72, 48)
                        .addBox(0, -1, 0, 1, 5, 1),
                PartPose.offsetAndRotation(-1, -24, 4, -0.8727F, 0.0873F, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
