package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the leviathan. Written by scripts/creatures.py: change it there. */
final class LeviathanShape {
	private LeviathanShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(300, 98).addBox(-18.0F, -18.0F, -20.0F, 36.0F, 36.0F, 34.0F),
				PartPose.offset(0.0F, 3.0F, 0.0F));
		body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(200, 250).addBox(-14.0F, 0.0F, -44.0F, 28.0F, 14.0F, 46.0F)
				.texOffs(200, 312).addBox(-13.0F, 14.0F, -43.0F, 26.0F, 13.0F, 40.0F),
				PartPose.offsetAndRotation(0.0F, -12.0F, -18.0F, 0.08F, 0.0F, 0.0F));
		body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(352, 180).addBox(-15.0F, 0.0F, -47.0F, 30.0F, 14.0F, 48.0F)
				.texOffs(332, 312).addBox(-13.0F, -11.0F, -45.0F, 26.0F, 11.0F, 40.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -16.0F, 0.08F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_frill", CubeListBuilder.create()
				.texOffs(0, 371).addBox(0.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(17.0F, 0.0F, -4.0F, 0.0F, -1.25F, 0.0F));
		body.addOrReplaceChild("right_frill", CubeListBuilder.create()
				.texOffs(68, 371).addBox(-34.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(-17.0F, 0.0F, -4.0F, 0.0F, 1.25F, 0.0F));
		PartDefinition part0 = body.addOrReplaceChild("part0", CubeListBuilder.create()
				.texOffs(268, 0).addBox(-17.0F, -18.0F, -2.0F, 34.0F, 38.0F, 50.0F)
				.texOffs(0, 250).addBox(0.0F, -30.0F, -2.0F, 0.0F, 12.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 12.0F));
		PartDefinition part1 = part0.addOrReplaceChild("part1", CubeListBuilder.create()
				.texOffs(92, 0).addBox(-19.0F, -20.0F, -2.0F, 38.0F, 42.0F, 50.0F)
				.texOffs(132, 180).addBox(0.0F, -34.0F, -2.0F, 0.0F, 14.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part1.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(136, 371).addBox(0.0F, 0.0F, 0.0F, 52.0F, 0.0F, 26.0F),
				PartPose.offsetAndRotation(15.0F, 12.0F, 10.0F, 0.0F, -0.5F, 0.45F));
		part1.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(292, 371).addBox(-52.0F, 0.0F, 0.0F, 52.0F, 0.0F, 26.0F),
				PartPose.offsetAndRotation(-15.0F, 12.0F, 10.0F, 0.0F, 0.5F, -0.45F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create()
				.texOffs(92, 0).addBox(-19.0F, -20.0F, -2.0F, 38.0F, 42.0F, 50.0F)
				.texOffs(132, 180).addBox(0.0F, -34.0F, -2.0F, 0.0F, 14.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create()
				.texOffs(92, 0).addBox(-19.0F, -20.0F, -2.0F, 38.0F, 42.0F, 50.0F)
				.texOffs(132, 180).addBox(0.0F, -34.0F, -2.0F, 0.0F, 14.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part4 = part3.addOrReplaceChild("part4", CubeListBuilder.create()
				.texOffs(268, 0).addBox(-17.0F, -18.0F, -2.0F, 34.0F, 38.0F, 50.0F)
				.texOffs(0, 250).addBox(0.0F, -30.0F, -2.0F, 0.0F, 12.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part5 = part4.addOrReplaceChild("part5", CubeListBuilder.create()
				.texOffs(0, 98).addBox(-14.0F, -15.0F, -2.0F, 28.0F, 32.0F, 50.0F)
				.texOffs(100, 250).addBox(0.0F, -26.0F, -2.0F, 0.0F, 11.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part5.addOrReplaceChild("left_back_fin", CubeListBuilder.create()
				.texOffs(0, 411).addBox(0.0F, 0.0F, 0.0F, 30.0F, 0.0F, 18.0F),
				PartPose.offsetAndRotation(11.0F, 10.0F, 10.0F, 0.0F, -0.7F, 0.5F));
		part5.addOrReplaceChild("right_back_fin", CubeListBuilder.create()
				.texOffs(96, 411).addBox(-30.0F, 0.0F, 0.0F, 30.0F, 0.0F, 18.0F),
				PartPose.offsetAndRotation(-11.0F, 10.0F, 10.0F, 0.0F, 0.7F, -0.5F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create()
				.texOffs(156, 98).addBox(-11.0F, -12.0F, -2.0F, 22.0F, 26.0F, 50.0F)
				.texOffs(348, 250).addBox(0.0F, -22.0F, -2.0F, 0.0F, 10.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create()
				.texOffs(0, 180).addBox(-8.0F, -9.0F, -2.0F, 16.0F, 20.0F, 50.0F)
				.texOffs(0, 312).addBox(0.0F, -18.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part8 = part7.addOrReplaceChild("part8", CubeListBuilder.create()
				.texOffs(232, 180).addBox(-5.0F, -6.0F, -2.0F, 10.0F, 14.0F, 50.0F)
				.texOffs(100, 312).addBox(0.0F, -14.0F, -2.0F, 0.0F, 8.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part8.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 0).addBox(0.0F, -26.0F, -4.0F, 0.0F, 52.0F, 46.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
