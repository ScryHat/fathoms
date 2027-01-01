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
				.texOffs(648, 264).addBox(-22.0F, -21.0F, -20.0F, 44.0F, 42.0F, 34.0F),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition snout = body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(0, 430).addBox(-17.0F, -4.0F, -44.0F, 34.0F, 20.0F, 46.0F)
				.texOffs(312, 496).addBox(-16.0F, 16.0F, -43.0F, 32.0F, 14.0F, 40.0F),
				PartPose.offsetAndRotation(0.0F, -14.0F, -18.0F, 0.08F, 0.0F, 0.0F));
		snout.addOrReplaceChild("upper_fang0", CubeListBuilder.create()
				.texOffs(316, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-7.0F, 15.0F, -44.0F, -0.3F, 0.0F, 0.2F));
		snout.addOrReplaceChild("upper_fang1", CubeListBuilder.create()
				.texOffs(324, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(13.0F, 15.0F, -44.0F, -0.15F, 0.0F, -0.25F));
		snout.addOrReplaceChild("upper_fang2", CubeListBuilder.create()
				.texOffs(324, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -37.0F, 0.2F, 0.0F, 0.4F));
		snout.addOrReplaceChild("upper_fang3", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -27.0F, -0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang4", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -22.0F, 0.35F, 0.0F, 0.55F));
		snout.addOrReplaceChild("upper_fang5", CubeListBuilder.create()
				.texOffs(316, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -19.0F, 0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang6", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -9.0F, -0.2F, 0.0F, 0.35F));
		PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(140, 358).addBox(-19.0F, 0.0F, -49.0F, 38.0F, 20.0F, 50.0F)
				.texOffs(456, 496).addBox(-16.0F, -12.0F, -47.0F, 32.0F, 12.0F, 42.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -16.0F, 0.08F, 0.0F, 0.0F));
		jaw.addOrReplaceChild("lower_fang0", CubeListBuilder.create()
				.texOffs(324, 554).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-14.0F, 1.0F, -47.0F, 0.25F, 0.0F, 0.3F));
		jaw.addOrReplaceChild("lower_fang1", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(7.0F, 1.0F, -47.0F, 0.35F, 0.0F, -0.15F));
		jaw.addOrReplaceChild("lower_fang2", CubeListBuilder.create()
				.texOffs(316, 554).addBox(-1.0F, -16.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -38.0F, -0.2F, 0.0F, 0.35F));
		jaw.addOrReplaceChild("lower_fang3", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -30.0F, 0.3F, 0.0F, -0.4F));
		jaw.addOrReplaceChild("lower_fang4", CubeListBuilder.create()
				.texOffs(324, 554).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -18.0F, -0.35F, 0.0F, -0.2F));
		jaw.addOrReplaceChild("lower_fang5", CubeListBuilder.create()
				.texOffs(332, 554).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(340, 554).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -15.0F, 0.15F, 0.0F, 0.5F));
		body.addOrReplaceChild("left_frill", CubeListBuilder.create()
				.texOffs(0, 554).addBox(0.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(21.0F, 0.0F, 0.0F, 0.0F, -1.25F, 0.0F));
		body.addOrReplaceChild("right_frill", CubeListBuilder.create()
				.texOffs(68, 554).addBox(-34.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(-21.0F, 0.0F, 0.0F, 0.0F, 1.25F, 0.0F));
		PartDefinition part0 = body.addOrReplaceChild("part0", CubeListBuilder.create()
				.texOffs(348, 264).addBox(-12.0F, -13.0F, -2.0F, 24.0F, 28.0F, 50.0F)
				.texOffs(708, 496).addBox(-15.0F, -16.0F, -4.0F, 30.0F, 34.0F, 14.0F)
				.texOffs(632, 430).addBox(0.0F, -22.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 12.0F));
		PartDefinition part1 = part0.addOrReplaceChild("part1", CubeListBuilder.create()
				.texOffs(612, 138).addBox(-26.0F, -27.0F, -2.0F, 52.0F, 56.0F, 50.0F)
				.texOffs(804, 264).addBox(-29.0F, -30.0F, -4.0F, 58.0F, 62.0F, 14.0F)
				.texOffs(100, 0).addBox(0.0F, -111.0F, -2.0F, 0.0F, 84.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part1.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(200, 0).addBox(0.0F, 0.0F, 0.0F, 130.0F, 0.0F, 126.0F),
				PartPose.offsetAndRotation(23.0F, 10.0F, 6.0F, 0.0F, -0.1F, 0.42F));
		part1.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(0, 138).addBox(-130.0F, 0.0F, 0.0F, 130.0F, 0.0F, 126.0F),
				PartPose.offsetAndRotation(-23.0F, 10.0F, 6.0F, 0.0F, 0.1F, -0.42F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create()
				.texOffs(0, 264).addBox(-21.0F, -21.0F, -2.0F, 42.0F, 44.0F, 50.0F)
				.texOffs(288, 430).addBox(-24.0F, -24.0F, -4.0F, 48.0F, 50.0F, 14.0F)
				.texOffs(0, 0).addBox(0.0F, -109.0F, -2.0F, 0.0F, 88.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create()
				.texOffs(496, 264).addBox(-13.0F, -13.0F, -2.0F, 26.0F, 28.0F, 50.0F)
				.texOffs(796, 496).addBox(-16.0F, -16.0F, -4.0F, 32.0F, 34.0F, 14.0F)
				.texOffs(512, 138).addBox(0.0F, -87.0F, -2.0F, 0.0F, 74.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part4 = part3.addOrReplaceChild("part4", CubeListBuilder.create()
				.texOffs(184, 264).addBox(-16.0F, -16.0F, -2.0F, 32.0F, 34.0F, 50.0F)
				.texOffs(604, 496).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 40.0F, 14.0F)
				.texOffs(412, 430).addBox(0.0F, -29.0F, -2.0F, 0.0F, 13.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part4.addOrReplaceChild("left_back_fin", CubeListBuilder.create()
				.texOffs(316, 358).addBox(0.0F, 0.0F, 0.0F, 72.0F, 0.0F, 68.0F),
				PartPose.offsetAndRotation(14.0F, 8.0F, 6.0F, 0.0F, -0.15F, 0.4F));
		part4.addOrReplaceChild("right_back_fin", CubeListBuilder.create()
				.texOffs(596, 358).addBox(-72.0F, 0.0F, 0.0F, 72.0F, 0.0F, 68.0F),
				PartPose.offsetAndRotation(-14.0F, 8.0F, 6.0F, 0.0F, 0.15F, -0.4F));
		PartDefinition part5 = part4.addOrReplaceChild("part5", CubeListBuilder.create()
				.texOffs(0, 358).addBox(-10.0F, -10.0F, -2.0F, 20.0F, 22.0F, 50.0F)
				.texOffs(888, 496).addBox(-13.0F, -13.0F, -4.0F, 26.0F, 28.0F, 14.0F)
				.texOffs(732, 430).addBox(0.0F, -19.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create()
				.texOffs(160, 430).addBox(-7.0F, -7.0F, -2.0F, 14.0F, 16.0F, 50.0F)
				.texOffs(136, 554).addBox(-10.0F, -10.0F, -4.0F, 20.0F, 22.0F, 14.0F)
				.texOffs(832, 430).addBox(0.0F, -15.0F, -2.0F, 0.0F, 8.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create()
				.texOffs(512, 430).addBox(-5.0F, -5.0F, -2.0F, 10.0F, 12.0F, 50.0F)
				.texOffs(204, 554).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 18.0F, 14.0F)
				.texOffs(112, 496).addBox(0.0F, -12.0F, -2.0F, 0.0F, 7.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part8 = part7.addOrReplaceChild("part8", CubeListBuilder.create()
				.texOffs(0, 496).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 8.0F, 50.0F)
				.texOffs(264, 554).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 14.0F, 14.0F)
				.texOffs(212, 496).addBox(0.0F, -9.0F, -2.0F, 0.0F, 6.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part8.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(816, 138).addBox(0.0F, -26.0F, -4.0F, 0.0F, 52.0F, 46.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		return LayerDefinition.create(mesh, 1024, 1024);
	}
}
