package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the Snatcher, a squid that hunts. Written by scripts/creatures.py: change it there. */
final class SnatcherShape {
	private SnatcherShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 26).addBox(-8.0F, -8.0F, -2.0F, 16.0F, 16.0F, 4.0F)
				.texOffs(0, 0).addBox(-7.0F, -7.0F, 2.0F, 14.0F, 14.0F, 12.0F),
				PartPose.offset(0.0F, 14.0F, 0.0F));
		PartDefinition mantleMiddle = body.addOrReplaceChild("mantle_middle", CubeListBuilder.create()
				.texOffs(52, 0).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 11.0F),
				PartPose.offset(0.0F, 0.0F, 13.0F));
		PartDefinition mantleEnd = mantleMiddle.addOrReplaceChild("mantle_end", CubeListBuilder.create()
				.texOffs(0, 46).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 9.0F)
				.texOffs(0, 93).addBox(-2.0F, -2.0F, 9.0F, 4.0F, 4.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, 10.0F));
		mantleEnd.addOrReplaceChild("left_wing", CubeListBuilder.create()
				.texOffs(34, 46).addBox(0.0F, 0.5F, -3.0F, 13.0F, 0.0F, 17.0F),
				PartPose.offsetAndRotation(5.0F, 0.0F, -1.0F, 0.0F, -0.15F, 0.12F));
		mantleEnd.addOrReplaceChild("right_wing", CubeListBuilder.create()
				.texOffs(0, 63).addBox(-13.0F, 0.5F, -3.0F, 13.0F, 0.0F, 17.0F),
				PartPose.offsetAndRotation(-5.0F, 0.0F, -1.0F, 0.0F, 0.15F, -0.12F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(40, 26).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 10.0F)
				.texOffs(90, 63).addBox(4.0F, -4.0F, -8.0F, 2.0F, 7.0F, 7.0F)
				.texOffs(108, 63).addBox(-6.0F, -4.0F, -8.0F, 2.0F, 7.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, -2.0F));
		head.addOrReplaceChild("left_brow", CubeListBuilder.create()
				.texOffs(82, 80).addBox(-1.0F, -2.0F, -1.0F, 3.0F, 2.0F, 8.0F),
				PartPose.offsetAndRotation(5.0F, -4.0F, -8.0F, 0.3F, 0.0F, 0.25F));
		head.addOrReplaceChild("right_brow", CubeListBuilder.create()
				.texOffs(82, 80).addBox(-2.0F, -2.0F, -1.0F, 3.0F, 2.0F, 8.0F),
				PartPose.offsetAndRotation(-5.0F, -4.0F, -8.0F, 0.3F, 0.0F, -0.25F));
		head.addOrReplaceChild("upper_beak", CubeListBuilder.create()
				.texOffs(18, 93).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -9.0F, 0.1F, 0.0F, 0.0F));
		head.addOrReplaceChild("lower_beak", CubeListBuilder.create()
				.texOffs(36, 93).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, -9.0F, -0.1F, 0.0F, 0.0F));
		PartDefinition arm0 = head.addOrReplaceChild("arm0", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(1.3394F, -3.2336F, -8.0F, -0.3F, 0.0F, 0.3927F));
		PartDefinition middle = arm0.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm1 = head.addOrReplaceChild("arm1", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(3.2336F, -1.3394F, -8.0F, -0.3F, 0.0F, 1.1781F));
		PartDefinition middle2 = arm1.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle2.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm2 = head.addOrReplaceChild("arm2", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(3.2336F, 1.3394F, -8.0F, -0.3F, 0.0F, 1.9635F));
		PartDefinition middle3 = arm2.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle3.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm3 = head.addOrReplaceChild("arm3", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(1.3394F, 3.2336F, -8.0F, -0.3F, 0.0F, 2.7489F));
		PartDefinition middle4 = arm3.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle4.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm4 = head.addOrReplaceChild("arm4", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(-1.3394F, 3.2336F, -8.0F, -0.3F, 0.0F, 3.5343F));
		PartDefinition middle5 = arm4.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle5.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm5 = head.addOrReplaceChild("arm5", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(-3.2336F, 1.3394F, -8.0F, -0.3F, 0.0F, 4.3197F));
		PartDefinition middle6 = arm5.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle6.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm6 = head.addOrReplaceChild("arm6", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(-3.2336F, -1.3394F, -8.0F, -0.3F, 0.0F, 5.1051F));
		PartDefinition middle7 = arm6.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle7.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition arm7 = head.addOrReplaceChild("arm7", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-2.0F, -2.0F, -11.0F, 3.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(-1.3394F, -3.2336F, -8.0F, -0.3F, 0.0F, 5.8905F));
		PartDefinition middle8 = arm7.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(0, 80).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.18F, 0.0F, 0.0F));
		middle8.addOrReplaceChild("end", CubeListBuilder.create()
				.texOffs(104, 80).addBox(-1.0F, 0.0F, -9.0F, 1.0F, 1.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition leftTentacle = head.addOrReplaceChild("left_tentacle", CubeListBuilder.create()
				.texOffs(80, 26).addBox(-1.0F, -1.0F, -18.0F, 2.0F, 2.0F, 18.0F),
				PartPose.offsetAndRotation(2.0F, 1.0F, -8.0F, -0.05F, -0.12F, 0.0F));
		PartDefinition middle9 = leftTentacle.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(80, 26).addBox(-1.0F, -1.0F, -18.0F, 2.0F, 2.0F, 18.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.08F, 0.1F, 0.0F));
		middle9.addOrReplaceChild("club", CubeListBuilder.create()
				.texOffs(26, 80).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 2.0F, 11.0F)
				.texOffs(56, 80).addBox(-2.0F, 1.0F, -10.0F, 4.0F, 2.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.1F, 0.0F, 0.0F));
		PartDefinition rightTentacle = head.addOrReplaceChild("right_tentacle", CubeListBuilder.create()
				.texOffs(80, 26).addBox(-1.0F, -1.0F, -18.0F, 2.0F, 2.0F, 18.0F),
				PartPose.offsetAndRotation(-2.0F, 1.0F, -8.0F, -0.05F, 0.12F, 0.0F));
		PartDefinition middle10 = rightTentacle.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(80, 26).addBox(-1.0F, -1.0F, -18.0F, 2.0F, 2.0F, 18.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.08F, -0.1F, 0.0F));
		middle10.addOrReplaceChild("club", CubeListBuilder.create()
				.texOffs(26, 80).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 2.0F, 11.0F)
				.texOffs(56, 80).addBox(-2.0F, 1.0F, -10.0F, 4.0F, 2.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.1F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}
}
