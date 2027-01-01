package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the whale shark. Written by scripts/creatures.py: change it there. */
final class WhaleSharkShape {
	private WhaleSharkShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-17.0F, -12.0F, -31.0F, 34.0F, 23.0F, 56.0F),
				PartPose.offset(0.0F, 4.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 134).addBox(-17.0F, -11.0F, -19.0F, 34.0F, 17.0F, 20.0F),
				PartPose.offset(0.0F, -1.0F, -31.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(150, 171).addBox(-16.0F, 0.0F, -7.0F, 32.0F, 8.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, -11.0F, -19.0F, 0.04F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(0, 171).addBox(-16.0F, 0.0F, -19.0F, 32.0F, 5.0F, 19.0F),
				PartPose.offsetAndRotation(0.0F, -3.4872F, -6.6667F, 0.04F, 0.0F, 0.0F));
		body.addOrReplaceChild("dorsal", CubeListBuilder.create()
				.texOffs(180, 134).addBox(-1.5F, -17.0F, 0.0F, 3.0F, 18.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, -11.0F, -12.0F, -0.7F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(0, 195).addBox(0.0F, -1.0F, 0.0F, 32.0F, 2.0F, 13.0F),
				PartPose.offsetAndRotation(16.0F, 10.0F, -16.0F, 0.0F, -0.6F, 0.4F));
		body.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(0, 195).addBox(-32.0F, -1.0F, 0.0F, 32.0F, 2.0F, 13.0F),
				PartPose.offsetAndRotation(-16.0F, 10.0F, -16.0F, 0.0F, 0.6F, -0.4F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 79).addBox(-12.0F, -10.0F, 0.0F, 24.0F, 17.0F, 38.0F),
				PartPose.offset(0.0F, -1.0F, 24.0F));
		tail.addOrReplaceChild("left_pelvic", CubeListBuilder.create()
				.texOffs(126, 195).addBox(0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(9.0F, 6.0F, 12.0F, 0.0F, -0.5F, 0.7F));
		tail.addOrReplaceChild("right_pelvic", CubeListBuilder.create()
				.texOffs(126, 195).addBox(-7.0F, 0.0F, 0.0F, 7.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(-9.0F, 6.0F, 12.0F, 0.0F, 0.5F, -0.7F));
		PartDefinition tailEnd = tail.addOrReplaceChild("tail_end", CubeListBuilder.create()
				.texOffs(108, 134).addBox(-6.0F, -9.0F, 0.0F, 12.0F, 11.0F, 24.0F),
				PartPose.offset(0.0F, -1.0F, 37.0F));
		tailEnd.addOrReplaceChild("second_dorsal", CubeListBuilder.create()
				.texOffs(90, 195).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 6.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.5F, 0.0F, 0.0F));
		tailEnd.addOrReplaceChild("anal", CubeListBuilder.create()
				.texOffs(108, 195).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 6.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 2.0F, 0.5F, 0.0F, 0.0F));
		PartDefinition fluke = tailEnd.addOrReplaceChild("fluke", CubeListBuilder.create()
				.texOffs(124, 171).addBox(-1.5F, -5.5F, 0.0F, 3.0F, 11.0F, 10.0F),
				PartPose.offset(0.0F, -3.5F, 21.0F));
		fluke.addOrReplaceChild("upper_fluke", CubeListBuilder.create()
				.texOffs(124, 79).addBox(-1.5F, -32.0F, 0.0F, 3.0F, 32.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, -2.6667F, 1.0F, -0.75F, 0.0F, 0.0F));
		fluke.addOrReplaceChild("lower_fluke", CubeListBuilder.create()
				.texOffs(102, 171).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 16.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 2.6667F, 1.0F, 0.65F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
