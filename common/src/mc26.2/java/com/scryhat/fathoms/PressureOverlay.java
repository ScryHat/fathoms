package com.scryhat.fathoms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

/** Darkens the edges of the screen of a player who is too deep, more and more until it hurts. Also the cracks in the window of a worn suit. */
public final class PressureOverlay {
	private static final Identifier TEXTURE = Fathoms.id("textures/misc/pressure.png");
	private static final Identifier WINDOW = Fathoms.id("textures/misc/cracks.png");
	/** The window of a metal suit is cracked when this much of the suit is left. */
	private static final float CRACKS = 0.25F;
	private static float shown;
	private static long last;

	private PressureOverlay() {
	}

	public static void draw(GuiGraphicsExtractor graphics) {
		long now = Util.getMillis();
		float passed = Math.min(now - last, 100) / (Dive.WARNING * 50F);
		last = now;
		Minecraft client = Minecraft.getInstance();
		boolean tooDeep = client.player != null && Depths.tooDeep(client.player) > 0;
		shown = Math.clamp(shown + (tooDeep ? passed : -passed * 5), 0, 1);
		if (shown > 0) {
			cover(graphics, TEXTURE, 0.3F + 0.7F * shown);
		}
		float left = client.player != null && client.options.getCameraType().isFirstPerson() ? DivingSuit.left(client.player) : 1;
		if (left <= CRACKS) {
			cover(graphics, WINDOW, 1 - 0.6F * left / CRACKS);
		}
	}

	private static void cover(GuiGraphicsExtractor graphics, Identifier texture, float strength) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0, 0, width, height, width, height, ARGB.white(strength));
	}
}
