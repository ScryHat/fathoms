package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the reef shark. Written by scripts/creatures.py: change it there. */
final class ReefSharkShape {
	private ReefSharkShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 5.0F, 11.0F),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.06F, 0.0F, 0.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(44, 16).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 2.0F, 4.0F)
				.texOffs(24, 31).addBox(-1.0F, 2.0F, -2.0F, 2.0F, 1.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, 0.2F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(0, 25).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 1.0F, 5.0F)
				.texOffs(32, 25).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, -0.4323F, -1.6667F, 0.2F, 0.0F, 0.0F));
		body.addOrReplaceChild("dorsal", CubeListBuilder.create()
				.texOffs(20, 16).addBox(-0.5F, -5.0F, 0.0F, 1.0F, 6.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, -2.0F, -0.7F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(42, 25).addBox(0.0F, -1.0F, 0.0F, 6.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(2.0F, 1.0F, -3.0F, 0.0F, -0.6F, 0.4F));
		body.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(42, 25).addBox(-6.0F, -1.0F, 0.0F, 6.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(-2.0F, 1.0F, -3.0F, 0.0F, 0.6F, -0.4F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(34, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 4.0F, 7.0F),
				PartPose.offset(0.0F, -1.0F, 4.0F));
		tail.addOrReplaceChild("left_pelvic", CubeListBuilder.create()
				.texOffs(0, 31).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(1.0F, 2.0F, 2.0F, 0.0F, -0.5F, 0.7F));
		tail.addOrReplaceChild("right_pelvic", CubeListBuilder.create()
				.texOffs(0, 31).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(-1.0F, 2.0F, 2.0F, 0.0F, 0.5F, -0.7F));
		PartDefinition tailEnd = tail.addOrReplaceChild("tail_end", CubeListBuilder.create()
				.texOffs(28, 16).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 3.0F, 6.0F),
				PartPose.offset(0.0F, -1.0F, 6.0F));
		tailEnd.addOrReplaceChild("second_dorsal", CubeListBuilder.create()
				.texOffs(12, 31).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.5F, 0.0F, 0.0F));
		tailEnd.addOrReplaceChild("anal", CubeListBuilder.create()
				.texOffs(18, 31).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, 2.0F, 0.5F, 0.0F, 0.0F));
		PartDefinition fluke = tailEnd.addOrReplaceChild("fluke", CubeListBuilder.create()
				.texOffs(18, 25).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 3.0F, 3.0F),
				PartPose.offset(0.0F, 1.5F, 3.0F));
		fluke.addOrReplaceChild("upper_fluke", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-0.5F, -8.0F, 0.0F, 1.0F, 8.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.75F, 0.0F, 0.0F));
		fluke.addOrReplaceChild("lower_fluke", CubeListBuilder.create()
				.texOffs(26, 25).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 4.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.65F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
