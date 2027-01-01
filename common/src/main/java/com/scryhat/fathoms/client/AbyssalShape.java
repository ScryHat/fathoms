package com.scryhat.fathoms.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the Abyssal set. Written by scripts/gear.py: change it there. */
final class AbyssalShape {
	private AbyssalShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition gear = mesh.getRoot().addOrReplaceChild("gear", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition head = gear.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 38).addBox(-5.5F, -9.5F, -7.0F, 11.0F, 4.0F, 4.0F)
				.texOffs(0, 46).addBox(-4.0F, -5.5F, -6.0F, 8.0F, 4.0F, 1.0F)
				.texOffs(18, 46).addBox(-4.5F, -2.0F, -6.5F, 9.0F, 3.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_horn", CubeListBuilder.create()
				.texOffs(18, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(-4.0F, -8.0F, -1.0F, -0.9F, -0.25F, 0.0F));
		head.addOrReplaceChild("left_horn", CubeListBuilder.create()
				.texOffs(18, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(4.0F, -8.0F, -1.0F, -0.9F, 0.25F, 0.0F));
		PartDefinition body = gear.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.5F, -1.0F, 3.0F, 5.0F, 12.0F, 3.0F)
				.texOffs(28, 0).addBox(-5.0F, -1.0F, -3.06F, 10.0F, 14.0F, 0.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		body.addOrReplaceChild("spike_0", CubeListBuilder.create()
				.texOffs(30, 38).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 5.5F, -0.5F, 0.0F, 0.0F));
		body.addOrReplaceChild("spike_1", CubeListBuilder.create()
				.texOffs(30, 38).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 5.5F, -0.5F, 0.0F, 0.0F));
		body.addOrReplaceChild("spike_2", CubeListBuilder.create()
				.texOffs(30, 38).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 9.0F, 5.5F, -0.5F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(40, 15).addBox(-5.5F, -4.5F, -3.5F, 5.0F, 4.0F, 7.0F)
				.texOffs(0, 28).addBox(-5.0F, -0.5F, -3.5F, 2.0F, 3.0F, 7.0F)
				.texOffs(16, 0).addBox(-4.06F, 1.0F, -3.0F, 0.0F, 9.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(40, 15).addBox(0.5F, -4.5F, -3.5F, 5.0F, 4.0F, 7.0F)
				.texOffs(0, 28).addBox(3.0F, -0.5F, -3.5F, 2.0F, 3.0F, 7.0F)
				.texOffs(16, 0).addBox(4.06F, 1.0F, -3.0F, 0.0F, 9.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(42, 38).addBox(-2.0F, 3.5F, -4.0F, 4.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(42, 38).addBox(-2.0F, 3.5F, -4.0F, 4.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		gear.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(0, 15).addBox(-4.1F, 11.0F, -14.0F, 8.0F, 1.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.15F, 0.0F));
		gear.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(0, 15).addBox(-3.9F, 11.0F, -14.0F, 8.0F, 1.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.15F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
