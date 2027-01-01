package com.scryhat.fathoms.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the Kelp set. Written by scripts/gear.py: change it there. */
final class KelpShape {
	private KelpShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition gear = mesh.getRoot().addOrReplaceChild("gear", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 13).addBox(-4.0F, -6.0F, -7.0F, 8.0F, 5.0F, 2.0F)
				.texOffs(16, 0).addBox(5.0F, -12.0F, -3.0F, 1.0F, 10.0F, 1.0F)
				.texOffs(20, 13).addBox(1.0F, -2.0F, -6.0F, 5.0F, 1.0F, 3.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, 1.0F, 3.0F, 4.0F, 9.0F, 4.0F)
				.texOffs(36, 13).addBox(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(20, 0).addBox(-3.1F, 11.0F, -12.0F, 6.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.15F, 0.0F));
		gear.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(20, 0).addBox(-2.9F, 11.0F, -12.0F, 6.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.15F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
