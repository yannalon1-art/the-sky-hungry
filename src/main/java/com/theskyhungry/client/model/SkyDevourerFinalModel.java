package com.theskyhungry.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class SkyDevourerFinalModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation("theskyhungry", "sky_devourer_final"), "main");
    private final ModelPart bb_main;

    public SkyDevourerFinalModel(ModelPart root) {
        this.bb_main = root.getChild("bb_main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bb_main = partdefinition.addOrReplaceChild("bb_main", CubeListBuilder.create()
                .texOffs(14, 7).addBox(-1.0F, -20.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(14, 0).addBox(2.0F, -29.0F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 10).addBox(-1.0F, -17.0F, -3.0F, 1.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(26, 4).addBox(-1.0F, -18.0F, 3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 27).addBox(-1.0F, -18.0F, -4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(26, 0).addBox(0.0F, -24.0F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(26, 12).addBox(0.0F, -24.0F, 3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(14, 14).addBox(-1.0F, -1.0F, -4.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 18).addBox(-1.0F, -1.0F, 1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        bb_main.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 18).addBox(-1.0F, -2.0F, -9.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.0F, -22.0F, 4.0F, 0.0F, 0.0F, -0.2182F));

        bb_main.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                .texOffs(24, 7).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(4, 22).addBox(-1.0F, -2.0F, -10.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.0F, -11.0F, 4.0F, 0.0F, 0.0F, -0.2182F));

        bb_main.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                .texOffs(12, 27).addBox(0.0F, -2.0F, -2.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(8, 27).addBox(0.0F, -2.0F, -11.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, -14.0F, 6.0F, 0.0F, 0.0F, -0.4363F));

        bb_main.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                .texOffs(4, 27).addBox(-1.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(24, 24).addBox(-1.0F, -7.0F, -5.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.0873F));

        bb_main.addOrReplaceChild("cube_r5", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-1.0F, -15.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(12, 18).addBox(-1.0F, -15.0F, -5.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.0436F));

        bb_main.addOrReplaceChild("cube_r6", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-1.0F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.4363F));

        bb_main.addOrReplaceChild("cube_r7", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -4.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -20.0F, 0.0F, 0.0F, 0.0F, 0.4363F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
