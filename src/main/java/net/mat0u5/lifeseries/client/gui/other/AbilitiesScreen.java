package net.mat0u5.lifeseries.client.gui.other;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.client.events.ClientKeybinds;
import net.mat0u5.lifeseries.client.features.abilities.AbilitiesClient;
import net.mat0u5.lifeseries.client.utils.ClientUtils;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityIcon;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoice;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.mat0u5.matlib.client.utils.TextColors;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//? if >= 1.21.2 && <= 1.21.5
//import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 1.21.6 && <= 26.3
//import net.minecraft.client.renderer.pipeline.RenderPipelines;
//? if > 26.3
import net.minecraft.client.gui.GuiPipeline;
//? if <= 26.3 {
/*import net.minecraft.client.gui.screens.inventory.InventoryScreen;
*///?} else {
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
//?}
//? if >= 1.21.9
import net.minecraft.client.input.KeyEvent;

public class AbilitiesScreen extends Screen {
	private static final float LIST_START = 0.4F;
	private static final float FEET_Y = 0.73F;
	private static final float PLAYER_SIZE = 0.285F;
	private static final int TITLE_Y = 10;
	private static final int LIST_TOP = 26;
	private static final int LIST_BOTTOM_MARGIN = 6;
	private static final int ROW_HEIGHT = 28;
	private static final int ROW_GAP = 2;
	private static final int TEXT_X = 30;
	private static final int TOOLTIP_WIDTH = 200;
	private static final int HEARTS_PER_ROW = 10;
	private static final int BACKGROUND_TOP = TextColors.argb(190, 15, 15, 15);
	private static final int BACKGROUND_BOTTOM = TextColors.argb(210, 15, 15, 15);
	private static final int LIST_BACKGROUND = TextColors.argb(55, 0, 0, 0);
	private static final int HOVER_COLOR = TextColors.argb(50, 255, 255, 255);
	private static final int SCROLLBAR_COLOR = TextColors.argb(35, 255, 255, 255);
	private static final int SCROLLBAR_THUMB_COLOR = TextColors.argb(135, 255, 255, 255);

	private static final int PLAYER_CLIP = 5; // Below the feet
	//? if <= 1.20
	//private static final Identifier ICONS = IdentifierHelper.vanilla("textures/gui/icons.png");

	private final List<AbilityEntry> rows = new ArrayList<>();
	@Nullable
	private List<AbilitiesClient.ActiveAbility> shownAbilities;
	private double bonusHearts;
	private int listX;
	private double scroll;

	public AbilitiesScreen() {
		super(Component.literal("Powerups"));
	}

	@Override
	protected void init() {
		listX = Math.round(width * LIST_START);
		shownAbilities = null;
	}

	private void updateRows() {
		List<AbilitiesClient.ActiveAbility> abilities = AbilitiesClient.getActiveAbilities();
		if (abilities == shownAbilities) return;
		shownAbilities = abilities;
		rows.clear();
		bonusHearts = 0;
		for (AbilitiesClient.ActiveAbility ability : abilities) {
			rows.add(new AbilityEntry(ability));
			bonusHearts += ability.hearts();
		}
	}

	private int listBottom() {
		return height - LIST_BOTTOM_MARGIN;
	}

	private int maxScroll() {
		int listHeight = rows.stream().mapToInt(row -> row.height + ROW_GAP).sum() - ROW_GAP;
		return Math.max(0, listHeight - (listBottom() - LIST_TOP));
	}

	//~ renames_26_1_volatile
	@Override
	//? if <= 1.20 {
	/*public void extractBackground(GuiGraphicsExtractor graphics) {}
	*///?} else if <= 26.3 {
	/*public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {}
	*///?} else {
	public void extractBackground(GuiGraphicsExtractor graphics) {}
	//?}

	@Override
	//? if <= 26.3 {
	/*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
	*///?} else {
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
	//?}
	//~ !renames_26_1_volatile
		updateRows();
		scroll = OtherUtils.clamp(scroll, 0, maxScroll());

		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, -500);
		*///?}
		graphics.fillGradient(0, 0, width, height, BACKGROUND_TOP, BACKGROUND_BOTTOM);
		graphics.fill(listX, 0, width, height, LIST_BACKGROUND);
		//? if <= 1.21.5
		//graphics.pose().popPose();

		LocalPlayer player = minecraft.player;
		if (player != null) {
			renderPlayer(graphics, player, mouseX, mouseY);
		}

		RenderUtils.text(title, listX + 8, TITLE_Y).colored(TextColors.PURE_WHITE).withShadow().render(graphics, font);
		int bottom = listBottom();
		AbilityEntry hoveredEntry = null;
		graphics.enableScissor(listX, LIST_TOP, width, bottom);
		int y = LIST_TOP - (int) scroll;
		for (AbilityEntry row : rows) {
			boolean isHovered = mouseX >= listX + 4 && mouseX < width - 4 && mouseY >= Math.max(y, LIST_TOP) && mouseY < Math.min(y + row.height, bottom);
			if (isHovered) {
				hoveredEntry = row;
			}
			if (y + row.height > LIST_TOP && y < bottom) {
				renderRow(graphics, row, y, isHovered);
			}
			y += row.height + ROW_GAP;
		}
		graphics.disableScissor();
		renderScrollbar(graphics, bottom);

		if (hoveredEntry != null) {
			//? if <= 1.21.5 {
			/*graphics.renderTooltip(font, hoveredEntry.tooltip, DefaultTooltipPositioner.INSTANCE, mouseX, mouseY);
			*///?} else {
			graphics.setTooltipForNextFrame(font, hoveredEntry.tooltip, DefaultTooltipPositioner.INSTANCE, mouseX, mouseY, false);
			//?}
		}
	}

	private void renderPlayer(GuiGraphicsExtractor graphics, LocalPlayer player, int mouseX, int mouseY) {
		int centerX = listX / 2;
		int feetY = Math.round(height * FEET_Y);
		int size = Math.round(Math.min(height * PLAYER_SIZE, listX * 0.55F));
		int centerY = Math.round(feetY - size * player.getBbHeight() / player.getScale() / 2);
		graphics.enableScissor(0, 0, listX, feetY + PLAYER_CLIP);
		//? if <= 1.20 {
		/*InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, centerX, feetY, size, centerX - mouseX, centerY - mouseY, player);
		*///?} else if <= 26.3 {
		/*InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, centerX - size, centerY - size * 6 / 5, centerX + size, centerY + size * 6 / 5, size, 0, mouseX, mouseY, player);
		*///?} else {
		EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, centerX - size, centerY - size * 6 / 5, centerX + size, centerY + size * 6 / 5, size, 0, player);
		//?}
		graphics.disableScissor();

		boolean hardcore = player.level().getLevelData().isHardcore();
		int heartsY = feetY + 7;
		int hearts = Mth.ceil(player.getMaxHealth() / 2);
		int health = Mth.ceil(player.getHealth());
		int left = centerX - (Math.min(hearts, HEARTS_PER_ROW) * 8 + 1) / 2;
		for (int i = 0; i < hearts; i++) {
			int x = left + i % HEARTS_PER_ROW * 8;
			int y = heartsY + i / HEARTS_PER_ROW * 10;
			heart(graphics, "container", hardcore, x, y);
			if (health >= i * 2 + 2) heart(graphics, "full", hardcore, x, y);
			else if (health == i * 2 + 1) heart(graphics, "half", hardcore, x, y);
		}
		if (bonusHearts == 0) return;

		Component bonus = Component.empty()
				.append(Component.literal(InBetweenChoice.formattedHearts(bonusHearts)).withStyle(ChatFormatting.WHITE))
				.append(Component.literal(" from powerups").withStyle(ChatFormatting.GRAY));
		int lineX = centerX - (12 + font.width(bonus)) / 2;
		int lineY = heartsY + (Math.max(hearts, 1) - 1) / HEARTS_PER_ROW * 10 + 14;
		heart(graphics, "container", hardcore, lineX, lineY - 1);
		heart(graphics, "full", hardcore, lineX, lineY - 1);
		RenderUtils.text(bonus, lineX + 12, lineY).colored(TextColors.PURE_WHITE).withShadow().render(graphics, font);
	}

	private void renderRow(GuiGraphicsExtractor graphics, AbilityEntry row, int y, boolean hovered) {
		if (hovered) {
			graphics.fill(listX + 4, y, width - 4, y + row.height, HOVER_COLOR);
		}
		int iconY = y + (row.height - 16) / 2;
		if (row.summonedPlayer != null) {
			Identifier skin = ClientUtils.getSkinTexture(row.summonedPlayer);
			RenderUtils.texture(skin, listX + 8, iconY, 8, 8).outSize(16, 16).uv(8, 8).textureSize(64, 64).render(graphics);
			RenderUtils.texture(skin, listX + 8, iconY, 8, 8).outSize(16, 16).uv(40, 8).textureSize(64, 64).render(graphics);
		}
		else if (row.icon.isTexture()) {
			RenderUtils.texture(row.icon.texture(), listX + 7, iconY - 1, 18, 18).render(graphics);
		}
		else {
			//~ renames_26_1_volatile
			graphics.item(row.item, listX + 8, iconY);
			//~ !renames_26_1_volatile
		}
		RenderUtils.text(row.name, listX + TEXT_X, y + 4).colored(TextColors.PURE_WHITE).withShadow().render(graphics, font);
		for (int i = 0; i < row.description.size(); i++) {
			RenderUtils.text(row.description.get(i), listX + TEXT_X, y + 15 + i * font.lineHeight).colored(TextColors.PURE_WHITE).withShadow().render(graphics, font);
		}
		int heartsY = y + (row.height - 15) / 2;
		if (row.heartTexture != null) {
			RenderUtils.texture(row.heartTexture.texture(), width - 8 - row.heartTexture.width(), heartsY, row.heartTexture.width(), row.heartTexture.height()).render(graphics);
		}
		else {
			RenderUtils.text(row.fallbackHeartText, width - 8, heartsY + 3).anchorRight().colored(TextColors.PURE_WHITE).withShadow().render(graphics, font);
		}
	}

	private void renderScrollbar(GuiGraphicsExtractor graphics, int bottom) {
		int maxScroll = maxScroll();
		if (maxScroll <= 0) return;
		int view = bottom - LIST_TOP;
		int thumb = Math.max(10, view * view / (view + maxScroll));
		int thumbY = LIST_TOP + (int) Math.round((view - thumb) * scroll / maxScroll);
		graphics.fill(width - 3, LIST_TOP, width - 1, bottom, SCROLLBAR_COLOR);
		graphics.fill(width - 3, thumbY, width - 1, thumbY + thumb, SCROLLBAR_THUMB_COLOR);
	}

	// type = container/half/full
	private static void heart(GuiGraphicsExtractor graphics, String type, boolean hardcore, int x, int y) {
		heart(graphics, type, hardcore, x, y, 9, true);
	}

	public static void heart(GuiGraphicsExtractor graphics, String type, boolean hardcore, int x, int y, int size, boolean teamColor) {
		String path = "hud/heart/" + (!hardcore ? type : type.equals("container") ? "container_hardcore" : "hardcore_" + type);
		Identifier custom = teamColor ? ClientUtils.customHeart(path) : null;
		Identifier sprite = custom != null ? custom : IdentifierHelper.vanilla(path);
		//? if <= 1.20 {
		/*if (custom != null) RenderUtils.texture(custom, x, y, 9, 9).outSize(size, size).render(graphics);
		else RenderUtils.texture(ICONS, x, y, 9, 9).outSize(size, size).uv(type.equals("container") ? 16 : type.equals("full") ? 52 : 61, hardcore ? 45 : 0).textureSize(256, 256).render(graphics);
		*///?} else if <= 1.21 {
		/*graphics.blitSprite(sprite, x, y, size, size);
		*///?} else if <= 1.21.5 {
		/*graphics.blitSprite(RenderType::guiTextured, sprite, x, y, size, size);
		*///?} else if <= 26.3 {
		/*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, size, size);
		*///?} else {
		graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, size, size);
		//?}
	}

	@Override
	//? if <= 1.20 {
	/*public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
	*///?} else {
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
	//?}
		scroll = OtherUtils.clamp(scroll - scrollY * (ROW_HEIGHT + ROW_GAP) / 2, 0, maxScroll());
		return true;
	}


	// Make the open keybind be able to close it
	@Override
	//? if <= 1.21.6 {
	/*public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!ClientKeybinds.openAbilityScreen.matches(keyCode, scanCode)) return super.keyPressed(keyCode, scanCode, modifiers);
	*///?} else {
	public boolean keyPressed(KeyEvent event) {
		if (!ClientKeybinds.openAbilityScreen.matches(event)) return super.keyPressed(event);
	//?}
		onClose();
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private class AbilityEntry {
		private final AbilityIcon icon;
		private final ItemStack item;
		@Nullable
		private PlayerInfo summonedPlayer;
		private final Component name;
		private final List<FormattedCharSequence> description;
		private final int height;
		@Nullable
		private final AbilitiesClient.HeartTexture heartTexture;
		private final Component fallbackHeartText;
		private final List<FormattedCharSequence> tooltip = new ArrayList<>();

		private AbilityEntry(AbilitiesClient.ActiveAbility activeAbility) {
			Abilities ability = activeAbility.ability();
			int hearts = activeAbility.hearts();
			String title = ability.title();
			String descriptionText = ability.description().trim();
			String additionalDescription = ability.additionalDescription().trim();
			if (additionalDescription.contains("{}")) {
				additionalDescription = TextUtils.formatString(additionalDescription, AbilitiesClient.getTriggerKeyName(ability).getString());
			}
			String[] summoned = activeAbility.extraInfo().split(";", 3);
			if (summoned.length == 3) {
				title = "Summon " + summoned[2];
				descriptionText = "Summon " + summoned[2] + "! Your health bars are soulbound together.";
				additionalDescription = "• Can only be used once.\n\n" + additionalDescription;
				summonedPlayer = minecraft.getConnection().getPlayerInfo(UUID.fromString(summoned[1]));
			}
			icon = ability.icon();
			item = icon.itemStack();
			name = Component.literal(title).withStyle(ability.abilityType().color());
			heartTexture = AbilitiesClient.findHeartTexture(hearts);
			fallbackHeartText = AbilitiesClient.smallCaps(InBetweenChoice.heartsText(hearts).getString()).withStyle(ChatFormatting.RED);
			int texWidth = heartTexture != null ? heartTexture.width() : font.width(fallbackHeartText);
			description = font.split(Component.literal(descriptionText).withStyle(ChatFormatting.GRAY), width - 14 - texWidth - listX - TEXT_X);
			height = ROW_HEIGHT + Math.max(0, description.size() - 1) * font.lineHeight;

			tooltip.addAll(font.split(name, TOOLTIP_WIDTH));
			tooltip.add(FormattedCharSequence.EMPTY);
			tooltip.addAll(font.split(Component.literal(descriptionText), TOOLTIP_WIDTH));
			if (!additionalDescription.isEmpty()) {
				tooltip.add(FormattedCharSequence.EMPTY);
				tooltip.addAll(font.split(Component.literal(additionalDescription).withStyle(ChatFormatting.GRAY), TOOLTIP_WIDTH));
			}
		}
	}
}
