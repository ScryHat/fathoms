package com.scryhat.fathoms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

/** Darkens the edges of the screen of a player who is too deep, more and more until it hurts. */
public final class PressureOverlay {
	private static final Identifier TEXTURE = Fathoms.id("textures/misc/pressure.png");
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
			int width = graphics.guiWidth();
			int height = graphics.guiHeight();
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, width, height, width, height, ARGB.white(0.3F + 0.7F * shown));
		}
	}
}
