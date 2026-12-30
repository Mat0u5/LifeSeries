package net.mat0u5.lifeseries.client.render;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.mat0u5.lifeseries.client.features.abilities.InvisibilityClient;
import net.mat0u5.lifeseries.client.features.abilities.ParryClient;
import net.mat0u5.lifeseries.client.features.abilities.SecondWindClient;
import net.mat0u5.lifeseries.client.features.abilities.SmokeScreenClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenCreditsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenTransition;
import net.mat0u5.lifeseries.client.render.inbetween.InBetweenShaders;
import com.mojang.blaze3d.platform.Window;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.FinalLifeBoogeymanManager;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;
import java.util.List;

//? if >= 1.20.3 {
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.TimeDilation;
import net.mat0u5.matlib.events.OptionalEventReturn;
import net.minecraft.world.TickRateManager;
//?}
//? if >= 1.21.2 {
import net.minecraft.util.ARGB;
import org.joml.Vector3f;
//?}

//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
*///?} else {
import net.minecraft.data.AtlasIds;
//?}
import org.jetbrains.annotations.Nullable;

public class ClientRenderer {
    public static final List<String> lifeSkinsAllowedColors = List.of(
            "aqua","black","blue","dark_aqua","dark_blue","dark_gray","dark_green",
            "dark_purple","dark_red","gold","gray","green","light_purple","white","yellow", "red"
    );
    public static final List<String> lifeSkinsAllowedHearts = List.of(
            "hud/heart/full", "hud/heart/full_blinking", "hud/heart/half", "hud/heart/half_blinking",
            "hud/heart/hardcore_full", "hud/heart/hardcore_full_blinking", "hud/heart/hardcore_half", "hud/heart/hardcore_half_blinking"
    );
    public static boolean isGameFullyFrozen = false;

    public static void render(GuiGraphicsExtractor graphics) {
        if (!LifeSeries.modDisabled()) {
            SecondWindClient.renderGlowVignette(graphics);
            renderAbilityScreenEffects(graphics);
            SmokeScreenClient.render(graphics);
            InBetweenTransition.render(graphics);
        }
        TextHud.renderText(graphics);
    }

    private static void renderAbilityScreenEffects(GuiGraphicsExtractor graphics) {
        float dashBlur = DashClient.currentBlur();
        float glass = InvisibilityClient.getGlassEffectStrength();
        float discombobulated = ParryClient.getEffectStrength();
        if (dashBlur <= 0 && glass <= 0 && discombobulated <= 0 && !SummonClient.isSunEffectActive()) return;
        if (!InBetweenShaders.screenAvailable()) return;
        Window currentWindow = Minecraft.getInstance().getWindow();
        float aspect = (float) currentWindow.getWidth() /Math.max(1, currentWindow.getHeight());
        if (SummonClient.isSunEffectActive()) {
            InBetweenShaders.drawScreen(graphics, SummonClient.getSunEffectColor(), SummonClient.getSunHeight(), -aspect);
            return;
        }
        int alpha = 255 - Math.round(glass*254);
        int shake = Math.round((ParryClient.getShake() * 0.5F + 0.5F) * 255);
        InBetweenShaders.drawScreen(graphics, (alpha << 24) | (Math.round(dashBlur * 255) << 16) | (Math.round(discombobulated * 255) << 8) | shake, InvisibilityClient.getGlassTime(), aspect + ParryClient.SHADER_MODE);
    }

    public static void postRender(GuiGraphicsExtractor graphics) {
        TextHud.renderTextPost(graphics);
        if (!LifeSeries.modDisabled()) {
            InBetweenTransition.renderCover(graphics);
            InBetweenCreditsClient.render(graphics);
        }
    }

    //? if >= 1.20.3 {
    public static OptionalEventReturn<Float> modifyTargetMspt(float millis) {
        if (LifeSeries.modFullyDisabled() || !LifeSeries.isSeason(Seasons.WILD_LIFE)) return OptionalEventReturn.pass();
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            TickRateManager tickManager = client.level.tickRateManager();
            if (LifeSeriesClient.TIME_DILATION_TIMESTAMP != 0) {
                long timeSinceDilationActivate = System.currentTimeMillis() - LifeSeriesClient.TIME_DILATION_TIMESTAMP;
                if (timeSinceDilationActivate < 14000) {
                    if (timeSinceDilationActivate < 1000) {
                        isGameFullyFrozen = false;
                        return OptionalEventReturn.of(1000/(1-(timeSinceDilationActivate / 4050.0f)));
                    }
                    if (timeSinceDilationActivate <= 10000) {
                        isGameFullyFrozen = true;
                        return OptionalEventReturn.of(500000f);
                    }
                    isGameFullyFrozen = false;
                    return OptionalEventReturn.of(1000/((timeSinceDilationActivate-10000) / 4050.0f));
                }
            }
            if (tickManager.runsNormally()) {
                isGameFullyFrozen = false;
                return OptionalEventReturn.of(Math.max(TimeDilation.MIN_PLAYER_MSPT, tickManager.millisecondsPerTick()));
            }
        }
        isGameFullyFrozen = false;
        return OptionalEventReturn.of(millis);
    }
    //?}

    public static Vec3 modifyColor(Vec3 original, Vec3 targetColor, boolean setMode, Vec3 cache) {
        if (targetColor != null) {
            if (setMode) {
                if (cache != null && targetColor.x == -1 && targetColor.y == -1 && targetColor.z == -1) {
                    return cache;
                }
                return targetColor;
            }
            else {
                return new Vec3(
                        Math.min(1, Math.max(0, original.x+targetColor.x)),
                        Math.min(1, Math.max(0, original.y+targetColor.y)),
                        Math.min(1, Math.max(0, original.z+targetColor.z))
                );
            }
        }
        return original;
    }

    //? if >= 1.21.2 {
    public static int modifyColor(int originalInt, Vec3 targetColor, boolean setMode, Vec3 cache) {
        Vector3f original = ARGB.vector3fFromRGB24(originalInt);
        if (targetColor != null) {
            if (setMode) {
                if (cache != null && targetColor.x == -1 && targetColor.y == -1 && targetColor.z == -1) {
                    return ARGB.color(cache);
                }
                return ARGB.color(targetColor);
            }
            else {
                return ARGB.color(new Vec3(
                        Math.min(1, Math.max(0, original.x+targetColor.x)),
                        Math.min(1, Math.max(0, original.y+targetColor.y)),
                        Math.min(1, Math.max(0, original.z+targetColor.z))
                ));
            }
        }
        return originalInt;
    }

    public static Vector3f modifyColor(Vector3f original, Vec3 targetColor, boolean setMode, Vec3 cache) {
        Vec3 newColor =  modifyColor(new Vec3(original.x, original.y, original.z), targetColor, setMode, cache);
        return new Vector3f((float) newColor.x, (float) newColor.y, (float) newColor.z);
    }
    //?}

    public static Vec3 modifyColor(float r, float g, float b, Vec3 targetColor, boolean setMode, Vec3 cache) {
        return modifyColor(new Vec3(r, g, b), targetColor, setMode, cache);
    }

    public static Vector4f modifyColor(Vector4f original, Vec3 targetColor, boolean setMode, Vec3 cache) {
        Vec3 newColor =  modifyColor(new Vec3(original.x, original.y, original.z), targetColor, setMode, cache);
        return new Vector4f((float) newColor.x, (float) newColor.y, (float) newColor.z, original.w);
    }

    public static boolean shouldHideEquipmentClient(LivingEntity entity, EquipmentSlot slot, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (LifeSeries.modDisabled()) return false;
        if (!(entity instanceof Player player)) return false;
        if (LifeSeries.isSeason(Seasons.FINAL_LIFE) && FinalLifeBoogeymanManager.BOOGEYMAN_HIDE_ARMOR.get()) {
            var team = player.getTeam();
            boolean isBoogeymanLocalCheck = team != null && FinalLifeBoogeymanManager.isBoogeymanTeam(team.getName());
            if (isBoogeymanLocalCheck &&  OtherUtils.isArmorSlot(slot)) {
                return true;
            }
        }
        return Season.DISABLE_HELMET_RENDERING.get() && slot == EquipmentSlot.HEAD && OtherUtils.isHelmet(stack);
    }

    @Nullable
    public static TextureAtlasSprite getParticleSprite(Identifier id) {
        try {
            //? if <= 1.21.6 {
            /*AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
            return texture instanceof TextureAtlas atlas ? atlas.getSprite(id) : null;
            *///?} else {
            return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(id);
            //?}
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isMissing(TextureAtlasSprite sprite) {
        return sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }
}
