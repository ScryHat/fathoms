package com.scryhat.fathoms.creature.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the models need to know. See SeaHunter. */
public class HunterState extends LivingEntityRenderState {
	float stroke;
	float strike;
	float hold;
	/** For the leviathan: how many of its parts are lit. */
	float lit;
	float inSight;
	/** For the long ones: how far each part turns from the one before, in radians. */
	float[] bendYaw = {};
	float[] bendPitch = {};
}
