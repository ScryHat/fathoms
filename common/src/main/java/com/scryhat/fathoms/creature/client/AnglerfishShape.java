package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the anglerfish. Written by scripts/creatures.py: change it there. */
final class AnglerfishShape {
	private AnglerfishShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -7.0F, -4.0F, 12.0F, 13.0F, 12.0F),
				PartPose.offset(0.0F, 17.0F, 0.0F));
		body.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(88, 0).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 5.0F, 6.0F)
				.texOffs(94, 25).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, -5.0F, -3.0F, -0.1F, 0.0F, 0.0F));
		body.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(0, 25).addBox(-6.0F, 0.0F, -9.0F, 12.0F, 4.0F, 7.0F)
				.texOffs(38, 25).addBox(-5.5F, -5.0F, -8.0F, 11.0F, 5.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, -2.0F, -0.1F, 0.0F, 0.0F));
		PartDefinition stalk = body.addOrReplaceChild("stalk", CubeListBuilder.create()
				.texOffs(72, 25).addBox(-0.5F, -10.0F, -0.5F, 1.0F, 10.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -6.0F, -2.0F, 0.45F, 0.0F, 0.0F));
		PartDefinition stalkEnd = stalk.addOrReplaceChild("stalk_end", CubeListBuilder.create()
				.texOffs(90, 25).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -9.5F, 0.0F, 1.25F, 0.0F, 0.0F));
		stalkEnd.addOrReplaceChild("lure", CubeListBuilder.create()
				.texOffs(0, 36).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		body.addOrReplaceChild("crest", CubeListBuilder.create()
				.texOffs(76, 25).addBox(0.0F, -4.0F, 0.0F, 0.0F, 4.0F, 7.0F),
				PartPose.offset(0.0F, -7.0F, 1.0F));
		body.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(12, 36).addBox(0.0F, 0.0F, 0.0F, 6.0F, 0.0F, 6.0F),
				PartPose.offsetAndRotation(6.0F, 2.0F, 1.0F, 0.0F, -0.5F, 0.5F));
		body.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(36, 36).addBox(-6.0F, 0.0F, 0.0F, 6.0F, 0.0F, 6.0F),
				PartPose.offsetAndRotation(-6.0F, 2.0F, 1.0F, 0.0F, 0.5F, -0.5F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(64, 0).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 8.0F, 6.0F),
				PartPose.offset(0.0F, -1.0F, 7.0F));
		tail.addOrReplaceChild("tail_fin", CubeListBuilder.create()
				.texOffs(48, 0).addBox(0.0F, -6.0F, 0.0F, 0.0F, 12.0F, 8.0F),
				PartPose.offset(0.0F, 0.0F, 5.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}
}
