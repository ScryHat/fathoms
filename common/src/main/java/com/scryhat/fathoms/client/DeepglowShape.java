package com.scryhat.fathoms.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the Deepglow set. Written by scripts/gear.py: change it there. */
final class DeepglowShape {
	private DeepglowShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition gear = mesh.getRoot().addOrReplaceChild("gear", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition head = gear.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 32).addBox(-4.0F, -7.0F, -7.0F, 8.0F, 6.0F, 2.0F)
				.texOffs(24, 32).addBox(-5.6F, -6.0F, -3.0F, 1.0F, 3.0F, 3.0F)
				.texOffs(24, 32).addBox(4.6F, -6.0F, -3.0F, 1.0F, 3.0F, 3.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition stalk = head.addOrReplaceChild("stalk", CubeListBuilder.create()
				.texOffs(20, 32).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 0.5F, 0.0F, 0.0F));
		stalk.addOrReplaceChild("lure", CubeListBuilder.create()
				.texOffs(32, 32).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, -6.0F, 0.0F));
		gear.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(12, 0).addBox(-5.0F, -1.0F, -3.06F, 10.0F, 14.0F, 0.0F)
				.texOffs(36, 20).addBox(-4.5F, 1.0F, 3.0F, 4.0F, 8.0F, 3.0F)
				.texOffs(36, 20).addBox(0.5F, 1.0F, 3.0F, 4.0F, 8.0F, 3.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.06F, -3.0F, -3.0F, 0.0F, 14.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(0, 0).addBox(4.06F, -3.0F, -3.0F, 0.0F, 14.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(32, 0).addBox(-2.56F, 0.0F, -2.0F, 0.0F, 9.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(32, 0).addBox(2.56F, 0.0F, -2.0F, 0.0F, 9.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-3.6F, 11.0F, -13.0F, 7.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.15F, 0.0F));
		gear.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-3.4F, 11.0F, -13.0F, 7.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.15F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
