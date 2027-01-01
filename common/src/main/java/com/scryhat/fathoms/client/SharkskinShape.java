package com.scryhat.fathoms.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the Sharkskin set. Written by scripts/gear.py: change it there. */
final class SharkskinShape {
	private SharkskinShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition gear = mesh.getRoot().addOrReplaceChild("gear", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 12).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 4.0F, 1.0F)
				.texOffs(0, 23).addBox(-5.0F, -9.0F, -6.0F, 10.0F, 3.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = gear.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, 0.0F, 3.0F, 4.0F, 9.0F, 3.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		body.addOrReplaceChild("fin", CubeListBuilder.create()
				.texOffs(0, 12).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 4.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 4.0F, -0.65F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(16, 12).addBox(-4.5F, 4.0F, 2.0F, 0.0F, 5.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(16, 12).addBox(4.5F, 4.0F, 2.0F, 0.0F, 5.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(14, 0).addBox(-3.6F, 11.0F, -13.0F, 7.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.15F, 0.0F));
		gear.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(14, 0).addBox(-3.4F, 11.0F, -13.0F, 7.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.15F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
