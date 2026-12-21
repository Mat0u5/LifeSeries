package net.mat0u5.lifeseries.client.features.inbetween;

import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenFinalDeath;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.List;

public class InBetweenCreditsClient {
	private static final double LOGO_START = 3.5;
	private static final double LOGO_END = 10.35;
	private static final float LOGO_SIZE = 0.85f;
	private static final float LOGO_GROWTH = 0.155f;
	private static final int LOGO_TEXTURE_SIZE = 1080;

	private static final double BOOGEY_TEXT_FEATURING = 12.75;
	private static final double BOOGEY_TEXT_NAME = 16.6;
	private static final double BOOGEY_TEXT_AS = 19.2;
	private static final double BOOGEY_TEXT_FADE_OUT = 21;

	private static final Identifier LOGO = Seasons.FINAL_LIFE.getLogo();
	private record Page(double startTime, double endTime, String title, String subtitle) {}
	private static final List<Page> EXTRA_PAGES = List.of(
			new Page(24.6, 27.5, "§lLife Series", "§lby Grian"),
			new Page(28, 31, "§lRecreated", "§lby Mat0u5"),
			new Page(31.5, 34.5, "§lThank You", "§lfor playing!"),
			new Page(35, 38, "§c❤§e❤§a❤", "")
	);

	private static long start = -1;
	private static List<String> texts = List.of();
	private static boolean didHideHud = false;

	public static void onPacket(List<String> value) {
		texts = value;
		if (value.size() >= 2) {
			start = System.nanoTime() - (isActive() ? InBetweenFinalDeath.CREDITS_START * 50_000_000L : 0);
		}
		else {
			clear();
		}
	}

	public static void clear() {
		start = -1;
		if (didHideHud) {
			setHudHidden(false);
		}
		didHideHud = false;
	}

	public static boolean isActive() {
		return start >= 0;
	}

	private static boolean isHudHidden() {
		//? if <= 26.1 {
		/*return Minecraft.getInstance().options.hideGui;
		*///?} else {
		return Minecraft.getInstance().gui.hud.isHidden();
		//?}
	}

	private static void setHudHidden(boolean hidden) {
		if (isHudHidden() == hidden) return;
		//? if <= 26.1 {
		/*Minecraft.getInstance().options.hideGui = hidden;
		*///?} else {
		Minecraft.getInstance().gui.hud.toggle();
		//?}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (start < 0) return;
		double seconds = (System.nanoTime() - start) / 1.0E9;
		if (seconds > InBetweenFinalDeath.EXIT / 20.0 + 5) {
			clear();
			return;
		}
		if (!isHudHidden()) {
			setHudHidden(true);
			didHideHud = true;
		}
		if (seconds < InBetweenFinalDeath.BLACK_SCREEN / 20.0) return;

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 8000);
		*///?}
		graphics.fill(0, 0, width, height, 0xFF000000);
		double time = seconds - InBetweenFinalDeath.CREDITS_START / 20.0;
		if (time >= LOGO_START && time < LOGO_END) {
			float scale = height * (LOGO_SIZE + LOGO_GROWTH * (float) ((time - LOGO_START) / (LOGO_END - LOGO_START))) / LOGO_TEXTURE_SIZE;
			//? if <= 1.21.5 {
			/*graphics.pose().pushPose();
			graphics.pose().translate(width / 2f, height / 2f, 0);
			graphics.pose().scale(scale, scale, 1);
			*///?} else {
			graphics.pose().pushMatrix();
			graphics.pose().translate(width / 2f, height / 2f);
			graphics.pose().scale(scale, scale);
			//?}
			RenderUtils.texture(LOGO, -LOGO_TEXTURE_SIZE / 2f, -LOGO_TEXTURE_SIZE / 2f, LOGO_TEXTURE_SIZE, LOGO_TEXTURE_SIZE).render(graphics);
			//? if <= 1.21.5 {
			/*graphics.pose().popPose();
			*///?} else {
			graphics.pose().popMatrix();
			//?}
		}
		List<String> names = texts.subList(2, texts.size());
		if (!names.isEmpty()) {
			float nameScale = Math.min(height / 47f, height * 0.034f / names.size());
			for (String name : names) nameScale = Math.min(nameScale, width * 0.95f / Minecraft.getInstance().font.width(name));
			drawCreditsText(graphics, texts.get(0), height / 115f, 0.25f, getAlpha(time, BOOGEY_TEXT_FEATURING, 1, BOOGEY_TEXT_FADE_OUT, 3));
			for (int i = 0; i < names.size(); i++) {
				float y = 0.45f + (i - (names.size() - 1) / 2f) * 10 * nameScale / height;
				drawCreditsText(graphics, names.get(i), nameScale, y, getAlpha(time, BOOGEY_TEXT_NAME, 0.01, BOOGEY_TEXT_FADE_OUT, 3));
			}
			drawCreditsText(graphics, texts.get(1), height / 115f, 0.65f, getAlpha(time, BOOGEY_TEXT_AS, 1, BOOGEY_TEXT_FADE_OUT, 3));
		}
		for (Page page : EXTRA_PAGES) {
			float alpha = getAlpha(time, page.startTime(), 0.01, page.endTime(), 0.4);
			drawCreditsText(graphics, page.title(), height / 60f, 0.4f, alpha);
			drawCreditsText(graphics, page.subtitle(), height / 115f, 0.6f, alpha);
		}
		//? if <= 1.21.5
		//graphics.pose().popPose();
	}

	private static float getAlpha(double currentTime, double startFadeIn, double inSeconds, double startFadeOut, double outSeconds) {
		return (float) Math.max(0, Math.min(Math.min(1, (currentTime - startFadeIn) / inSeconds), 1 - (currentTime - startFadeOut) / outSeconds));
	}

	private static void drawCreditsText(GuiGraphicsExtractor graphics, String text, float scale, float y, float alpha) {
		if (text.isEmpty() || alpha < 0.02f) return;
		RenderUtils.text(text, graphics.guiWidth() / 2, Math.round(graphics.guiHeight() * y - 4 * scale)).anchorCenter().withShadow()
				.scaled(scale, scale).colored(Math.round(alpha * 255) << 24 | 0xFFFFFF).render(graphics, Minecraft.getInstance().font);
	}
}
