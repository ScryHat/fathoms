package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the giant eel. Written by scripts/creatures.py: change it there. */
final class GiantEelShape {
	private GiantEelShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 60).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 11.0F),
				PartPose.offset(0.0F, 14.0F, 0.0F));
		body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(68, 83).addBox(-4.0F, 0.0F, -13.0F, 8.0F, 5.0F, 14.0F)
				.texOffs(158, 83).addBox(-3.5F, 5.0F, -12.5F, 7.0F, 3.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, 0.12F, 0.0F, 0.0F));
		body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(112, 83).addBox(-4.5F, 0.0F, -13.0F, 9.0F, 4.0F, 14.0F)
				.texOffs(194, 83).addBox(-3.5F, -3.0F, -12.5F, 7.0F, 3.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 0.92F, -4.0F, 0.12F, 0.0F, 0.0F));
		body.addOrReplaceChild("throat", CubeListBuilder.create()
				.texOffs(0, 104).addBox(-2.0F, -2.0F, -10.0F, 4.0F, 4.0F, 10.0F)
				.texOffs(28, 104).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, 1.0F, 5.0F));
		PartDefinition part0 = body.addOrReplaceChild("part0", CubeListBuilder.create()
				.texOffs(116, 0).addBox(-5.5F, -5.5F, -1.0F, 11.0F, 13.0F, 17.0F)
				.texOffs(182, 60).addBox(0.0F, -9.5F, -1.0F, 0.0F, 4.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 4.0F));
		PartDefinition part1 = part0.addOrReplaceChild("part1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -6.0F, -1.0F, 12.0F, 14.0F, 17.0F)
				.texOffs(46, 60).addBox(0.0F, -11.0F, -1.0F, 0.0F, 5.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create()
				.texOffs(58, 0).addBox(-6.0F, -6.0F, -1.0F, 12.0F, 14.0F, 17.0F)
				.texOffs(80, 60).addBox(0.0F, -11.0F, -1.0F, 0.0F, 5.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create()
				.texOffs(172, 0).addBox(-5.5F, -5.5F, -1.0F, 11.0F, 13.0F, 17.0F)
				.texOffs(114, 60).addBox(0.0F, -10.5F, -1.0F, 0.0F, 5.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part4 = part3.addOrReplaceChild("part4", CubeListBuilder.create()
				.texOffs(0, 31).addBox(-5.0F, -5.0F, -1.0F, 10.0F, 12.0F, 17.0F)
				.texOffs(148, 60).addBox(0.0F, -10.0F, -1.0F, 0.0F, 5.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part5 = part4.addOrReplaceChild("part5", CubeListBuilder.create()
				.texOffs(54, 31).addBox(-4.0F, -4.5F, -1.0F, 8.0F, 11.0F, 17.0F)
				.texOffs(216, 60).addBox(0.0F, -8.5F, -1.0F, 0.0F, 4.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create()
				.texOffs(104, 31).addBox(-3.0F, -3.5F, -1.0F, 6.0F, 9.0F, 17.0F)
				.texOffs(0, 83).addBox(0.0F, -7.5F, -1.0F, 0.0F, 4.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create()
				.texOffs(180, 31).addBox(-2.0F, -2.5F, -1.0F, 4.0F, 7.0F, 17.0F)
				.texOffs(34, 83).addBox(0.0F, -5.5F, -1.0F, 0.0F, 3.0F, 17.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		part7.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(150, 31).addBox(0.0F, -6.0F, -1.0F, 0.0F, 11.0F, 15.0F),
				PartPose.offset(0.0F, 0.0F, 16.0F));
		return LayerDefinition.create(mesh, 256, 128);
	}
}
