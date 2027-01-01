package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the great white shark. Written by scripts/creatures.py: change it there. */
final class GreatWhiteSharkShape {
	private GreatWhiteSharkShape() {
	}

	static LayerDefinition create() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-13.0F, -11.0F, -21.0F, 26.0F, 22.0F, 38.0F)
				.texOffs(140, 60).addBox(-10.0F, 11.0F, -21.0F, 20.0F, 2.0F, 30.0F),
				PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 60).addBox(-11.0F, -10.0F, -19.0F, 22.0F, 17.0F, 20.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -21.0F, 0.06F, 0.0F, 0.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(164, 97).addBox(-9.0F, 0.0F, -14.0F, 18.0F, 9.0F, 15.0F)
				.texOffs(0, 146).addBox(-6.0F, 1.0F, -18.0F, 12.0F, 5.0F, 4.0F)
				.texOffs(60, 129).addBox(-8.0F, 9.0F, -13.0F, 16.0F, 3.0F, 13.0F),
				PartPose.offsetAndRotation(0.0F, -10.0F, -19.0F, 0.2F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(0, 97).addBox(-9.0F, 0.0F, -25.0F, 18.0F, 7.0F, 25.0F)
				.texOffs(0, 129).addBox(-8.0F, -3.0F, -24.0F, 16.0F, 3.0F, 14.0F),
				PartPose.offsetAndRotation(0.0F, -3.317F, -6.6667F, 0.2F, 0.0F, 0.0F));
		body.addOrReplaceChild("dorsal", CubeListBuilder.create()
				.texOffs(108, 60).addBox(-1.5F, -21.0F, 0.0F, 3.0F, 22.0F, 13.0F),
				PartPose.offsetAndRotation(0.0F, -10.0F, -8.0F, -0.7F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_fin", CubeListBuilder.create()
				.texOffs(118, 129).addBox(0.0F, -1.0F, 0.0F, 27.0F, 2.0F, 12.0F),
				PartPose.offsetAndRotation(12.0F, 10.0F, -10.0F, 0.0F, -0.6F, 0.4F));
		body.addOrReplaceChild("right_fin", CubeListBuilder.create()
				.texOffs(118, 129).addBox(-27.0F, -1.0F, 0.0F, 27.0F, 2.0F, 12.0F),
				PartPose.offsetAndRotation(-12.0F, 10.0F, -10.0F, 0.0F, 0.6F, -0.4F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(128, 0).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 16.0F, 26.0F),
				PartPose.offset(0.0F, -1.0F, 16.0F));
		tail.addOrReplaceChild("left_pelvic", CubeListBuilder.create()
				.texOffs(32, 146).addBox(0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(6.0F, 6.0F, 8.0F, 0.0F, -0.5F, 0.7F));
		tail.addOrReplaceChild("right_pelvic", CubeListBuilder.create()
				.texOffs(32, 146).addBox(-7.0F, 0.0F, 0.0F, 7.0F, 2.0F, 7.0F),
				PartPose.offsetAndRotation(-6.0F, 6.0F, 8.0F, 0.0F, 0.5F, -0.7F));
		PartDefinition tailEnd = tail.addOrReplaceChild("tail_end", CubeListBuilder.create()
				.texOffs(108, 97).addBox(-5.0F, -8.0F, 0.0F, 10.0F, 9.0F, 18.0F),
				PartPose.offset(0.0F, -1.0F, 25.0F));
		tailEnd.addOrReplaceChild("second_dorsal", CubeListBuilder.create()
				.texOffs(196, 129).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 6.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, -8.0F, 1.0F, -0.5F, 0.0F, 0.0F));
		tailEnd.addOrReplaceChild("anal", CubeListBuilder.create()
				.texOffs(214, 129).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 6.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, 0.5F, 0.0F, 0.0F));
		PartDefinition fluke = tailEnd.addOrReplaceChild("fluke", CubeListBuilder.create()
				.texOffs(230, 97).addBox(-1.5F, -4.5F, 0.0F, 3.0F, 9.0F, 9.0F),
				PartPose.offset(0.0F, -3.5F, 15.0F));
		fluke.addOrReplaceChild("upper_fluke", CubeListBuilder.create()
				.texOffs(84, 60).addBox(-1.5F, -28.0F, 0.0F, 3.0F, 28.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, 1.0F, -0.75F, 0.0F, 0.0F));
		fluke.addOrReplaceChild("lower_fluke", CubeListBuilder.create()
				.texOffs(86, 97).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 20.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 1.0F, 0.65F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
