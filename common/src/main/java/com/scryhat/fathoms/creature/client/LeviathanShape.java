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
				.texOffs(752, 262).addBox(-22.0F, -21.0F, -20.0F, 44.0F, 42.0F, 34.0F),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition snout = body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(0, 434).addBox(-17.0F, -4.0F, -44.0F, 34.0F, 20.0F, 46.0F)
				.texOffs(310, 500).addBox(-16.0F, 16.0F, -43.0F, 32.0F, 14.0F, 40.0F),
				PartPose.offsetAndRotation(0.0F, -14.0F, -18.0F, 0.08F, 0.0F, 0.0F));
		snout.addOrReplaceChild("upper_fang0", CubeListBuilder.create()
				.texOffs(120, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-7.0F, 15.0F, -44.0F, -0.3F, 0.0F, 0.2F));
		snout.addOrReplaceChild("upper_fang1", CubeListBuilder.create()
				.texOffs(128, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(13.0F, 15.0F, -44.0F, -0.15F, 0.0F, -0.25F));
		snout.addOrReplaceChild("upper_fang2", CubeListBuilder.create()
				.texOffs(128, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -37.0F, 0.2F, 0.0F, 0.4F));
		snout.addOrReplaceChild("upper_fang3", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -27.0F, -0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang4", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -22.0F, 0.35F, 0.0F, 0.55F));
		snout.addOrReplaceChild("upper_fang5", CubeListBuilder.create()
				.texOffs(120, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -19.0F, 0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang6", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -9.0F, -0.2F, 0.0F, 0.35F));
		PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(144, 360).addBox(-19.0F, 0.0F, -49.0F, 38.0F, 20.0F, 50.0F)
				.texOffs(454, 500).addBox(-16.0F, -12.0F, -47.0F, 32.0F, 12.0F, 42.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -16.0F, 0.08F, 0.0F, 0.0F));
		jaw.addOrReplaceChild("lower_fang0", CubeListBuilder.create()
				.texOffs(128, 558).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-14.0F, 1.0F, -47.0F, 0.25F, 0.0F, 0.3F));
		jaw.addOrReplaceChild("lower_fang1", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(7.0F, 1.0F, -47.0F, 0.35F, 0.0F, -0.15F));
		jaw.addOrReplaceChild("lower_fang2", CubeListBuilder.create()
				.texOffs(120, 558).addBox(-1.0F, -16.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -38.0F, -0.2F, 0.0F, 0.35F));
		jaw.addOrReplaceChild("lower_fang3", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -30.0F, 0.3F, 0.0F, -0.4F));
		jaw.addOrReplaceChild("lower_fang4", CubeListBuilder.create()
				.texOffs(128, 558).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -18.0F, -0.35F, 0.0F, -0.2F));
		jaw.addOrReplaceChild("lower_fang5", CubeListBuilder.create()
				.texOffs(136, 558).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(144, 558).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -15.0F, 0.15F, 0.0F, 0.5F));
		body.addOrReplaceChild("left_frill", CubeListBuilder.create()
				.texOffs(882, 500).addBox(0.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(21.0F, 0.0F, 0.0F, 0.0F, -1.25F, 0.0F));
		body.addOrReplaceChild("right_frill", CubeListBuilder.create()
				.texOffs(950, 500).addBox(-34.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(-21.0F, 0.0F, 0.0F, 0.0F, 1.25F, 0.0F));
		PartDefinition part0 = body.addOrReplaceChild("part0", CubeListBuilder.create()
				.texOffs(596, 262).addBox(-14.0F, -14.5F, -2.0F, 28.0F, 31.0F, 50.0F)
				.texOffs(702, 500).addBox(-17.0F, -17.5F, 10.0F, 34.0F, 37.0F, 14.0F)
				.texOffs(0, 500).addBox(-20.5F, -21.0F, 22.0F, 41.0F, 44.0F, 14.0F)
				.texOffs(288, 434).addBox(-23.5F, -24.5F, 34.0F, 47.0F, 51.0F, 14.0F)
				.texOffs(746, 434).addBox(0.0F, -23.5F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 12.0F));
		PartDefinition part1 = part0.addOrReplaceChild("part1", CubeListBuilder.create()
				.texOffs(612, 136).addBox(-26.0F, -27.0F, -2.0F, 52.0F, 56.0F, 50.0F)
				.texOffs(100, 0).addBox(0.0F, -112.0F, -2.0F, 0.0F, 85.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part1.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(300, 0).addBox(0.0F, 0.0F, 0.0F, 130.0F, 0.0F, 126.0F),
				PartPose.offsetAndRotation(23.0F, 10.0F, 6.0F, 0.0F, -0.1F, 0.42F));
		part1.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(0, 136).addBox(-130.0F, 0.0F, 0.0F, 130.0F, 0.0F, 126.0F),
				PartPose.offsetAndRotation(-23.0F, 10.0F, 6.0F, 0.0F, 0.1F, -0.42F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create()
				.texOffs(816, 136).addBox(-24.0F, -25.0F, -2.0F, 48.0F, 52.0F, 50.0F)
				.texOffs(320, 360).addBox(-25.0F, -26.0F, -4.0F, 50.0F, 54.0F, 14.0F)
				.texOffs(0, 0).addBox(0.0F, -111.0F, -2.0F, 0.0F, 86.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create()
				.texOffs(92, 262).addBox(-20.0F, -20.5F, -2.0F, 40.0F, 43.0F, 50.0F)
				.texOffs(410, 434).addBox(-23.0F, -23.5F, -4.0F, 46.0F, 49.0F, 14.0F)
				.texOffs(200, 0).addBox(0.0F, -100.5F, -2.0F, 0.0F, 80.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part4 = part3.addOrReplaceChild("part4", CubeListBuilder.create()
				.texOffs(436, 262).addBox(-15.0F, -15.5F, -2.0F, 30.0F, 33.0F, 50.0F)
				.texOffs(602, 500).addBox(-18.0F, -18.5F, -4.0F, 36.0F, 39.0F, 14.0F)
				.texOffs(512, 136).addBox(0.0F, -77.5F, -2.0F, 0.0F, 62.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part5 = part4.addOrReplaceChild("part5", CubeListBuilder.create()
				.texOffs(272, 262).addBox(-16.0F, -16.5F, -2.0F, 32.0F, 35.0F, 50.0F)
				.texOffs(530, 434).addBox(0.0F, -29.5F, -2.0F, 0.0F, 13.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part5.addOrReplaceChild("left_back_fin", CubeListBuilder.create()
				.texOffs(448, 360).addBox(0.0F, 0.0F, 0.0F, 72.0F, 0.0F, 68.0F),
				PartPose.offsetAndRotation(14.0F, 8.0F, 6.0F, 0.0F, -0.15F, 0.4F));
		part5.addOrReplaceChild("right_back_fin", CubeListBuilder.create()
				.texOffs(728, 360).addBox(-72.0F, 0.0F, 0.0F, 72.0F, 0.0F, 68.0F),
				PartPose.offsetAndRotation(-14.0F, 8.0F, 6.0F, 0.0F, 0.15F, -0.4F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create()
				.texOffs(0, 360).addBox(-11.0F, -11.0F, -2.0F, 22.0F, 24.0F, 50.0F)
				.texOffs(798, 500).addBox(-14.0F, -14.0F, -4.0F, 28.0F, 30.0F, 14.0F)
				.texOffs(846, 434).addBox(0.0F, -20.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create()
				.texOffs(160, 434).addBox(-7.0F, -7.0F, -2.0F, 14.0F, 16.0F, 50.0F)
				.texOffs(0, 558).addBox(-10.0F, -10.0F, -4.0F, 20.0F, 22.0F, 14.0F)
				.texOffs(110, 500).addBox(0.0F, -15.0F, -2.0F, 0.0F, 8.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part8 = part7.addOrReplaceChild("part8", CubeListBuilder.create()
				.texOffs(630, 434).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 10.0F, 50.0F)
				.texOffs(68, 558).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 14.0F, 14.0F)
				.texOffs(210, 500).addBox(0.0F, -10.0F, -2.0F, 0.0F, 6.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part8.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 262).addBox(0.0F, -26.0F, -4.0F, 0.0F, 52.0F, 46.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		return LayerDefinition.create(mesh, 1024, 1024);
	}
}
