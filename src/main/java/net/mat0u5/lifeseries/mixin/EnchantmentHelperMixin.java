package net.mat0u5.lifeseries.mixin;

import com.google.common.collect.Lists;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.MoreDropsAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SnailProtectAbility;
import net.mat0u5.matlib.utils.world.ItemStackUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

import static net.mat0u5.lifeseries.LifeSeries.blacklist;
import static net.mat0u5.lifeseries.LifeSeries.seasonConfig;
import static net.mat0u5.matlib.MatLib.server;

//? if <= 1.20.5 {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;
*///?} else {
import net.minecraft.core.Holder;
import java.util.ArrayList;
import java.util.stream.Stream;
//?}
//? if > 1.20.5 {
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
//?}
//? if >= 26.1
import net.minecraft.world.item.ItemInstance;
//? if > 1.20 && <= 1.20.5 {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlagSet;
*///?}

@Mixin(value = EnchantmentHelper.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("HEAD"), cancellable = true)
    //? if <= 1.20.3 {
    /*private static void getPossibleEntries(int level, ItemStack stack, boolean bl, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
    *///?} else if <= 1.20.5 {
    /*private static void getPossibleEntries(FeatureFlagSet featureFlagSet, int level, ItemStack stack, boolean bl, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
    *///?} else {
    private static void getPossibleEntries(int level, ItemStack stack, Stream<Holder<Enchantment>> possibleEnchantments, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
    //?}
        if (LifeSeries.isClientOrDisabled()) return;
        if (server == null) return;

        if (ItemStackUtils.hasCustomComponentEntry(stack, "NoEnchants") || ItemStackUtils.hasCustomComponentEntry(stack, "NoModifications")) {
            cir.setReturnValue(Lists.<EnchantmentInstance>newArrayList());
            return;
        }
        //? if <= 1.20.5 {

        /*if (seasonConfig.CUSTOM_ENCHANTER_ALGORITHM.get()) {
            ls$customEnchantmentTableAlgorithm(level, stack, bl, cir);
        }
        else {
            ls$blacklistEnchantments(level, stack, bl, cir);
        }
        *///?} else {
        if (seasonConfig.CUSTOM_ENCHANTER_ALGORITHM.get()) {
            ls$customEnchantmentTableAlgorithm(level, stack, possibleEnchantments, cir);
        }
        else {
            ls$blacklistEnchantments(level, stack, possibleEnchantments, cir);
        }
        //?}

    }

    //? if <= 1.20.5 {
    /*@Unique
    private static void ls$blacklistEnchantments(int level, ItemStack stack, boolean bl, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        Item item = stack.getItem();
        boolean bl2 = stack.is(Items.BOOK);

        for(Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            Optional<ResourceKey<Enchantment>> key = BuiltInRegistries.ENCHANTMENT.getResourceKey(enchantment);
            if (key.isPresent() && blacklist.getBannedEnchants().contains(key.get())) {
                continue;
            }
            //? if <= 1.20 {
            /^if ((!enchantment.isTreasureOnly() || bl) && enchantment.isDiscoverable() && (enchantment.category.canEnchant(item) || bl2)) {
            ^///?} else {
            if ((!enchantment.isTreasureOnly() || bl) && enchantment.isDiscoverable() && (enchantment.canEnchant(stack) || bl2)) {
            //?}
                int maxLevel = enchantment.getMaxLevel();
                for (int clampLevel = 1; clampLevel <= 4; clampLevel++) {
                    var levelClamped = blacklist.getClampedEnchants().get(clampLevel);
                    if (levelClamped == null) continue;
                    if (levelClamped.contains(key.get())) {
                        maxLevel = Math.min(clampLevel, maxLevel);
                        break;
                    }
                }
                for(int j = maxLevel; j > enchantment.getMinLevel() - 1; --j) {
                    if (level >= enchantment.getMinCost(j) && level <= enchantment.getMaxCost(j)) {
                        list.add(new EnchantmentInstance(enchantment, j));
                        break;
                    }
                }
            }
        }

        cir.setReturnValue(list);
    }
    @Unique
    private static void ls$customEnchantmentTableAlgorithm(int level, ItemStack stack, boolean bl, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        Item item = stack.getItem();
        boolean bl2 = stack.is(Items.BOOK);

        for(Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            Optional<ResourceKey<Enchantment>> key = BuiltInRegistries.ENCHANTMENT.getResourceKey(enchantment);
            //? if <= 1.20 {
            /^if ((!enchantment.isTreasureOnly() || bl) && enchantment.isDiscoverable() && (enchantment.category.canEnchant(item) || bl2)) {
            ^///?} else {
            if ((!enchantment.isTreasureOnly() || bl) && enchantment.isDiscoverable() && (enchantment.canEnchant(stack) || bl2)) {
            //?}
                int maxLevel = enchantment.getMaxLevel();
                for (int clampLevel = 1; clampLevel <= 4; clampLevel++) {
                    var levelClamped = blacklist.getClampedEnchants().get(clampLevel);
                    if (levelClamped == null) continue;
                    if (levelClamped.contains(key.get())) {
                        maxLevel = Math.min(clampLevel, maxLevel);
                        break;
                    }
                }

                for (int j = maxLevel; j >= enchantment.getMinLevel(); j--) {
                    if (j == 1) {
                        if (maxLevel <= 3 || level < 4) {
                            list.add(new EnchantmentInstance(enchantment, j));
                        }
                    }
                    else if (j == 2 && level > 4 && maxLevel > 3) {
                        list.add(new EnchantmentInstance(enchantment, j));
                    }
                    else if (j == 2 && level > 6 && maxLevel >= 3) {
                        list.add(new EnchantmentInstance(enchantment, j));
                    }
                    else if (j == 3 && level > 6 && maxLevel > 3) {
                        list.add(new EnchantmentInstance(enchantment, j));
                    }
                }
            }
        }

        cir.setReturnValue(list);
    }
    *///?} else {
    @Unique
    private static void ls$blacklistEnchantments(int level, ItemStack stack, Stream<Holder<Enchantment>> possibleEnchantments, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = Lists.<EnchantmentInstance>newArrayList();
        boolean bl = stack.is(Items.BOOK);
        //? if <= 1.20.5 {
        /*possibleEnchantments.filter(enchantment -> ((Enchantment)enchantment.value()).isPrimaryItem(stack) || bl).forEach(enchantmentHolder -> {
        Enchantment enchantmentx = enchantmentHolder.value();
        Enchantment enchantment = enchantmentx;
        Optional<ResourceKey<Enchantment>> enchantRegistryKey = enchantmentHolder.unwrapKey();
        *///?} else {
        possibleEnchantments.filter(enchantment -> ((Enchantment)enchantment.value()).isPrimaryItem(stack) || bl).forEach(enchantmentx -> {
        Enchantment enchantment = (Enchantment)enchantmentx.value();
        Optional<ResourceKey<Enchantment>> enchantRegistryKey = enchantmentx.unwrapKey();
        //?}
            boolean isRegistryPresent = enchantRegistryKey.isPresent();
            if (isRegistryPresent && !blacklist.getBannedEnchants().contains(enchantRegistryKey.get())) {
                int maxLevel = enchantment.getMaxLevel();
                for (int clampLevel = 1; clampLevel <= 4; clampLevel++) {
                    var levelClamped = blacklist.getClampedEnchants().get(clampLevel);
                    if (levelClamped == null) continue;
                    if (levelClamped.contains(enchantRegistryKey.get())) {
                        maxLevel = Math.min(clampLevel, maxLevel);
                        break;
                    }
                }
                for (int j = maxLevel; j >= enchantment.getMinLevel(); j--) {
                    if (level >= enchantment.getMinCost(j) && level <= enchantment.getMaxCost(j)) {
                        list.add(new EnchantmentInstance(enchantmentx, j));
                        break;
                    }
                }
            }
        });
        cir.setReturnValue(list);
    }

    @Unique
    private static void ls$customEnchantmentTableAlgorithm(int level, ItemStack stack, Stream<Holder<Enchantment>> possibleEnchantments, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = new ArrayList<>();
        boolean bl = stack.is(Items.BOOK);
        //? if <= 1.20.5 {
        /*possibleEnchantments.filter(enchantment -> ((Enchantment)enchantment.value()).isPrimaryItem(stack) || bl).forEach(enchantmentHolder -> {
        Enchantment enchantmentx = enchantmentHolder.value();
        Enchantment enchantment = enchantmentx;
        Optional<ResourceKey<Enchantment>> enchantRegistryKey = enchantmentHolder.unwrapKey();
        *///?} else {
        possibleEnchantments.filter(enchantment -> ((Enchantment)enchantment.value()).isPrimaryItem(stack) || bl).forEach(enchantmentx -> {
        Enchantment enchantment = (Enchantment)enchantmentx.value();
        Optional<ResourceKey<Enchantment>> enchantRegistryKey = enchantmentx.unwrapKey();
        //?}
            if (enchantRegistryKey.isPresent() && !blacklist.getBannedEnchants().contains(enchantRegistryKey.get())) {
                int maxLevel = enchantment.getMaxLevel();
                for (int clampLevel = 1; clampLevel <= 4; clampLevel++) {
                    var levelClamped = blacklist.getClampedEnchants().get(clampLevel);
                    if (levelClamped == null) continue;
                    if (levelClamped.contains(enchantRegistryKey.get())) {
                        maxLevel = Math.min(clampLevel, maxLevel);
                        break;
                    }
                }
                for (int j = maxLevel; j >= enchantment.getMinLevel(); j--) {
                    if (j == 1) {
                        if (maxLevel <= 3 || level < 4) {
                            list.add(new EnchantmentInstance(enchantmentx, j));
                        }
                    }
                    else if (j == 2 && level > 4 && maxLevel > 3) {
                        list.add(new EnchantmentInstance(enchantmentx, j));
                    }
                    else if (j == 2 && level > 6 && maxLevel >= 3) {
                        list.add(new EnchantmentInstance(enchantmentx, j));
                    }
                    else if (j == 3 && level > 6 && maxLevel > 3) {
                        list.add(new EnchantmentInstance(enchantmentx, j));
                    }
                }
            }
        });
        cir.setReturnValue(list);
    }
    //?}

    //? if <= 1.20.5 {
    /*@Inject(method = "getMobLooting", at = @At("RETURN"), cancellable = true)
    private static void modifyLooting(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (MoreDropsAbility.hasMoreDrops(entity)) cir.setReturnValue(cir.getReturnValue() + MoreDropsAbility.getLootingLevelAdd());
    }

    @Inject(method = "getItemEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    private static void modifyFortune(Enchantment enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (enchantment == Enchantments.FORTUNE && MoreDropsAbility.hasMoreDrops(MoreDropsAbility.capturedEntity)) cir.setReturnValue(cir.getReturnValue() + MoreDropsAbility.getFortuneLevelAdd());
    }
    *///?} else {
    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I", at = @At("RETURN"), cancellable = true)
    private static void modifyLooting(Holder<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (enchantment.is(Enchantments.LOOTING) && MoreDropsAbility.hasMoreDrops(entity)) cir.setReturnValue(cir.getReturnValue() + MoreDropsAbility.getLootingLevelAdd());
    }

    @Inject(method = "getItemEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    //? if <= 1.21.11 {
    /*private static void moreDropsFortune(Holder<Enchantment> enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
    *///?} else {
    private static void modifyFortune(Holder<Enchantment> enchantment, ItemInstance stack, CallbackInfoReturnable<Integer> cir) {
    //?}
        if (enchantment.is(Enchantments.FORTUNE) && MoreDropsAbility.hasMoreDrops(MoreDropsAbility.capturedEntity)) cir.setReturnValue(cir.getReturnValue() + MoreDropsAbility.getFortuneLevelAdd());
    }
    //?}

    @Inject(method = "getDamageProtection", at = @At("HEAD"), cancellable = true)
    //? if <= 1.20.5 {
    /*private static void ignoreProtection(Iterable<ItemStack> armor, DamageSource source, CallbackInfoReturnable<Integer> cir) {
        if (!LifeSeries.isClientOrDisabled() && SnailProtectAbility.ignoresArmor(source)) cir.setReturnValue(0);
    }
    *///?} else {
    private static void ignoreProtection(ServerLevel level, LivingEntity entity, DamageSource source, CallbackInfoReturnable<Float> cir) {
        if (!LifeSeries.isClientOrDisabled() && SnailProtectAbility.ignoresArmor(source)) cir.setReturnValue(0F);
    }
    //?}
}
