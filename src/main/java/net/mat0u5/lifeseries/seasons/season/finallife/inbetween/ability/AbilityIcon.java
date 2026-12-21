package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability;

import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

// Items are shown via an item display, textures are drawn client-side
public class AbilityIcon {
	@Nullable
	private final ItemLike item;
	@Nullable
	private final Identifier texture;

	private AbilityIcon(@Nullable ItemLike item, @Nullable Identifier texture) {
		this.item = item;
		this.texture = texture;
	}

	public static AbilityIcon item(ItemLike item) {
		return new AbilityIcon(item, null);
	}

	// Vanilla effect - "speed"
	public static AbilityIcon effect(String effectName) {
		return new AbilityIcon(null, IdentifierHelper.vanilla("textures/mob_effect/" + effectName + ".png"));
	}

	// assets/lifeseries/textures/ability/<name>.png
	public static AbilityIcon custom(String name) {
		return new AbilityIcon(null, IdentifierHelper.lifeseries("textures/ability/" + name + ".png"));
	}

	public boolean isTexture() {
		return this.texture != null;
	}

	@Nullable
	public Identifier texture() {
		return this.texture;
	}

	public ItemStack itemStack() {
		return this.item == null ? ItemStack.EMPTY : new ItemStack(this.item);
	}
}
