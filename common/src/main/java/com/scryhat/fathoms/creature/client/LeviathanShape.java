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
				.texOffs(0, 190).addBox(-22.0F, -21.0F, -20.0F, 44.0F, 42.0F, 34.0F),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition snout = body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(716, 190).addBox(-17.0F, -4.0F, -44.0F, 34.0F, 20.0F, 46.0F)
				.texOffs(100, 330).addBox(-16.0F, 16.0F, -43.0F, 32.0F, 14.0F, 40.0F),
				PartPose.offsetAndRotation(0.0F, -14.0F, -18.0F, 0.08F, 0.0F, 0.0F));
		snout.addOrReplaceChild("upper_fang0", CubeListBuilder.create()
				.texOffs(584, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-7.0F, 15.0F, -44.0F, -0.3F, 0.0F, 0.2F));
		snout.addOrReplaceChild("upper_fang1", CubeListBuilder.create()
				.texOffs(592, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(13.0F, 15.0F, -44.0F, -0.15F, 0.0F, -0.25F));
		snout.addOrReplaceChild("upper_fang2", CubeListBuilder.create()
				.texOffs(592, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -37.0F, 0.2F, 0.0F, 0.4F));
		snout.addOrReplaceChild("upper_fang3", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -27.0F, -0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang4", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -22.0F, 0.35F, 0.0F, 0.55F));
		snout.addOrReplaceChild("upper_fang5", CubeListBuilder.create()
				.texOffs(584, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 16.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(17.0F, 15.0F, -19.0F, 0.3F, 0.0F, -0.35F));
		snout.addOrReplaceChild("upper_fang6", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, 9.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-17.0F, 15.0F, -9.0F, -0.2F, 0.0F, 0.35F));
		PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(540, 190).addBox(-19.0F, 0.0F, -49.0F, 38.0F, 20.0F, 50.0F)
				.texOffs(244, 330).addBox(-16.0F, -12.0F, -47.0F, 32.0F, 12.0F, 42.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -16.0F, 0.08F, 0.0F, 0.0F));
		jaw.addOrReplaceChild("lower_fang0", CubeListBuilder.create()
				.texOffs(592, 386).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-14.0F, 1.0F, -47.0F, 0.25F, 0.0F, 0.3F));
		jaw.addOrReplaceChild("lower_fang1", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(7.0F, 1.0F, -47.0F, 0.35F, 0.0F, -0.15F));
		jaw.addOrReplaceChild("lower_fang2", CubeListBuilder.create()
				.texOffs(584, 386).addBox(-1.0F, -16.0F, -1.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -38.0F, -0.2F, 0.0F, 0.35F));
		jaw.addOrReplaceChild("lower_fang3", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -30.0F, 0.3F, 0.0F, -0.4F));
		jaw.addOrReplaceChild("lower_fang4", CubeListBuilder.create()
				.texOffs(592, 386).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(-18.5F, 1.0F, -18.0F, -0.35F, 0.0F, -0.2F));
		jaw.addOrReplaceChild("lower_fang5", CubeListBuilder.create()
				.texOffs(600, 386).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
				.texOffs(608, 386).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(18.5F, 1.0F, -15.0F, 0.15F, 0.0F, 0.5F));
		body.addOrReplaceChild("left_frill", CubeListBuilder.create()
				.texOffs(268, 386).addBox(0.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(21.0F, 0.0F, 0.0F, 0.0F, -1.25F, 0.0F));
		body.addOrReplaceChild("right_frill", CubeListBuilder.create()
				.texOffs(336, 386).addBox(-34.0F, -20.0F, 0.0F, 34.0F, 40.0F, 0.0F),
				PartPose.offsetAndRotation(-21.0F, 0.0F, 0.0F, 0.0F, 1.25F, 0.0F));
		PartDefinition part0 = body.addOrReplaceChild("part0", CubeListBuilder.create()
				.texOffs(608, 106).addBox(-12.0F, -13.0F, -2.0F, 24.0F, 28.0F, 50.0F)
				.texOffs(496, 330).addBox(-15.0F, -16.0F, -4.0F, 30.0F, 34.0F, 14.0F)
				.texOffs(444, 266).addBox(0.0F, -22.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 12.0F));
		PartDefinition part1 = part0.addOrReplaceChild("part1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-26.0F, -27.0F, -2.0F, 52.0F, 56.0F, 50.0F)
				.texOffs(156, 190).addBox(-29.0F, -30.0F, -4.0F, 58.0F, 62.0F, 14.0F)
				.texOffs(508, 106).addBox(0.0F, -57.0F, -2.0F, 0.0F, 30.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part1.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(480, 0).addBox(0.0F, 0.0F, 0.0F, 88.0F, 0.0F, 84.0F),
				PartPose.offsetAndRotation(23.0F, 10.0F, 6.0F, 0.0F, -0.1F, 0.42F));
		part1.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(0, 106).addBox(-88.0F, 0.0F, 0.0F, 88.0F, 0.0F, 84.0F),
				PartPose.offsetAndRotation(-23.0F, 10.0F, 6.0F, 0.0F, 0.1F, -0.42F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create()
				.texOffs(296, 0).addBox(-21.0F, -21.0F, -2.0F, 42.0F, 44.0F, 50.0F)
				.texOffs(0, 266).addBox(-24.0F, -24.0F, -4.0F, 48.0F, 50.0F, 14.0F)
				.texOffs(300, 190).addBox(0.0F, -45.0F, -2.0F, 0.0F, 24.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create()
				.texOffs(756, 106).addBox(-13.0F, -13.0F, -2.0F, 26.0F, 28.0F, 50.0F)
				.texOffs(584, 330).addBox(-16.0F, -16.0F, -4.0F, 32.0F, 34.0F, 14.0F)
				.texOffs(344, 266).addBox(0.0F, -23.0F, -2.0F, 0.0F, 10.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part4 = part3.addOrReplaceChild("part4", CubeListBuilder.create()
				.texOffs(344, 106).addBox(-16.0F, -16.0F, -2.0F, 32.0F, 34.0F, 50.0F)
				.texOffs(392, 330).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 40.0F, 14.0F)
				.texOffs(124, 266).addBox(0.0F, -29.0F, -2.0F, 0.0F, 13.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part4.addOrReplaceChild("left_back_fin", CubeListBuilder.create()
				.texOffs(676, 330).addBox(0.0F, 0.0F, 0.0F, 48.0F, 0.0F, 46.0F),
				PartPose.offsetAndRotation(14.0F, 8.0F, 6.0F, 0.0F, -0.15F, 0.4F));
		part4.addOrReplaceChild("right_back_fin", CubeListBuilder.create()
				.texOffs(0, 386).addBox(-48.0F, 0.0F, 0.0F, 48.0F, 0.0F, 46.0F),
				PartPose.offsetAndRotation(-14.0F, 8.0F, 6.0F, 0.0F, 0.15F, -0.4F));
		PartDefinition part5 = part4.addOrReplaceChild("part5", CubeListBuilder.create()
				.texOffs(400, 190).addBox(-10.0F, -10.0F, -2.0F, 20.0F, 22.0F, 50.0F)
				.texOffs(188, 386).addBox(-13.0F, -13.0F, -4.0F, 26.0F, 28.0F, 14.0F)
				.texOffs(544, 266).addBox(0.0F, -19.0F, -2.0F, 0.0F, 9.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create()
				.texOffs(876, 190).addBox(-7.0F, -7.0F, -2.0F, 14.0F, 16.0F, 50.0F)
				.texOffs(404, 386).addBox(-10.0F, -10.0F, -4.0F, 20.0F, 22.0F, 14.0F)
				.texOffs(644, 266).addBox(0.0F, -15.0F, -2.0F, 0.0F, 8.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create()
				.texOffs(224, 266).addBox(-5.0F, -5.0F, -2.0F, 10.0F, 12.0F, 50.0F)
				.texOffs(472, 386).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 18.0F, 14.0F)
				.texOffs(856, 266).addBox(0.0F, -12.0F, -2.0F, 0.0F, 7.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		PartDefinition part8 = part7.addOrReplaceChild("part8", CubeListBuilder.create()
				.texOffs(744, 266).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 8.0F, 50.0F)
				.texOffs(532, 386).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 14.0F, 14.0F)
				.texOffs(0, 330).addBox(0.0F, -9.0F, -2.0F, 0.0F, 6.0F, 50.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		part8.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(204, 0).addBox(0.0F, -26.0F, -4.0F, 0.0F, 52.0F, 46.0F),
				PartPose.offset(0.0F, 0.0F, 48.0F));
		return LayerDefinition.create(mesh, 1024, 512);
	}
}
