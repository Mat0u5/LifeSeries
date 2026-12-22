package net.mat0u5.lifeseries.registries;

import net.mat0u5.lifeseries.entity.angrysnowman.AngrySnowman;
import net.mat0u5.lifeseries.entity.grapplinghook.GrapplingHook;
import net.mat0u5.lifeseries.entity.rideravager.RideRavager;
import net.mat0u5.lifeseries.entity.snail.Snail;
import net.mat0u5.lifeseries.entity.snail.SnailProtectEntity;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.matlib.events.common.CommonRegistryEvents;
import net.mat0u5.matlib.registries.util.AttributeEntity;import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import java.util.List;

//? if >= 1.20.5
import net.minecraft.world.phys.Vec3;

//? if >= 1.21.2 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?}
//? if <= 26.1 {
/*import net.minecraft.world.level.block.Blocks;
*///?} else {
import net.minecraft.tags.BlockTags;
//?}

public class MobRegistry {
    //? if >= 1.21.2 {
    public static final ResourceKey<EntityType<?>> SNAIL_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Snail.ID
    );
    public static final ResourceKey<EntityType<?>> TRIVIA_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            TriviaBot.ID
    );
    public static final ResourceKey<EntityType<?>> SNOWMAN_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            AngrySnowman.ID
    );
    public static final ResourceKey<EntityType<?>> GRAPPLING_HOOK_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            GrapplingHook.ID
    );
    public static final ResourceKey<EntityType<?>> RIDE_RAVAGER_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            RideRavager.ID
    );
    public static final ResourceKey<EntityType<?>> SNAIL_PROTECT_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            SnailProtectEntity.ID
    );
    //?}
    public static final EntityType<Snail> SNAIL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            Snail.ID,
            EntityType.Builder.of(Snail::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.6f)
                    .clientTrackingRange(512)
                    //? if <= 1.21 {
                    /*.build(Snail.ID.toString())
                    *///?} else {
                    .build(SNAIL_KEY)
                    //?}
    );
    public static final EntityType<TriviaBot> TRIVIA_BOT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            TriviaBot.ID,
            EntityType.Builder.of(TriviaBot::new, MobCategory.AMBIENT)
                    .sized(0.65f, 1.8f)
                    .clientTrackingRange(512)
                    //? if <= 1.21 {
                    /*.build(TriviaBot.ID.toString())
                    *///?} else {
                    .build(TRIVIA_KEY)
                     //?}
    );
    public static final EntityType<AngrySnowman> ANGRY_SNOWMAN = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            AngrySnowman.ID,
            EntityType.Builder.of(AngrySnowman::new, MobCategory.MISC)
                    //? if <= 26.1 {
                    /*.immuneTo(Blocks.POWDER_SNOW)
                    *///?} else {
                    .immuneTo(BlockTags.POLAR_BEAR_IMMUNE_TO)
                    //?}

                    .sized(0.7F, 1.9F)

                    //? if >= 1.20.5 {
                    .eyeHeight(1.7F)
                    //?}
                    .clientTrackingRange(8)
                    //? if <= 1.21 {
                    /*.build(AngrySnowman.ID.toString())
                    *///?} else {
                    .build(SNOWMAN_KEY)
                     //?}
    );

    public static final EntityType<GrapplingHook> GRAPPLING_HOOK = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            GrapplingHook.ID,
            EntityType.Builder.<GrapplingHook>of(GrapplingHook::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    //? if <= 1.21 {
                    /*.build(GrapplingHook.ID.toString())
                    *///?} else {
                    .build(GRAPPLING_HOOK_KEY)
                    //?}
    );

    // Mostly matches vanilla ravager size in EntityTypes
    public static final EntityType<RideRavager> RIDE_RAVAGER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            RideRavager.ID,
            EntityType.Builder.<RideRavager>of(RideRavager::new, MobCategory.MONSTER)
                    .sized(1.95f, 2.2f)
                    //? if >= 1.20.5
                    .passengerAttachments(new Vec3(0.0, 2.2625, -0.0625))
                    .clientTrackingRange(10)
                    //? if <= 1.21 {
                    /*.build(RideRavager.ID.toString())
                    *///?} else {
                    .build(RIDE_RAVAGER_KEY)
                    //?}
    );

    public static final EntityType<SnailProtectEntity> SNAIL_PROTECT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            SnailProtectEntity.ID,
            EntityType.Builder.<SnailProtectEntity>of(SnailProtectEntity::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.6f)
                    .clientTrackingRange(512)
                    //? if <= 1.21 {
                    /*.build(SnailProtectEntity.ID.toString())
                    *///?} else {
                    .build(SNAIL_PROTECT_KEY)
                    //?}
    );

    public static void registerMobs() {
        CommonRegistryEvents.MOB_ATTRIBUTE.register(MobRegistry::registerAttributes);
    }

    public static List<AttributeEntity> registerAttributes() {
        return List.of(
                new AttributeEntity(SNAIL, Snail.createAttributes().build()),
                new AttributeEntity(TRIVIA_BOT, TriviaBot.createAttributes().build()),
                new AttributeEntity(ANGRY_SNOWMAN, AngrySnowman.createAttributes().build()),
                new AttributeEntity(RIDE_RAVAGER, RideRavager.createAttributes().build()),
                new AttributeEntity(SNAIL_PROTECT, Snail.createAttributes().build())
        );
    }
}

