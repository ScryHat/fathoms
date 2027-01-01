package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the tiger shark. Written by scripts/creatures.py: change it there. */
final class TigerSharkShape {
	private TigerSharkShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-7.0F, -6.0F, -12.0F, 14.0F, 11.0F, 22.0F)
				.texOffs(16, 33).addBox(-5.0F, 5.0F, -12.0F, 10.0F, 2.0F, 19.0F),
				PartPose.offset(0.0F, 14.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(74, 33).addBox(-6.0F, -5.0F, -11.0F, 12.0F, 9.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -12.0F, 0.06F, 0.0F, 0.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(0, 78).addBox(-5.0F, 0.0F, -9.0F, 10.0F, 5.0F, 10.0F)
				.texOffs(106, 93).addBox(-4.0F, 1.0F, -11.0F, 8.0F, 3.0F, 2.0F)
				.texOffs(90, 78).addBox(-4.0F, 5.0F, -8.0F, 8.0F, 2.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, -5.0F, -11.0F, 0.2F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(20, 57).addBox(-5.0F, 0.0F, -15.0F, 10.0F, 4.0F, 15.0F)
				.texOffs(56, 78).addBox(-4.0F, -2.0F, -14.0F, 8.0F, 2.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, -1.3173F, -4.0F, 0.2F, 0.0F, 0.0F));
		head.addOrReplaceChild("left_brow", CubeListBuilder.create()
				.texOffs(70, 93).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 6.0F),
				PartPose.offsetAndRotation(6.0F, -3.0F, -9.0F, 0.35F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_brow", CubeListBuilder.create()
				.texOffs(70, 93).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 6.0F),
				PartPose.offsetAndRotation(-6.0F, -3.0F, -9.0F, 0.35F, 0.0F, 0.0F));
		body.addOrReplaceChild("dorsal", CubeListBuilder.create()
				.texOffs(0, 57).addBox(-1.0F, -12.0F, 0.0F, 2.0F, 13.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, -5.0F, -5.0F, -0.7F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(0, 93).addBox(0.0F, -1.0F, 0.0F, 15.0F, 1.0F, 8.0F),
				PartPose.offsetAndRotation(6.0F, 4.0F, -6.0F, 0.0F, -0.6F, 0.4F));
		body.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(0, 93).addBox(-15.0F, -1.0F, 0.0F, 15.0F, 1.0F, 8.0F),
				PartPose.offsetAndRotation(-6.0F, 4.0F, -6.0F, 0.0F, 0.6F, -0.4F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(72, 0).addBox(-5.0F, -4.0F, 0.0F, 10.0F, 9.0F, 16.0F),
				PartPose.offset(0.0F, -1.0F, 9.0F));
		tail.addOrReplaceChild("left_pelvic", CubeListBuilder.create()
				.texOffs(86, 93).addBox(0.0F, 0.0F, 0.0F, 5.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(3.0F, 4.0F, 5.0F, 0.0F, -0.5F, 0.7F));
		tail.addOrReplaceChild("right_pelvic", CubeListBuilder.create()
				.texOffs(86, 93).addBox(-5.0F, 0.0F, 0.0F, 5.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(-3.0F, 4.0F, 5.0F, 0.0F, 0.5F, -0.7F));
		PartDefinition tailEnd = tail.addOrReplaceChild("tail_end", CubeListBuilder.create()
				.texOffs(70, 57).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 13.0F),
				PartPose.offset(0.0F, -1.0F, 15.0F));
		tailEnd.addOrReplaceChild("second_dorsal", CubeListBuilder.create()
				.texOffs(46, 93).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, -0.5F, 0.0F, 0.0F));
		tailEnd.addOrReplaceChild("anal", CubeListBuilder.create()
				.texOffs(58, 93).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, 2.0F, 0.5F, 0.0F, 0.0F));
		PartDefinition fluke = tailEnd.addOrReplaceChild("fluke", CubeListBuilder.create()
				.texOffs(40, 78).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 6.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, 10.0F));
		fluke.addOrReplaceChild("upper_fluke", CubeListBuilder.create()
				.texOffs(0, 33).addBox(-1.0F, -18.0F, 0.0F, 2.0F, 18.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, -0.75F, 0.0F, 0.0F));
		fluke.addOrReplaceChild("lower_fluke", CubeListBuilder.create()
				.texOffs(108, 57).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 1.0F, 0.65F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}
}
