package net.mat0u5.lifeseries.resources.datapack;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.resource.ResourceHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.loot.LootTable;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

//? if <= 1.21 {
/*import net.minecraft.util.GsonHelper;
*///?} else if <= 1.21.5 {
/*import com.google.gson.JsonParser;
*///?} else {
import net.minecraft.util.StrictJsonParser;
//?}
//? if <= 1.20
//import net.minecraft.world.level.storage.loot.LootDataType;
//? if <= 1.20 && forge {
/*import net.mat0u5.matlib.utils.other.IdentifierHelper;
import net.minecraftforge.common.ForgeHooks;
*///?}
//? if >= 1.20.2
import com.mojang.serialization.JsonOps;
//? if >= 1.20.5
import net.minecraft.resources.RegistryOps;
//? if >= 26.3 {
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.Optional;
//?}

public class DynamicDatapackManager {
    private static final String CONFIG_TABLE_TRIVIA = "./config/lifeseries/wildlife/trivia_reward_loottable_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_NICELIFE_TRIVIA = "./config/lifeseries/nicelife/trivia_reward_loottable_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_FINALLIFE_TRIVIA1 = "./config/lifeseries/finallife/trivia_reward_loottable_drop1_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_FINALLIFE_TRIVIA2 = "./config/lifeseries/finallife/trivia_reward_loottable_drop2_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_FINALLIFE_TRIVIA3 = "./config/lifeseries/finallife/trivia_reward_loottable_drop3_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_TASK = "./config/lifeseries/secretlife/task_reward_loottable_"+DatapackManager.getMinecraftVersion()+".json";
    private static final String CONFIG_TABLE_TASK_HARD = "./config/lifeseries/secretlife/task_reward_loottable_"+DatapackManager.getMinecraftVersion()+"_hard.json";
    private static final String CONFIG_TABLE_TASK_RED = "./config/lifeseries/secretlife/task_reward_loottable_"+DatapackManager.getMinecraftVersion()+"_red.json";

    private static final String LOCAL_TABLE_TRIVIA = "/files/dynamicpack/loottables/wildlife/trivia_reward_loottable"+DatapackManager.getResourceTriviaPackVersion()+".json";
    private static final String LOCAL_TABLE_NICELIFE_TRIVIA = "/files/dynamicpack/loottables/nicelife/trivia_reward_loottable"+DatapackManager.getResourceNiceLifeTriviaPackVersion()+".json";
    private static final String LOCAL_TABLE_FINALLIFE_TRIVIA1 = "/files/dynamicpack/loottables/finallife/trivia_reward_loottable_drop1"+DatapackManager.getResourceFinalLifeTriviaPackVersion1()+".json";
    private static final String LOCAL_TABLE_FINALLIFE_TRIVIA2 = "/files/dynamicpack/loottables/finallife/trivia_reward_loottable_drop2"+DatapackManager.getResourceFinalLifeTriviaPackVersion2()+".json";
    private static final String LOCAL_TABLE_FINALLIFE_TRIVIA3 = "/files/dynamicpack/loottables/finallife/trivia_reward_loottable_drop3"+DatapackManager.getResourceFinalLifeTriviaPackVersion3()+".json";
    private static final String LOCAL_TABLE_TASK = "/files/dynamicpack/loottables/secretlife/task_reward_loottable"+DatapackManager.getResourceTaskPackVersion()+".json";
    private static final String LOCAL_MCMETA = "/files/dynamicpack/pack.mcmeta";

    private static final String DATAPACK_MAIN = "Life Series Dynamic Datapack";
    //? if < 1.21 {
    /*private static final String DATAPACK_LOOTTABLE = DATAPACK_MAIN+"/data/lifeseriesdynamic/loot_tables";
    *///?} else {
    private static final String DATAPACK_LOOTTABLE = DATAPACK_MAIN+"/data/lifeseriesdynamic/loot_table";
    //?}
    private static final String DATAPACK_MCMETA = DATAPACK_MAIN+"/pack.mcmeta";
    private static final String DATAPACK_TABLE_TRIVIA = DATAPACK_LOOTTABLE+"/trivia_reward_loottable.json";
    private static final String DATAPACK_TABLE_NICELIFE_TRIVIA = DATAPACK_LOOTTABLE+"/nicelife_trivia_reward_loottable.json";
    private static final String DATAPACK_TABLE_FINALLIFE_TRIVIA1 = DATAPACK_LOOTTABLE+"/finallife_trivia_reward_loottable_drop1.json";
    private static final String DATAPACK_TABLE_FINALLIFE_TRIVIA2 = DATAPACK_LOOTTABLE+"/finallife_trivia_reward_loottable_drop2.json";
    private static final String DATAPACK_TABLE_FINALLIFE_TRIVIA3 = DATAPACK_LOOTTABLE+"/finallife_trivia_reward_loottable_drop3.json";
    private static final String DATAPACK_TABLE_TASK = DATAPACK_LOOTTABLE+"/task_reward_loottable.json";
    private static final String DATAPACK_TABLE_TASK_HARD = DATAPACK_LOOTTABLE+"/task_reward_loottable_hard.json";
    private static final String DATAPACK_TABLE_TASK_RED = DATAPACK_LOOTTABLE+"/task_reward_loottable_red.json";

    private static final List<String> lootTableErrors = new ArrayList<>();

    public static void onServerStarted(MinecraftServer server) {
        createDatapack(server);
        copyLootTables(server);
    }

    private static void createDatapack(MinecraftServer server) {
        Path datapackFolder = server.getWorldPath(LevelResource.DATAPACK_DIR);
        ResourceHandler handler = new ResourceHandler();

        datapackFolder.resolve(DATAPACK_MAIN).toFile().mkdirs();
        datapackFolder.resolve(DATAPACK_LOOTTABLE).toFile().mkdirs();
        handler.copyBundledSingleFile(LOCAL_MCMETA, datapackFolder.resolve(DATAPACK_MCMETA));
    }

    public static void copyLootTables(MinecraftServer server) {
        if (server == null) return;
        Path datapackFolder = server.getWorldPath(LevelResource.DATAPACK_DIR);
        ResourceHandler handler = new ResourceHandler();

        File configTrivia = new File(CONFIG_TABLE_TRIVIA);
        if (shouldCopyLootTableToConfig(configTrivia)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_TRIVIA, configTrivia.toPath());
        }
        File configNiceLifeTrivia = new File(CONFIG_TABLE_NICELIFE_TRIVIA);
        if (shouldCopyLootTableToConfig(configNiceLifeTrivia)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_NICELIFE_TRIVIA, configNiceLifeTrivia.toPath());
        }
        File configFinalLifeTrivia1 = new File(CONFIG_TABLE_FINALLIFE_TRIVIA1);
        if (shouldCopyLootTableToConfig(configFinalLifeTrivia1)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_FINALLIFE_TRIVIA1, configFinalLifeTrivia1.toPath());
        }
        File configFinalLifeTrivia2 = new File(CONFIG_TABLE_FINALLIFE_TRIVIA2);
        if (shouldCopyLootTableToConfig(configFinalLifeTrivia2)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_FINALLIFE_TRIVIA2, configFinalLifeTrivia2.toPath());
        }
        File configFinalLifeTrivia3 = new File(CONFIG_TABLE_FINALLIFE_TRIVIA3);
        if (shouldCopyLootTableToConfig(configFinalLifeTrivia3)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_FINALLIFE_TRIVIA3, configFinalLifeTrivia3.toPath());
        }
        File configTask = new File(CONFIG_TABLE_TASK);
        if (shouldCopyLootTableToConfig(configTask)) {
            handler.copyBundledSingleFile(LOCAL_TABLE_TASK, configTask.toPath());
        }

        File configTaskHard = new File(CONFIG_TABLE_TASK_HARD);
        File configTaskRed = new File(CONFIG_TABLE_TASK_RED);
        lootTableErrors.clear();
        try {
            copyTable(server, configTrivia, datapackFolder.resolve(DATAPACK_TABLE_TRIVIA), LOCAL_TABLE_TRIVIA);
			copyTable(server, configNiceLifeTrivia, datapackFolder.resolve(DATAPACK_TABLE_NICELIFE_TRIVIA), LOCAL_TABLE_NICELIFE_TRIVIA);
			copyTable(server, configFinalLifeTrivia1, datapackFolder.resolve(DATAPACK_TABLE_FINALLIFE_TRIVIA1), LOCAL_TABLE_FINALLIFE_TRIVIA1);
			copyTable(server, configFinalLifeTrivia2, datapackFolder.resolve(DATAPACK_TABLE_FINALLIFE_TRIVIA2), LOCAL_TABLE_FINALLIFE_TRIVIA2);
			copyTable(server, configFinalLifeTrivia3, datapackFolder.resolve(DATAPACK_TABLE_FINALLIFE_TRIVIA3), LOCAL_TABLE_FINALLIFE_TRIVIA3);
            copyTable(server, configTask, datapackFolder.resolve(DATAPACK_TABLE_TASK), LOCAL_TABLE_TASK);
            copyTable(server, configTaskHard, datapackFolder.resolve(DATAPACK_TABLE_TASK_HARD), null);
            copyTable(server, configTaskRed, datapackFolder.resolve(DATAPACK_TABLE_TASK_RED), null);
        } catch (Exception e) {
            e.printStackTrace();
            LifeSeries.LOGGER.error("Error copying loot tables: {}", e.getMessage());
        }
    }

    private static void copyTable(MinecraftServer server, File config, Path target, String bundledTable) throws IOException {
        if (bundledTable == null && !config.exists()) {
            Files.deleteIfExists(target);
            return;
        }
        String error = getLootTableError(server, config.toPath());
        if (error != null) {
            String replacement = "The previous version";
            if (!Files.exists(target) || getLootTableError(server, target) != null) {
                if (bundledTable != null) {
                    replacement = "The default loot table";
                    new ResourceHandler().copyBundledSingleFile(bundledTable, target, true);
                }
                else {
                    replacement = "An empty loot table";
                    Files.writeString(target, "{}");
                }
            }
            LifeSeries.LOGGER.error("[CONFIG] Invalid loot table {}: {}", config.getPath(), error);
            String message = "§c[CONFIG] Invalid loot table " + config.getPath() + ". " + replacement + " will be used instead. Read console for error info.";
            lootTableErrors.add(message);
            PlayerUtils.broadcastMessageToAdmins(Component.nullToEmpty(message));
            return;
        }
        Files.copy(config.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String getLootTableError(MinecraftServer server, Path file) {
        try (Reader reader = new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8)) {
            //? if <= 1.21 {
            /*JsonElement json = GsonHelper.parse(reader);
            *///?} else if <= 1.21.5 {
            /*JsonElement json = JsonParser.parseReader(reader);
            *///?} else {
            JsonElement json = StrictJsonParser.parse(reader);
            //?}
            return parseLootTable(server, json);
        } catch (JsonParseException e) {
            return e.getMessage();
        } catch (Exception e) {
            return e.toString();
        }
    }

    private static String parseLootTable(MinecraftServer server, JsonElement json) {
        //? if <= 1.20 && forge {
        /*ForgeHooks.loadLootTable(LootDataType.TABLE.parser(), IdentifierHelper.of("lifeseriesdynamic", "validation"), json, true);
        return null;
        *///?} else if <= 1.20 {
        /*LootDataType.TABLE.parser().fromJson(json, LootTable.class);
        return null;
        *///?} else if <= 1.20.3 {
        /*return LootTable.CODEC.parse(JsonOps.INSTANCE, json).error().map(error -> error.message()).orElse(null);
        *///?} else if <= 26.2 {
        /*return LootTable.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), json).error().map(error -> error.message()).orElse(null);
        *///?} else {
        return LootTable.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, createLookup(server)), json).error().map(error -> error.message()).orElse(null);
        //?}
    }

    //? if >= 26.3 {
    //? if <= 26.3 {
    /*private static RegistryOps.RegistryInfoLookup createLookup(MinecraftServer server) {
    *///?} else {
    private static HolderGetter.Provider createLookup(MinecraftServer server) {
    //?}
        HolderLookup.Provider registries = server.reloadableRegistries().lookup();
        Path lootTables = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve(DATAPACK_LOOTTABLE);
        HolderGetter<LootTable> loaded = registries.lookupOrThrow(Registries.LOOT_TABLE);
        HolderGetter<LootTable> loadedAndDynamic = new HolderGetter<>() {
            @Override
            public Optional<Holder.Reference<LootTable>> get(ResourceKey<LootTable> key) {
                if (!key.identifier().getNamespace().equals("lifeseriesdynamic")) return loaded.get(key);
                if (!Files.exists(lootTables.resolve(key.identifier().getPath() + ".json"))) return Optional.empty();
                return Optional.of(Holder.Reference.createStandAlone(this, key));
            }

            @Override
            public Optional<HolderSet.Named<LootTable>> get(TagKey<LootTable> tag) {
                return loaded.get(tag);
            }
        };
        //? if <= 26.3 {
        /*return new RegistryOps.RegistryInfoLookup() {
        *///?} else {
        return new HolderGetter.Provider() {
        //?}
            @Override
            @SuppressWarnings("unchecked")
            public <T> Optional<HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> key) {
                if (key.equals(Registries.LOOT_TABLE)) return Optional.of((HolderGetter<T>) loadedAndDynamic);
                return registries.lookup(key).map(lookup -> (HolderGetter<T>) lookup);
            }
        };
    }
    //?}

    public static void sendLootTableErrors(ServerPlayer player) {
        for (String error : lootTableErrors) {
            player.sendSystemMessage(Component.nullToEmpty(error));
        }
    }

    public static boolean shouldCopyLootTableToConfig(File file) {
        //? if = 26.3 {
        /*if (file.exists() && file.isFile()) {
            boolean isBroken = false;
            try (var lines = Files.lines(file.toPath())) {
                isBroken = lines.anyMatch(line -> line.contains("\"functions\""));
            } catch (Exception ignored) {}
            if (isBroken) {
                backupLootTable(file);
                return true;
            }
        }
        *///?}

        return !file.exists();
    }

    //? if = 26.3 {
    /*private static void backupLootTable(File file) {
        File backup = new File(file.getPath() + ".bak");
        for (int i = 2; backup.exists(); i++) {
            backup = new File(file.getPath() + ".bak" + i);
        }
        try {
            Files.copy(file.toPath(), backup.toPath());
            LifeSeries.LOGGER.warn("Loot table {} had errors and was replaced with the default. Old file was backed up to {}", file.getPath(), backup.getPath());
        } catch (Exception ignored) {}
    }
    *///?}

    public static void disableDatapack() {
        OtherUtils.executeCommand("datapack disable \"file/Life Series Dynamic Datapack\"");
    }

    public static void enableDatapack() {
        OtherUtils.executeCommand("datapack enable \"file/Life Series Dynamic Datapack\"");
    }
}
