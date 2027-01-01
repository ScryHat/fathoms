package com.scryhat.fathoms.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the metal diving suits. Written by scripts/gear.py: change it there. */
final class MetalSuitShape {
	private MetalSuitShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition gear = mesh.getRoot().addOrReplaceChild("gear", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 10.0F, 10.0F)
				.texOffs(80, 0).addBox(-6.0F, -8.0F, -4.0F, 12.0F, 8.0F, 8.0F)
				.texOffs(40, 0).addBox(-4.0F, -8.0F, -6.0F, 8.0F, 8.0F, 12.0F)
				.texOffs(0, 33).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 1.0F, 8.0F)
				.texOffs(96, 33).addBox(-3.0F, -7.0F, -7.0F, 6.0F, 6.0F, 1.0F)
				.texOffs(86, 33).addBox(6.0F, -6.0F, -2.0F, 1.0F, 4.0F, 4.0F)
				.texOffs(86, 33).addBox(-7.0F, -6.0F, -2.0F, 1.0F, 4.0F, 4.0F)
				.texOffs(38, 42).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(68, 20).addBox(-5.5F, -1.2F, -4.5F, 11.0F, 2.0F, 9.0F)
				.texOffs(30, 20).addBox(-4.0F, 1.0F, 3.0F, 3.0F, 9.0F, 3.0F)
				.texOffs(30, 20).addBox(1.0F, 1.0F, 3.0F, 3.0F, 9.0F, 3.0F)
				.texOffs(12, 42).addBox(-4.5F, 4.0F, 2.6F, 9.0F, 1.0F, 4.0F)
				.texOffs(110, 33).addBox(-2.0F, 3.0F, -4.0F, 4.0F, 5.0F, 1.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(42, 20).addBox(-5.0F, -4.0F, -3.5F, 6.0F, 5.0F, 7.0F)
				.texOffs(32, 33).addBox(-4.5F, 7.0F, -3.5F, 7.0F, 2.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(42, 20).addBox(-1.0F, -4.0F, -3.5F, 6.0F, 5.0F, 7.0F)
				.texOffs(32, 33).addBox(-2.5F, 7.0F, -3.5F, 7.0F, 2.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-2.0F, 4.0F, -4.0F, 4.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-2.0F, 4.0F, -4.0F, 4.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-4.1F, 8.0F, -6.0F, 6.0F, 4.0F, 9.0F)
				.texOffs(60, 33).addBox(-4.1F, 6.0F, -3.5F, 6.0F, 2.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-1.9F, 8.0F, -6.0F, 6.0F, 4.0F, 9.0F)
				.texOffs(60, 33).addBox(-1.9F, 6.0F, -3.5F, 6.0F, 2.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}
}
