package net.mat0u5.lifeseries.seasons.blacklist;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.GrapplingCrossbowAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.TridentAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.events.server.ServerPlayerEvents;
import net.mat0u5.matlib.utils.other.RegistryUtils;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.world.ItemStackUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

import static net.mat0u5.lifeseries.LifeSeries.blacklist;
import static net.mat0u5.lifeseries.LifeSeries.seasonConfig;
import static net.mat0u5.matlib.MatLib.server;

//? if <= 1.20.3 {
/*import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
*///?}
//? if >= 1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
//?}

public class Blacklist {
    public List<Identifier> loadedListItemIdentifier;
    public List<Identifier> loadedRecipeBlacklist;
    private List<Item> loadedListItem;
    private List<Block> loadedListBlock;
    private Map<Integer, List<ResourceKey<Enchantment>>> loadedListEnchants;
    private List<ResourceKey<Enchantment>> loadedBannedEnchants;

    //? if <= 1.20.3 {
    /*private List<MobEffect> loadedBannedEffects;
    private List<MobEffect> loadedClampedEffects;
    *///?} else {
    private List<Holder<MobEffect>> loadedBannedEffects;
    private List<Holder<MobEffect>> loadedClampedEffects;
    //?}

    public final ConfigRef<Boolean> CREATIVE_IGNORE_BLACKLIST = ConfigRef.of(() -> LifeSeries.seasonConfig.CREATIVE_IGNORE_BLACKLIST);

    public static void registerEvents() {
        ServerPlayerEvents.OPEN_MENU.register((player, menu) -> {
            if (LifeSeries.isClientOrDisabled()) return;
            if (blacklist == null) return;

            PlayerReference ref = PlayerReference.of(player);
            TaskScheduler.scheduleTask(1, () -> {
                ServerPlayer playerNew = ref.get();
                if (playerNew != null) {
                    playerNew.containerMenu.getItems().forEach(itemStack -> blacklist.processItemStack(playerNew, itemStack));
                    PlayerUtils.updatePlayerInventory(playerNew);
                }
            });
        });
    }

    public List<String> loadItemBlacklist() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_ITEMS.get());
    }

    public List<String> loadRecipeBlacklist() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_RECIPES.get());
    }

    public List<String> loadBlockBlacklist() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_BLOCKS.get());
    }

    public Map<Integer, List<String>> loadClampedEnchants() {
        Map<Integer, List<String>> result = new HashMap<>();
        result.put(1, new ArrayList<>());
        result.put(2, new ArrayList<>());
        result.put(3, new ArrayList<>());
        result.put(4, new ArrayList<>());
        if (seasonConfig == null) return result;

        result.get(1).addAll(seasonConfig.BLACKLIST_CLAMPED_ENCHANTS_LEVEL_1.get());
        result.get(2).addAll(seasonConfig.BLACKLIST_CLAMPED_ENCHANTS_LEVEL_2.get());
        result.get(3).addAll(seasonConfig.BLACKLIST_CLAMPED_ENCHANTS_LEVEL_3.get());
        result.get(4).addAll(seasonConfig.BLACKLIST_CLAMPED_ENCHANTS_LEVEL_4.get());

        return result;
    }

    public List<String> loadBlacklistedEnchants() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_BANNED_ENCHANTS.get());
    }

    public List<String> loadBannedPotions() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_BANNED_POTION_EFFECTS.get());
    }

    public List<String> loadClampedPotions() {
        if (seasonConfig == null) return new ArrayList<>();
        return new ArrayList<>(seasonConfig.BLACKLIST_CLAMPED_POTION_EFFECTS.get());
    }

    public List<Item> getItemBlacklist() {
        if (loadedListItem != null) return loadedListItem;
        List<Item> newList = new ArrayList<>();
        List<Identifier> newListIdentifier = new ArrayList<>();

        for (String itemId : loadItemBlacklist()) {
            try {
                List<Item> resolved = RegistryUtils.resolveItems(itemId);
                newList.addAll(resolved);
                for (Item item : resolved) {
                    newListIdentifier.add(BuiltInRegistries.ITEM.getKey(item));
                }
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedListItem = newList;
        loadedListItemIdentifier = newListIdentifier;
        return newList;
    }

    public List<Identifier> getRecipeBlacklist() {
        if (loadedRecipeBlacklist != null) return loadedRecipeBlacklist;
        List<Identifier> newList = new ArrayList<>();

        if (seasonConfig != null) {
            blacklistRecipeIfDisabled(newList, seasonConfig.SPAWNER_RECIPE.get(), "spawner_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.NAME_TAG_RECIPE.get(), "name_tag_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.SADDLE_RECIPE.get(), "saddle_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.BUNDLE_RECIPE.get(), "bundle_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.TNT_RECIPE_VARIATION.get(), "tnt_recipe_variation");
            blacklistRecipeIfDisabled(newList, seasonConfig.MOSS_BLOCK_RECIPE.get(), "moss_block_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.SPORE_BLOSSOM_RECIPE.get(), "spore_blossom_recipe");
            blacklistRecipeIfDisabled(newList, seasonConfig.MAGMA_CREAM_RECIPE.get(), "magma_cream_recipe");
        }

        for (String itemId : loadRecipeBlacklist()) {
            try {
                List<Item> resolved = RegistryUtils.resolveItems(itemId);
                for (Item item : resolved) {
                    newList.add(BuiltInRegistries.ITEM.getKey(item));
                }
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedRecipeBlacklist = newList;
        return newList;
    }

    private static void blacklistRecipeIfDisabled(List<Identifier> list, boolean enabled, String recipe) {
        if (!enabled) {
            list.add(IdentifierHelper.lifeseries(recipe));
        }
    }

    public List<Block> getBlockBlacklist() {
        if (loadedListBlock != null) return loadedListBlock;
        List<Block> newList = new ArrayList<>();

        for (String blockId : loadBlockBlacklist()) {
            try {
                Block block = RegistryUtils.resolveRegistryEntry(BuiltInRegistries.BLOCK, blockId);
                if (block != null) newList.add(block);
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedListBlock = newList;
        return newList;
    }

    public Map<Integer, List<ResourceKey<Enchantment>>> getClampedEnchants() {
        Map<Integer, List<ResourceKey<Enchantment>>> result = new HashMap<>();
        result.put(1, new ArrayList<>());
        result.put(2, new ArrayList<>());
        result.put(3, new ArrayList<>());
        result.put(4, new ArrayList<>());
        if (server == null) return result;
        if (loadedListEnchants != null) return loadedListEnchants;

        Registry<Enchantment> enchantmentRegistry = server.registryAccess()
                //? if <=1.21 {
                /*.registryOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("enchantment")));
                 *///?} else
                .lookupOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("enchantment")));

        Map<Integer, List<String>> loadedRaw = loadClampedEnchants();
        for (int level = 1; level <= 4; level++) {
            List<String> enchants = loadedRaw.get(level);
            if (enchants == null) continue;
            for (String enchantmentId : enchants) {
                try {
                    Enchantment enchantment = RegistryUtils.resolveRegistryEntry(enchantmentRegistry, enchantmentId);
                    if (enchantment != null) {
                        result.get(level).add(enchantmentRegistry.getResourceKey(enchantment).orElseThrow());
                    }
                } catch (Exception e) {
                    OtherUtils.throwError("[CONFIG] " + e.getMessage());
                }
            }
        }

        loadedListEnchants = result;
        return result;
    }

    public List<ResourceKey<Enchantment>> getBannedEnchants() {
        if (server == null) return new ArrayList<>();

        if (loadedBannedEnchants != null) return loadedBannedEnchants;
        List<ResourceKey<Enchantment>> newList = new ArrayList<>();

        Registry<Enchantment> enchantmentRegistry = server.registryAccess()
                //? if <=1.21 {
                /*.registryOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("enchantment")));
                *///?} else
                .lookupOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("enchantment")));


        for (String enchantmentId : loadBlacklistedEnchants()) {
            try {
                Enchantment enchantment = RegistryUtils.resolveRegistryEntry(enchantmentRegistry, enchantmentId);
                if (enchantment != null) {
                    newList.add(enchantmentRegistry.getResourceKey(enchantment).orElseThrow());
                }
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedBannedEnchants = newList;
        return newList;
    }

    //? if <= 1.20.3 {
    /*public List<MobEffect> getBannedEffects() {
    *///?} else {
    public List<Holder<MobEffect>> getBannedEffects() {
        //?}
        if (server == null) return new ArrayList<>();

        if (loadedBannedEffects != null) return loadedBannedEffects;
        //? if <= 1.20.3 {
        /*List<MobEffect> newList = new ArrayList<>();
        *///?} else {
        List<Holder<MobEffect>> newList = new ArrayList<>();
        //?}

        Registry<MobEffect> effectsRegistry = server.registryAccess()
                //? if <=1.21 {
                /*.registryOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("mob_effect")));
                *///?} else
                .lookupOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("mob_effect")));

        for (String potionId : loadBannedPotions()) {
            try {
                MobEffect effect = RegistryUtils.resolveRegistryEntry(effectsRegistry, potionId);
                if (effect != null) {
                    //? if <= 1.20.3 {
                    /*newList.add(effect);
                    *///?} else {
                    newList.add(effectsRegistry.wrapAsHolder(effect));
                    //?}
                }
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedBannedEffects = newList;
        return newList;
    }

    //? if <= 1.20.3 {
    /*public List<MobEffect> getClampedEffects() {
     *///?} else {
    public List<Holder<MobEffect>> getClampedEffects() {
        //?}
        if (server == null) return new ArrayList<>();

        if (loadedClampedEffects != null) return loadedClampedEffects;
        //? if <= 1.20.3 {
        /*List<MobEffect> newList = new ArrayList<>();
         *///?} else {
        List<Holder<MobEffect>> newList = new ArrayList<>();
        //?}

        Registry<MobEffect> effectsRegistry = server.registryAccess()
        //? if <=1.21 {
        /*.registryOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("mob_effect")));
        *///?} else
        .lookupOrThrow(ResourceKey.createRegistryKey(IdentifierHelper.vanilla("mob_effect")));

        for (String potionId : loadClampedPotions()) {
            try {
                MobEffect effect = RegistryUtils.resolveRegistryEntry(effectsRegistry, potionId);
                if (effect != null) {
                    //? if <= 1.20.3 {
                    /*newList.add(effect);
                    *///?} else {
                    newList.add(effectsRegistry.wrapAsHolder(effect));
                    //?}
                }
            } catch (Exception e) {
                OtherUtils.throwError("[CONFIG] " + e.getMessage());
            }
        }

        loadedClampedEffects = newList;
        return newList;
    }

    public void reloadBlacklist() {
        if (server == null) return;


        loadedListItem = null;
        loadedListBlock = null;
        loadedListEnchants = null;
        loadedBannedEnchants = null;
        loadedBannedEffects = null;
        loadedClampedEffects = null;
        loadedRecipeBlacklist = null;
        loadedListItemIdentifier = null;
        getItemBlacklist();
        getBlockBlacklist();
        getClampedEnchants();
        getBannedEnchants();
        getBannedEffects();
        getClampedEffects();
        getRecipeBlacklist();
        getItemBlacklist();
    }

    public InteractionResult onBlockUse(ServerPlayer player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isCreative() && CREATIVE_IGNORE_BLACKLIST.get()) return InteractionResult.PASS;
        processItemStack(player, player.getItemInHand(hand));
        BlockPos blockPos = hitResult.getBlockPos();
        BlockState block = level.getBlockState(blockPos);
        if (block.isAir()) return InteractionResult.PASS;
        if (getBlockBlacklist().contains(block.getBlock())) {
            level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public InteractionResult onBlockAttack(ServerPlayer player, Level level, BlockPos pos) {
        if (player.isCreative() && CREATIVE_IGNORE_BLACKLIST.get()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.PASS;
        BlockState block = level.getBlockState(pos);
        if (block.isAir()) return InteractionResult.PASS;
        if (getBlockBlacklist().contains(block.getBlock())) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public void onCollision(ServerPlayer player, ItemStack stack, CallbackInfo ci) {
        if (player.isCreative() && CREATIVE_IGNORE_BLACKLIST.get()) return;
        processItemStack(player, stack);
    }

    public void onInventoryUpdated(ServerPlayer player) {
        if (server == null) return;
        Inventory inventory = player.getInventory();
        if (player.isCreative() && CREATIVE_IGNORE_BLACKLIST.get()) return;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            processItemStack(player, inventory.getItem(i));
        }
        PlayerUtils.updatePlayerInventory(player);
    }

    public boolean isBlacklistedItemSimple(ItemStack itemStack) {
        return getItemBlacklist().contains(itemStack.getItem());
    }

    public boolean isBlacklistedItem(ItemStack itemStack) {
        Item item = itemStack.getItem();
        if (getItemBlacklist().contains(item)) return true;
        if (item != Items.POTION && item != Items.LINGERING_POTION && item != Items.SPLASH_POTION) return false;

        //? if <= 1.20.3 {
        /*Potion potion = PotionUtils.getPotion(itemStack);
        for (MobEffectInstance effect : potion.getEffects()) {
            if (getBannedEffects().contains(effect.getEffect())) return true;
        }
        *///?} else {
        PotionContents potions = itemStack.getComponents().get(DataComponents.POTION_CONTENTS);
        if (potions == null) return false;
        for (MobEffectInstance effect : potions.getAllEffects()) {
            if (getBannedEffects().contains(effect.getEffect())) return true;
        }
        //?}
        return false;
    }

    public void processItemStack(ServerPlayer player, ItemStack itemStack) {
        if (player.isCreative() && CREATIVE_IGNORE_BLACKLIST.get()) return;
        if (itemStack.isEmpty()) return;
        if (itemStack.getItem() == Items.AIR) return;
        if (ThrownWeaponManager.isBlacklistedFor(player, itemStack)) {
            ThrownWeaponManager.removeThrowableWeaponNBT(itemStack);
        }
        if (isBlacklistedItem(itemStack) && !ItemStackUtils.hasCustomComponentEntry(itemStack, "IgnoreBlacklist")) {
            itemStack.setCount(0);
            player.getInventory().tick();
            return;
        }

        if (ItemStackUtils.hasCustomComponentEntry(itemStack, "FromSuperpower")) {
            boolean remove = true;
            if (ItemStackUtils.hasCustomComponentEntry(itemStack, "WindChargeSuperpower")) {
                if (SuperpowersWildcard.hasActivatedPower(player, Superpowers.WIND_CHARGE)) {
                    remove = false;
                }
            }
            //? if >= 1.21.2 {
            if (ItemStackUtils.hasCustomComponentEntry(itemStack, "FlightSuperpower")) {
                if (SuperpowersWildcard.hasActivePower(player, Superpowers.FLIGHT)) {
                    remove = false;
                }
            }
            //?}
            if (ItemStackUtils.hasCustomComponentEntry(itemStack, GrapplingCrossbowAbility.CROSSBOW_TAG)) {
                if (AbilityManager.hasAbility(player, Abilities.GRAPPLING_CROSSBOW)) {
                    remove = false;
                }
            }
            if (ItemStackUtils.hasCustomComponentEntry(itemStack, TridentAbility.TRIDENT_TAG)) {
                if (AbilityManager.hasAbility(player, Abilities.TRIDENT)) {
                    remove = false;
                }
            }
            if (remove) {
                itemStack.setCount(0);
                player.getInventory().tick();
                return;
            }
            return;
        }
        //? if <= 1.20.3 {
        /*Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(itemStack);
        if (enchantments != null) {
            EnchantmentHelper.setEnchantments(clampAndBlacklistEnchantments(enchantments), itemStack);
        }
        *///?} else {
        ItemEnchantments enchants = itemStack.getComponents().get(DataComponents.ENCHANTMENTS);
        ItemEnchantments enchantsStored = itemStack.getComponents().get(DataComponents.STORED_ENCHANTMENTS);
        if (enchants != null) {
            itemStack.set(DataComponents.ENCHANTMENTS, clampAndBlacklistEnchantments(enchants));
        }
        if (enchantsStored != null) {
            itemStack.set(DataComponents.STORED_ENCHANTMENTS, clampAndBlacklistEnchantments(enchantsStored));
        }
        //?}

    }

    //? if <= 1.20.3 {
    /*public Map<Enchantment, Integer> clampAndBlacklistEnchantments(Map<Enchantment, Integer> enchants) {
        Map<Enchantment, Integer> afterBlacklist = blacklistEnchantments(enchants);
        clampEnchantments(afterBlacklist);
        return afterBlacklist;
    }

    public Map<Enchantment, Integer> blacklistEnchantments(Map<Enchantment, Integer> enchants) {
        if (enchants.isEmpty()) return enchants;
        List<ResourceKey<Enchantment>> banned = getBannedEnchants();
        if (banned.isEmpty()) return enchants;

        Map<Enchantment, Integer> result = new HashMap<>();

        for (Map.Entry<Enchantment, Integer> enchant : enchants.entrySet()) {
            Enchantment actualEnchant = enchant.getKey();
            Optional<ResourceKey<Enchantment>> key = BuiltInRegistries.ENCHANTMENT.getResourceKey(actualEnchant);
            if (key.isPresent() && banned.contains(key.get())) {
                continue;
            }
            result.put(enchant.getKey(), enchant.getValue());
        }

        return result;
    }

    public void clampEnchantments(Map<Enchantment, Integer>  enchants) {
        var clamped = getClampedEnchants();
        for (int level = 1; level <= 4; level++) {
        List<ResourceKey<Enchantment>> clamp = clamped.get(level);
            if (clamp == null) continue;
            for (Map.Entry<Enchantment, Integer> enchant : enchants.entrySet()) {
                Enchantment actualEnchant = enchant.getKey();
                Optional<ResourceKey<Enchantment>> key = BuiltInRegistries.ENCHANTMENT.getResourceKey(actualEnchant);
                if (key.isEmpty()) continue;
                if (enchant.getValue() > level && clamp.contains(key.get())) {
                    enchant.setValue(level);
                }
            }
        }
    }
    *///?} else {
    public ItemEnchantments clampAndBlacklistEnchantments(ItemEnchantments enchants) {
        ItemEnchantments afterBlacklist = blacklistEnchantments(enchants);
        clampEnchantments(afterBlacklist);
        return afterBlacklist;
    }

    public ItemEnchantments blacklistEnchantments(ItemEnchantments enchants) {
        if (enchants.isEmpty()) return enchants;
        List<ResourceKey<Enchantment>> banned = getBannedEnchants();
        if (banned.isEmpty()) return enchants;
        List<it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>>> toRemove = new ArrayList<>();
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> enchant : enchants.entrySet()) {
            Optional<ResourceKey<Enchantment>> enchantRegistry = enchant.getKey().unwrapKey();
            if (enchantRegistry.isEmpty()) continue;
            if (banned.contains(enchantRegistry.get())) {
                toRemove.add(enchant);
            }
        }
        if (toRemove.isEmpty()) return enchants;
        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> enchant : enchants.entrySet()) {
            if (toRemove.contains(enchant)) continue;
            //? if <= 1.20.5 {
            /*builder.upgrade(enchant.getKey().value(), enchant.getIntValue());
            *///?} else {
            builder.upgrade(enchant.getKey(), enchant.getIntValue());
            //?}
        }

        return builder.toImmutable();
    }

    public void clampEnchantments(ItemEnchantments enchants) {
        var clamped = getClampedEnchants();
        for (int level = 1; level <= 4; level++) {
            List<ResourceKey<Enchantment>> clamp = clamped.get(level);
            if (clamp == null) continue;
            for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> enchant : enchants.entrySet()) {
                Optional<ResourceKey<Enchantment>> enchantRegistry = enchant.getKey().unwrapKey();
                if (enchantRegistry.isEmpty()) continue;
                if (enchant.getValue() > level && clamp.contains(enchantRegistry.get())) {
                    enchant.setValue(level);
                }
            }
        }
    }
    //?}
}