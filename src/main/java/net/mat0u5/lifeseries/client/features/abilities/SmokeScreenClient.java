package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects.MuffledEffect;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

//? if <= 1.21
//import com.mojang.blaze3d.systems.RenderSystem;
//? if >= 1.21.2 && <= 1.21.5
//import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 1.21.6 && <= 26.3
//import net.minecraft.client.renderer.pipeline.RenderPipelines;
//? if > 26.3
import net.minecraft.client.gui.GuiPipeline;

public class SmokeScreenClient {
	private static final Identifier VIGNETTE_TEXTURE = IdentifierHelper.lifeseries("textures/misc/smoke_screen_vignette.png");
	private static final float DARK_SECONDS = 1.7f;
	private static final float OPEN_SECONDS = 0.4f;
	private static final float DARK_ALPHA = 0.92f;
	private static final float FADE_OUT_SECONDS = 0.2f;
	private static long startTime = -1;
	private static long endTime = -1;
	private static Set<UUID> affectedPlayers = Set.of();

	public static void onMuffledPayload(List<String> payload) {
		affectedPlayers = payload.stream().map(UUID::fromString).collect(Collectors.toSet());
		LocalPlayer player = Minecraft.getInstance().player;
		boolean affected = player != null && isAffected(player);
		MuffledEffect.setEnabled(affected);

		if (affected == (startTime >= 0 && endTime < 0)) return;
		long now = System.nanoTime();
		if (affected) {
			startTime = now;
			endTime = -1;
		}
		else if (startTime >= 0) {
			endTime = now;
		}
	}

	public static boolean isAffected(Entity entity) {
		return affectedPlayers.contains(entity.getUUID());
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (startTime < 0) return;
		long now = System.nanoTime();
		float strength = 1;
		if (endTime >= 0) {
			strength = 1 - (now - endTime)/1.0E9f / FADE_OUT_SECONDS;
			if (strength <= 0) {
				startTime = -1;
				endTime = -1;
				return;
			}
		}
		float seconds = (now - startTime)/1.0E9f;
		float open = OtherUtils.clamp((seconds - DARK_SECONDS) / OPEN_SECONDS, 0, 1);
		float darkAlpha = DARK_ALPHA * (1 - open * open * (3 - 2 * open)) * strength;

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, -500);
		*///?}
		//? if <= 1.21 {
		/*RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		graphics.setColor(0, 0, 0, strength);
		graphics.blit(VIGNETTE_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height);
		graphics.setColor(1, 1, 1, 1);
		RenderSystem.disableBlend();
		*///?} else if <= 1.21.5 {
		/*graphics.blit(RenderType::guiTextured, VIGNETTE_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height, argb(strength));
		*///?} else if <= 26.3 {
		/*graphics.blit(RenderPipelines.GUI_TEXTURED, VIGNETTE_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height, argb(strength));
		*///?} else {
		graphics.blit(GuiPipeline.TEXTURED, VIGNETTE_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height, argb(strength));
		//?}
		if (darkAlpha > 0) graphics.fill(0, 0, width, height, argb(darkAlpha));
		//? if <= 1.21.5
		//graphics.pose().popPose();
	}

	private static int argb(float alpha) {
		return Math.round(OtherUtils.clamp(alpha, 0, 1) * 255) << 24;
	}

	public static void reset() {
		startTime = -1;
		endTime = -1;
		affectedPlayers = Set.of();
		MuffledEffect.reset();
	}
}
