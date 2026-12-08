package io.github.gaming32.bingo.datagen.goal;

import io.github.gaming32.bingo.conditions.BlockPatternCondition;
import io.github.gaming32.bingo.conditions.PillarCondition;
import io.github.gaming32.bingo.conditions.StairwayToHeavenCondition;
import io.github.gaming32.bingo.data.BingoDifficulties;
import io.github.gaming32.bingo.data.BingoTags;
import io.github.gaming32.bingo.data.goal.BingoGoal;
import io.github.gaming32.bingo.data.icons.BlockIcon;
import io.github.gaming32.bingo.data.icons.CycleIcon;
import io.github.gaming32.bingo.data.icons.EntityIcon;
import io.github.gaming32.bingo.data.icons.EntityTypeTagCycleIcon;
import io.github.gaming32.bingo.data.icons.IndicatorIcon;
import io.github.gaming32.bingo.data.icons.ItemTagCycleIcon;
import io.github.gaming32.bingo.data.subs.BingoSub;
import io.github.gaming32.bingo.data.tags.bingo.BingoDamageTypeTags;
import io.github.gaming32.bingo.data.tags.bingo.BingoEntityTypeTags;
import io.github.gaming32.bingo.data.tags.bingo.BingoFeatureTags;
import io.github.gaming32.bingo.data.tags.bingo.BingoItemTags;
import io.github.gaming32.bingo.datagen.BingoDataGenUtil;
import io.github.gaming32.bingo.triggers.BreakBlockTrigger;
import io.github.gaming32.bingo.triggers.CompleteMapTrigger;
import io.github.gaming32.bingo.triggers.EnchantedItemTrigger;
import io.github.gaming32.bingo.triggers.EntityKilledPlayerTrigger;
import io.github.gaming32.bingo.triggers.EntityTrigger;
import io.github.gaming32.bingo.triggers.EquipItemTrigger;
import io.github.gaming32.bingo.triggers.GrowFeatureTrigger;
import io.github.gaming32.bingo.triggers.ItemPickedUpTrigger;
import io.github.gaming32.bingo.triggers.KillItemTrigger;
import io.github.gaming32.bingo.triggers.RelativeStatsTrigger;
import io.github.gaming32.bingo.triggers.TotalCountInventoryChangeTrigger;
import io.github.gaming32.bingo.util.BingoUtil;
import io.github.gaming32.bingo.util.BlockPattern;
import io.github.gaming32.bingo.util.Identifiers;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.DamagePredicate;
import net.minecraft.advancements.predicates.DamageSourcePredicate;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.TagPredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.BredAnimalsTrigger;
import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.CuredZombieVillagerTrigger;
import net.minecraft.advancements.triggers.FilledBucketTrigger;
import net.minecraft.advancements.triggers.ItemDurabilityTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.triggers.KilledByArrowTrigger;
import net.minecraft.advancements.triggers.KilledTrigger;
import net.minecraft.advancements.triggers.PickedUpItemTrigger;
import net.minecraft.advancements.triggers.PlayerInteractTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.advancements.triggers.StartRidingTrigger;
import net.minecraft.advancements.triggers.TameAnimalTrigger;
import net.minecraft.advancements.triggers.UsedTotemTrigger;
import net.minecraft.advancements.triggers.UsingItemTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.component.predicates.JukeboxPlayablePredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.gaming32.bingo.datagen.goal.GoalIds.Hard.*;

public class HardGoalProvider extends DifficultyGoalProvider {
    public HardGoalProvider(BootstrapContext<BingoGoal> context) {
        super(BingoDifficulties.HARD, context);
    }

    @Override
    public void addGoals() {
        final var bannerPatterns = context.lookup(Registries.BANNER_PATTERN);
        final var enchantments = context.lookup(Registries.ENCHANTMENT);
        final var items = context.lookup(Registries.ITEM);
        final var entityTypes = context.lookup(Registries.ENTITY_TYPE);
        final var blocks = context.lookup(Registries.BLOCK);
        final var damageTypes = context.lookup(Registries.DAMAGE_TYPE);
        final var features = context.lookup(Registries.FEATURE);

        addGoal(GoalBuilder.of(LEVEL_10_ENCHANT)
            .criterion(context, "enchant", EnchantedItemTrigger.builder().requiredLevels(MinMaxBounds.Ints.atLeast(10)).build())
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
            .name("level_10_enchant")
            .icon(context, new ItemStackTemplate(Items.ENCHANTING_TABLE, 10)));
        addGoal(GoalBuilder.of(MILK_MOOSHROOM)
            .criterion(context, "obtain", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(items, Items.BUCKET),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.MOOSHROOM).build()))
            ))
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("milk_mooshroom")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.MOOSHROOM))
            .infrequency(2)
        );
        addGoal(GoalBuilder.of(SHEAR_MOOSHROOM)
            .criterion(context, "obtain", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(items, Items.SHEARS),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.MOOSHROOM).build()))
            ))
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("shear_mooshroom")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.COW))
            .infrequency(2)
        );
        addGoal(obtainItemGoal(SEA_LANTERN, items, Items.SEA_LANTERN, 2, 5)
            .tags(BingoTags.OVERWORLD, BingoTags.OCEAN));
        addGoal(obtainItemGoal(SPONGE, items, Items.SPONGE)
            .tooltip("sponge")
            .tags(BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(LISTEN_TO_MUSIC)
            .criterion(context, "obtain", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(blocks, Blocks.JUKEBOX)),
                ItemPredicate.Builder.item()
                    .withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.JUKEBOX_PLAYABLE, JukeboxPlayablePredicate.any())
                        .build()
                    )
            ))
            .tags(BingoTags.ITEM)
            .name("listen_to_music")
            .icon(context, Items.JUKEBOX));
        addGoal(obtainSomeItemsFromTag(DIFFERENT_FLOWERS, ConventionalItemTags.FLOWERS, "bingo.goal.different_flowers", 11, 14)
            .antisynergy("flowers")
            .infrequency(3)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(DIAMOND_BLOCK, items, Items.DIAMOND_BLOCK, 2, 4)
            .infrequency(2));
        addGoal(GoalBuilder.of(ZOMBIFIED_PIGLIN_SWORD)
            .criterion(context, "pickup", ItemPickedUpTrigger.TriggerInstance.pickedUpFrom(
                ItemPredicate.Builder.item().of(items, Items.GOLDEN_SWORD).build(),
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.ZOMBIFIED_PIGLIN).build()
            ))
            .reactant("pacifist")
            .tags(BingoTags.ITEM, BingoTags.COMBAT, BingoTags.NETHER)
            .name("zombified_piglin_sword")
            .icon(context, Items.GOLDEN_SWORD));
        // TODO: finish by launching fireworks of n different colors
        addGoal(GoalBuilder.of(FINISH_ON_BLAZE_SPAWNER)
            .criterion(context, "spawner", PlayerTrigger.TriggerInstance.located(EntityPredicate.Builder.entity()
                .steppingOn(LocationPredicate.Builder.location()
                    .setBlock(spawnerPredicate(blocks, entityTypes, EntityTypes.BLAZE))
                )
            ))
            .tags(BingoTags.ACTION, BingoTags.NETHER, BingoTags.COMBAT, BingoTags.FINISH)
            .name(Component.translatable(
                "bingo.goal.finish_on_top_of_a",
                Component.translatable(
                    "bingo.spawner",
                    EntityTypes.BLAZE.getDescription(),
                    Blocks.SPAWNER.getName()
                )
            ))
            .icon(context, Blocks.SPAWNER)
        );
        addGoal(obtainSomeItemsFromTag(WOOL, ItemTags.WOOL, "bingo.goal.wool", 12, 14)
            .antisynergy("wool_color")
            .infrequency(4)
            .tags(BingoTags.COLOR, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(TERRACOTTA, ItemTags.TERRACOTTA, "bingo.goal.terracotta", 12, 14)
            .reactant("use_furnace")
            .antisynergy("terracotta_color")
            .infrequency(4)
            .tags(BingoTags.COLOR, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(GLAZED_TERRACOTTA, ConventionalItemTags.GLAZED_TERRACOTTAS, "bingo.goal.glazed_terracotta", 11, 14)
            .reactant("use_furnace")
            .antisynergy("glazed_terracotta_color")
            .infrequency(4)
            .tags(BingoTags.COLOR, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(CONCRETE, ConventionalItemTags.CONCRETES, "bingo.goal.concrete", 11, 14)
            .antisynergy("concrete_color")
            .infrequency(4)
            .tags(BingoTags.COLOR, BingoTags.OVERWORLD));
        addGoal(bedRowGoal(BED_ROW, 11, 14));
        addGoal(GoalBuilder.of(POISON_PARROT)
            .criterion(context, "poison", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(items, Items.COOKIE),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PARROT).build()))
            ))
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("poison_parrot")
            .icon(context, Items.COOKIE)
            .infrequency(2)
            .reactant("pacifist"));
        addGoal(GoalBuilder.of(TAME_PARROT)
            .criterion(context, "tame", TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PARROT)))
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("tame_parrot")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.PARROT))
            .infrequency(2)
        );
        addGoal(GoalBuilder.of(ICE_ON_MAGMA)
            .criterion(context, "obtain", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(AllOfCondition.allOf(
                AnyOfCondition.anyOf(
                    MatchBlock.blockMatches(blocks, Blocks.ICE),
                    MatchBlock.blockMatches(blocks, Blocks.MAGMA_BLOCK)
                ),
                BlockPatternCondition.builder().aisle("i", "m")
                    .where('i', BlockPredicate.Builder.block().of(blocks, Blocks.ICE))
                    .where('m', BlockPredicate.Builder.block().of(blocks, Blocks.MAGMA_BLOCK))
                    .rotations(BlockPattern.Rotations.NONE))))
            .tags(BingoTags.ITEM, BingoTags.BUILD, BingoTags.OVERWORLD)
            .name("ice_on_magma")
            .icon(context, Items.BASALT));
        addGoal(obtainLevelsGoal(LEVELS, 27, 37));
        addGoal(blockCubeGoal(ICE_CUBE, Items.ICE, BlockTags.ICE, Blocks.ICE.getName()));
        addGoal(GoalBuilder.of(STAIRWAY_TO_HEAVEN)
            .criterion(context, "stairway", CriteriaTriggers.LOCATION.createCriterion(
                new PlayerTrigger.TriggerInstance(
                    Optional.of(BingoDataGenUtil.allOf(
                        LocationCheck.checkLocation(
                            LocationPredicate.Builder.location().setY(MinMaxBounds.Doubles.atLeast(319))
                        ).build(),
                        StairwayToHeavenCondition.INSTANCE
                    ))
                )
            ))
            .name("stairway_to_heaven")
            .tooltip("stairway_to_heaven")
            .tags(BingoTags.BUILD, BingoTags.OVERWORLD, BingoTags.FINISH)
            .icon(context, Blocks.COBBLESTONE_STAIRS)
        );
        addGoal(GoalBuilder.of(KILL_GHAST_IN_OVERWORLD)
            .criterion(context, "murder", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity()
                .of(entityTypes, EntityTypes.GHAST)
                .located(LocationPredicate.Builder.inDimension(Level.OVERWORLD))
            ))
            .name("kill_ghast_in_overworld")
            .tags(BingoTags.ACTION, BingoTags.NETHER, BingoTags.OVERWORLD)
            .icon(context, Items.GHAST_TEAR)
            .reactant("pacifist"));
        addGoal(obtainItemGoal(ENCHANTED_GOLDEN_APPLE, items, Items.ENCHANTED_GOLDEN_APPLE));

        addGoal(GoalBuilder.of(NEVER_WEAR_ARMOR_OR_USE_SHIELDS)
            .criterion(context, "equip", EquipItemTrigger.builder()
                .newItem(ItemPredicate.Builder.item().of(items, ConventionalItemTags.ARMORS).build())
                .slots(EquipmentSlot.Type.HUMANOID_ARMOR)
                .build()
            )
            .criterion(context, "use", CriteriaTriggers.USING_ITEM.createCriterion(
                new UsingItemTrigger.TriggerInstance(
                    Optional.empty(),
                    Optional.of(ItemPredicate.Builder.item().of(items, ConventionalItemTags.SHIELD_TOOLS).build())
                )
            ))
            .requirements(AdvancementRequirements.Strategy.OR)
            .tags(BingoTags.NEVER)
            .name("never_wear_armor_or_use_shields")
            .tooltip("never_wear_armor_or_use_shields")
            .icon(context, makeItemWithGlint(Items.SHIELD))
            .antisynergy("never_wear_armor")
            .catalyst("wear_armor")
        );
        addGoal(GoalBuilder.of(FULL_IRON_MOB)
            .criterion(context, "kill", CriteriaTriggers.PLAYER_KILLED_ENTITY.createCriterion(
                new KilledTrigger.TriggerInstance(
                    Optional.empty(),
                    Optional.of(BingoDataGenUtil.allOf(
                        LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.THIS,
                            EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PLAYER).build()
                        ).invert(),
                        LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.THIS,
                            EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment()
                                .head(ItemPredicate.Builder.item().of(items, Items.IRON_HELMET))
                                .chest(ItemPredicate.Builder.item().of(items, Items.IRON_CHESTPLATE))
                                .legs(ItemPredicate.Builder.item().of(items, Items.IRON_LEGGINGS))
                                .feet(ItemPredicate.Builder.item().of(items, Items.IRON_BOOTS))
                                .build()
                            )
                        )
                    )),
                    Optional.empty()
                )
            ))
            .tags(BingoTags.ACTION, BingoTags.COMBAT)
            .reactant("pacifist")
            .name("full_iron_mob")
            .icon(context, makeItemWithGlint(Items.IRON_SWORD))
        );
        addGoal(GoalBuilder.of(ENCHANT_5_ITEMS)
            .criterion(context, "enchant", RelativeStatsTrigger.builder()
                .stat(Stats.ENCHANT_ITEM, MinMaxBounds.Ints.atLeast(5))
                .build()
            )
            .progress("enchant")
            .name("enchant_5_items")
            .icon(context, makeItemWithGlint(new ItemStackTemplate(Items.STICK, 5)))
            .antisynergy("enchant")
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
        );
        addGoal(GoalBuilder.of(NEVER_USE_BUCKETS)
            .criterion(context, "filled_bucket", CriteriaTriggers.FILLED_BUCKET.createCriterion(
                new FilledBucketTrigger.TriggerInstance(Optional.empty(), Optional.empty())
            ))
            .criterion(context, "placed_block", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, ConventionalItemTags.BUCKETS))))
            .criterion(context, "use_on_entity", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(ItemPredicate.Builder.item().of(items, ConventionalItemTags.BUCKETS), Optional.empty()))
            .criterion(context, "consume", ConsumeItemTrigger.TriggerInstance.usedItem(ItemPredicate.Builder.item().of(items, ConventionalItemTags.BUCKETS)))
            .requirements(AdvancementRequirements.Strategy.OR)
            .tags(BingoTags.NEVER)
            .catalyst("use_buckets")
            .name("never_use_buckets")
            .icon(context, Items.BUCKET));
        addGoal(obtainItemGoal(CONDUIT, items, Items.CONDUIT)
            .tags(BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(DEAD_CORAL_BLOCKS, BingoItemTags.DEAD_CORAL_BLOCKS, "bingo.goal.dead_coral_blocks", 2, 5)
            .tags(BingoTags.OCEAN, BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(SEA_PICKLE, items, Items.SEA_PICKLE, 16, 32)
            .tags(BingoTags.OCEAN, BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(VOID_DEATH_TO_ENTITY)
            .criterion(context, "death", EntityKilledPlayerTrigger.builder()
                .source(DamageSourcePredicate.Builder.damageType()
                    .tag(TagPredicate.is(damageTypes, BingoDamageTypeTags.VOID))
                    .build()
                )
                .build()
            )
            .tags(BingoTags.ACTION)
            .name("void_death_to_entity")
            .icon(context, Blocks.CONCRETE.black())
        );
        addGoal(obtainItemGoal(COOKIE, items, Items.COOKIE)
            .tags(BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(MEGA_JUNGLE_TREE)
            .criterion(context, "grow", GrowFeatureTrigger.builder()
                .feature(features, BingoFeatureTags.MEGA_JUNGLE_TREES)
                .build()
            )
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("mega_jungle_tree")
            .icon(context, new ItemStackTemplate(Items.JUNGLE_SAPLING, 4))
        );
        addGoal(obtainItemGoal(PRISMARINE_SHARD, items, Items.PRISMARINE_SHARD, 2, 10)
            .infrequency(2)
            .tags(BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(POPLAR_LOG, items, Items.POPLAR_LOG, 16, 32)
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(POPLAR_WOOD, items, Items.POPLAR_WOOD, 11, 20)
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(STRIPPED_POPLAR_WOOD, items, Items.STRIPPED_POPLAR_WOOD, 11, 20)
            .reactant("axe_use")
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(STRIPPED_POPLAR_LOG, items, Items.STRIPPED_POPLAR_LOG, 11, 20)
            .reactant("axe_use")
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(DIFFERENT_EXPLORER_MAPS, BingoItemTags.EXPLORER_MAPS, "bingo.goal.different_explorer_maps", 2, 3)
            .antisynergy("explorer_maps")
            .tags(BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(JUNGLE_LOG, items, Items.JUNGLE_LOG, 16, 32)
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(JUNGLE_WOOD, items, Items.JUNGLE_WOOD, 11, 20)
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(STRIPPED_JUNGLE_WOOD, items, Items.STRIPPED_JUNGLE_WOOD, 11, 20)
            .reactant("axe_use")
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(STRIPPED_JUNGLE_LOG, items, Items.STRIPPED_JUNGLE_LOG, 11, 20)
            .reactant("axe_use")
            .infrequency(4)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(DIAMOND_IN_NAME, BingoItemTags.DIAMOND_IN_NAME, "bingo.goal.diamond_in_name", 5, 7)
            .antisynergy("diamond_items")
            .tooltip("diamond_in_name"));
        addGoal(GoalBuilder.of(DESTROY_SPAWNER)
            .criterion(context, "destroy", BreakBlockTrigger.builder().block(blocks, Blocks.SPAWNER).build())
            .name("destroy_spawner")
            .icon(context, Blocks.SPAWNER)
            .tags(BingoTags.ACTION, BingoTags.COMBAT));
        addGoal(obtainItemGoal(POPPED_CHORUS_FRUIT, items, Items.POPPED_CHORUS_FRUIT, 32, 64)
            .tags(BingoTags.END));
        addGoal(GoalBuilder.of(VILLAGER_IN_END)
            .criterion(context, "kill", KilledTrigger.TriggerInstance.playerKilledEntity(
                EntityPredicate.Builder.entity()
                    .of(entityTypes, EntityTypes.VILLAGER)
                    .located(LocationPredicate.Builder.inDimension(Level.END))
            ))
            .tags(BingoTags.ACTION, BingoTags.END, BingoTags.VILLAGE, BingoTags.COMBAT)
            .reactant("pacifist")
            .name(Component.translatable("bingo.goal.villager_in_end", EntityTypes.VILLAGER.getDescription()))
            .icon(context, Blocks.CAULDRON)
        );
        addGoal(obtainItemGoal(DRAGON_BREATH, items, Items.DRAGON_BREATH, 5, 16)
            .tags(BingoTags.COMBAT, BingoTags.END));
        addGoal(obtainItemGoal(DRAGON_EGG, items, Items.DRAGON_EGG)
            .tags(BingoTags.COMBAT, BingoTags.END));
        addGoal(GoalBuilder.of(COMPLETE_FULL_SIZE_MAP)
            .criterion(context, "complete", CompleteMapTrigger.TriggerInstance.completeMap(
                MinMaxBounds.Ints.atLeast(MapItemSavedData.MAX_SCALE)
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
            .name("complete_full_size_map")
            .icon(context, Items.FILLED_MAP)
            .antisynergy("complete_map"));
        addGoal(GoalBuilder.of(DIE_TO_VILLAGER)
            .criterion(context, "die", EntityKilledPlayerTrigger.builder()
                .creditedEntity(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.VILLAGER).build())
                .build()
            )
            .tags(BingoTags.VILLAGE, BingoTags.OVERWORLD, BingoTags.STAT, BingoTags.COMBAT)
            .name(Component.translatable("bingo.goal.die_to_villager", EntityTypes.VILLAGER.getDescription()))
            .tooltip("die_to_villager")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.VILLAGER))
        );
        addGoal(GoalBuilder.of(POP_TOTEM)
            .criterion(context, "totem", UsedTotemTrigger.TriggerInstance.usedTotem(items, Items.TOTEM_OF_UNDYING))
            .name("pop_totem")
            .icon(context, Items.TOTEM_OF_UNDYING)
            .tags(BingoTags.ITEM, BingoTags.OVERWORLD));
        addGoal(obtainAllItemsFromTag(ItemTags.SWORDS, "swords")
            .tags(BingoTags.NETHER)
            .tooltip("all_somethings.tools")
        );
        addGoal(obtainAllItemsFromTag(ItemTags.PICKAXES, "pickaxes")
            .tags(BingoTags.NETHER)
            .tooltip("all_somethings.tools")
        );
        addGoal(GoalBuilder.of(PACIFIST)
            .criterion(context, "kill", KilledTrigger.TriggerInstance.playerKilledEntity())
            .tags(BingoTags.NEVER, BingoTags.STAT)
            .name("pacifist")
            .tooltip("pacifist")
            .icon(context, Items.DIAMOND_SWORD)
            .catalyst("pacifist"));
        addGoal(GoalBuilder.of(SCAFFOLDING_TOWER)
            .criterion(context, "destroy", BreakBlockTrigger.builder()
                .location(
                    Holder.direct(new LocationCheck(
                        Optional.of(LocationPredicate.Builder.atYLocation(MinMaxBounds.Doubles.atMost(-58)).build()),
                        BlockPos.ZERO
                    )),
                    Holder.direct(new PillarCondition(379, Optional.of(BlockPredicate.Builder.block().of(blocks, Blocks.SCAFFOLDING).build())))
                )
                .build()
            )
            .tags(BingoTags.BUILD, BingoTags.OVERWORLD, BingoTags.FINISH)
            .name("scaffolding_tower")
            .tooltip("scaffolding_tower")
            .icon(context, makeItemWithGlint(Blocks.SCAFFOLDING))
        );
        addGoal(GoalBuilder.of(FEED_PANDA_CAKE)
            .criterion(context, "feed", CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.createCriterion(
                new PickedUpItemTrigger.TriggerInstance(
                    Optional.empty(),
                    Optional.of(ItemPredicate.Builder.item().of(items, Blocks.CAKE).build()),
                    Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PANDA).build()))
                )
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .name(Component.translatable(
                "bingo.goal.feed_panda_cake",
                EntityTypes.PANDA.getDescription(), Blocks.CAKE.getName()
            ))
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.PANDA))
        );
        addGoal(GoalBuilder.of(BREED_PANDAS)
            .criterion(context, "breed", BredAnimalsTrigger.TriggerInstance.bredAnimals(
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PANDA)
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .name("breed_pandas")
            .icon(context, Items.BAMBOO)
        );
        addGoal(GoalBuilder.of(DISARM_PILLAGER)
            .criterion(context, "break", EntityTrigger.TriggerInstance.brokeCrossbow(
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PILLAGER).build()
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.COMBAT, BingoTags.RARE_BIOME)
            .name(Component.translatable(
                "bingo.goal.disarm_pillager",
                EntityTypes.PILLAGER.getDescription()
            ))
            .icon(context, Items.CROSSBOW)
        );
        addGoal(GoalBuilder.of(STUN_RAVAGER)
            .criterion(context, "stun", EntityTrigger.TriggerInstance.stunnedRavager())
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.COMBAT, BingoTags.VILLAGE)
            .name(Component.translatable(
                "bingo.goal.stun_ravager",
                EntityTypes.RAVAGER.getDescription()
            ))
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.RAVAGER))
        );
        addGoal(GoalBuilder.of(HERO_OF_THE_VILLAGE)
            .criterion(context, "raid_won", PlayerTrigger.TriggerInstance.raidWon())
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.COMBAT, BingoTags.VILLAGE)
            .reactant("pacifist")
            .name(Component.translatable("advancements.adventure.hero_of_the_village.title"))
            .icon(context, Raid.getOminousBannerTemplate(bannerPatterns))
        );
        addGoal(GoalBuilder.of(OCELOT_TRUST)
            .criterion(context, "trust", TameAnimalTrigger.TriggerInstance.tamedAnimal(
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.OCELOT)
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .name(Component.translatable(
                "bingo.goal.ocelot_trust",
                EntityTypes.OCELOT.getDescription()
            ))
            .icon(context, Items.SALMON)
        );
        addGoal(obtainItemGoal(ENDER_EYE, items, Items.ENDER_EYE, 12, 12)
            .reactant("pacifist")
            .tags(BingoTags.NETHER, BingoTags.COMBAT)
            .tooltip(Component.translatable("bingo.goal.ender_eye.hard.tooltip")));
        addGoal(obtainItemGoal(NETHERITE_INGOT, items, Items.NETHERITE_INGOT)
            .tags(BingoTags.NETHER));
        addGoal(obtainItemGoal(WITHER_SKELETON_SKULL, items, Items.WITHER_SKELETON_SKULL)
            .reactant("pacifist")
            .tags(BingoTags.NETHER, BingoTags.COMBAT, BingoTags.RARE_BIOME));
        addGoal(obtainItemGoal(GILDED_BLACKSTONE, items, Items.GILDED_BLACKSTONE)
            .tags(BingoTags.NETHER, BingoTags.RARE_BIOME));
        addGoal(GoalBuilder.of(USE_LODESTONE)
            .criterion(context, "use", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                LocationPredicate.Builder.location().setBlock(
                    BlockPredicate.Builder.block().of(blocks, Blocks.LODESTONE)
                ),
                ItemPredicate.Builder.item().of(items, Items.COMPASS)
            ))
            .tags(BingoTags.ACTION, BingoTags.NETHER)
            .name(Component.translatable(
                "bingo.goal.use_lodestone",
                Component.translatable(Items.COMPASS.getDescriptionId()), Blocks.LODESTONE.getName()
            ))
            .icon(context, Blocks.LODESTONE)
        );
        addGoal(GoalBuilder.of(PIGLIN_BRUTE_AXE)
            .criterion(context, "give", CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.createCriterion(
                new PickedUpItemTrigger.TriggerInstance(
                    Optional.empty(),
                    Optional.of(ItemPredicate.Builder.item()
                        .of(items, ItemTags.AXES)
                        .withComponents(DataComponentMatchers.Builder.components()
                            .partial(DataComponentPredicates.ENCHANTMENTS, createAnyEnchantmentsRequirement())
                            .build()
                        )
                        .build()
                    ),
                    Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity()
                        .of(entityTypes, EntityTypes.PIGLIN_BRUTE)
                        .build()
                    ))
                )
            ))
            .tags(BingoTags.ACTION, BingoTags.NETHER, BingoTags.COMBAT)
            .name(Component.translatable("bingo.goal.piglin_brute_axe", EntityTypes.PIGLIN_BRUTE.getDescription()))
            .icon(context, makeItemWithGlint(Items.GOLDEN_AXE))
        );
        addGoal(GoalBuilder.of(_6X6SCAFFOLDING)
            .criterion(context, "obtain", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(AllOfCondition.allOf(
                MatchBlock.blockMatches(blocks, Blocks.SCAFFOLDING),
                BlockPatternCondition.builder().aisle(
                    "########",
                    "#      #",
                    "#      #",
                    "#      #",
                    "#      #",
                    "#      #",
                    "#      #"
                ).where('#', BlockPredicate.Builder.block().of(blocks, Blocks.SCAFFOLDING)))))
            .tags(BingoTags.OVERWORLD, BingoTags.BUILD)
            .name("6x6scaffolding")
            .tooltip("6x6scaffolding")
            .tooltipIcon(Identifiers.bingo("textures/gui/tooltips/6x6scaffolding.png"))
            .icon(context, Items.SCAFFOLDING));
        addGoal(obtainItemGoal(HONEY_BLOCK, items, Items.HONEY_BLOCK, 2, 5)
            .setAntisynergy("honey")
            .infrequency(2)
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(HONEYCOMB_BLOCK, items, Items.HONEYCOMB_BLOCK, 6, 15)
            .setAntisynergy("honeycomb")
            .infrequency(2)
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(KILL_WANDERING_TRADER)
            .criterion(context, "kill", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.WANDERING_TRADER)))
            .name("kill_wandering_trader")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.WANDERING_TRADER))
            .reactant("pacifist")
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.COMBAT));
        addGoal(GoalBuilder.of(CURE_ZOMBIE_VILLAGER)
            .criterion(context, "cure", CuredZombieVillagerTrigger.TriggerInstance.curedZombieVillager())
            .name("cure_zombie_villager")
            .icon(context, Items.GOLDEN_APPLE)
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(BURN_MENDING_BOOK)
            .criterion(context, "obtain", KillItemTrigger.builder()
                .item(ItemPredicate.Builder.item()
                    .of(items, Items.ENCHANTED_BOOK)
                    .withComponents(DataComponentMatchers.Builder.components()
                        .partial(
                            DataComponentPredicates.STORED_ENCHANTMENTS,
                            EnchantmentsPredicate.storedEnchantments(List.of(
                                new EnchantmentPredicate(enchantments.getOrThrow(Enchantments.MENDING), MinMaxBounds.Ints.ANY)
                            ))
                        )
                        .build()
                    )
                    .build()
                )
                .damage(DamagePredicate.Builder.damageInstance().type(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(damageTypes, DamageTypeTags.IS_FIRE))).build())
                .build()
            )
            .name("burn_mending_book")
            .icon(context, Blocks.FIRE, Items.ENCHANTED_BOOK)
            .tags(BingoTags.ACTION));
        // TODO: never smelt with furnaces
        addGoal(GoalBuilder.of(HUGE_FUNGUS_IN_OVERWORLD)
            .criterion(context, "grow", GrowFeatureTrigger.builder()
                .feature(features, BingoFeatureTags.HUGE_FUNGI)
                .location(LocationPredicate.Builder.inDimension(Level.OVERWORLD).build())
                .build()
            )
            .name("huge_fungus_in_overworld")
            .icon(context, Items.WARPED_FUNGUS)
            .antisynergy("grow_fungus")
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.NETHER));
        addGoal(GoalBuilder.of(DIRT_NETHERRACK_END_STONE)
            .sub("count", BingoSub.random(32, 64))
            .criterion(context, "items", TotalCountInventoryChangeTrigger.builder()
                .items(
                    ItemPredicate.Builder.item().of(items, Blocks.DIRT).withCount(MinMaxBounds.Ints.atLeast(0)).build(),
                    ItemPredicate.Builder.item().of(items, Blocks.NETHERRACK).withCount(MinMaxBounds.Ints.atLeast(0)).build(),
                    ItemPredicate.Builder.item().of(items, Blocks.END_STONE).withCount(MinMaxBounds.Ints.atLeast(0)).build()
                )
                .build(),
                subber -> subber.sub("conditions.items.*.count.min", "count")
            )
            .progress("items")
            .tags(BingoTags.ITEM, BingoTags.OVERWORLD, BingoTags.NETHER, BingoTags.END)
            .name(
                Component.translatable(
                    "bingo.goal.dirt_netherrack_end_stone",
                    0, Blocks.DIRT.getName(), Blocks.NETHERRACK.getName(), Blocks.END_STONE.getName()
                ),
                subber -> subber.sub("with.0", "count")
            )
            .icon(context, new CycleIcon(
                BlockIcon.ofBlock(Blocks.DIRT),
                BlockIcon.ofBlock(Blocks.NETHERRACK),
                BlockIcon.ofBlock(Blocks.END_STONE)
            ), subber -> subber.sub("icons.*.item.count", "count"))
        );
        addGoal(GoalBuilder.of(TAME_MULE)
            .criterion(context, "obtain", TameAnimalTrigger.TriggerInstance.tamedAnimal(
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.MULE)
            ))
            .name("tame_mule")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.MULE))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
        );
        addGoal(GoalBuilder.of(CARROT_STICK_TO_ROD)
            .criterion(context, "break", ItemDurabilityTrigger.TriggerInstance.changedDurability(
                Optional.of(ItemPredicate.Builder.item().of(items, Items.CARROT_ON_A_STICK).build()),
                MinMaxBounds.Ints.atMost(0)
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
            .name(Component.translatable(
                "bingo.goal.carrot_stick_to_rod",
                Component.translatable(Items.CARROT_ON_A_STICK.getDescriptionId()),
                Component.translatable(Items.FISHING_ROD.getDescriptionId())
            ))
            .icon(context, Items.CARROT_ON_A_STICK));
        addGoal(obtainItemGoal(SKULL_BANNER_PATTERN, items, Items.SKULL_BANNER_PATTERN)
            .tags(BingoTags.NETHER, BingoTags.COMBAT, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .icon(context, makeBannerWithPattern(Items.BANNER.white(), bannerPatterns.getOrThrow(BannerPatterns.SKULL), DyeColor.BLACK)));
        addGoal(obtainItemGoal(TURTLE_HELMET, items, Items.TURTLE_HELMET)
            .tags(BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(obtainItemGoal(SNIFFER_EGG, items, Items.SNIFFER_EGG)
            .tags(BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(ARMOR_TRIMS, BingoItemTags.TRIM_TEMPLATES, "bingo.goal.armor_trims", 3, 3)
            .antisynergy("armor_trims"));
        addGoal(obtainSomeItemsFromTag(BONEMEALABLE_BLOCKS, BingoItemTags.BONEMEALABLE, "bingo.goal.bonemealable", 15, 25)
            .antisynergy("bonemealable"));
        addGoal(obtainSomeItemsFromTag(FOOD, ConventionalItemTags.FOODS, "bingo.goal.food", 15, 20)
            .antisynergy("food"));
        addGoal(obtainItemGoal(MACE, items, Items.MACE)
            .tags(BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(NAUTILUS_ARMOR, BingoItemTags.NAUTILUS_ARMOR, "bingo.goal.some_nautilus_armor", 2, 3)
            .tags(BingoTags.OVERWORLD, BingoTags.OCEAN)
            .antisynergy("nautilus_armor"));

        addGoal(GoalBuilder.of(TNT_SULFUR_CUBE)
            .criterion(
                context,
                "pick_up_dropped_tnt",
                PickedUpItemTrigger.TriggerInstance.thrownItemPickedUpByEntity(
                    Optional.empty(),
                    Optional.of(ItemPredicate.Builder.item().of(items, ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE).build()),
                    Optional.of(
                        EntityPredicate.wrap(
                            EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.SULFUR_CUBE).flags(EntityFlagsPredicate.Builder.flags().setIsBaby(false))
                        )
                    )
                )
            )
            .criterion(
                context,
                "give_tnt_directly",
                PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                    Optional.empty(),
                    ItemPredicate.Builder.item().of(items, ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE),
                    Optional.of(
                        EntityPredicate.wrap(
                            EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.SULFUR_CUBE).flags(EntityFlagsPredicate.Builder.flags().setIsBaby(false))
                        )
                    )
                )
            )
            .requirements(AdvancementRequirements.Strategy.OR)
            .name("tnt_sulfur_cube")
            .tags(BingoTags.OVERWORLD, BingoTags.ACTION, BingoTags.RARE_BIOME)
            .icon(context, EntityIcon.ofSpawnEgg(
                EntityTypes.SULFUR_CUBE, BingoUtil.compound(Map.of(
                    "equipment", BingoUtil.compound(Map.of(
                        "body", ItemStackTemplate.CODEC.encodeStart(NbtOps.INSTANCE, new ItemStackTemplate(Items.TNT)).getOrThrow()
                    ))
                ))
            )));
        addGoal(statusEffectsGoal(STATUS_EFFECTS, 7, 9));
        addGoal(tameWolfVariantsGoal(TAME_WOLF_VARIANTS, 3));
        addGoal(GoalBuilder.of(RIDE_STRIDER_IN_OVERWORLD)
            .criterion(context, "ride", StartRidingTrigger.TriggerInstance.playerStartsRiding(
                EntityPredicate.Builder.entity()
                    .vehicle(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.STRIDER))
                    .located(LocationPredicate.Builder.inDimension(Level.OVERWORLD))
            ))
            .name(Component.translatable("bingo.goal.ride_strider_in_overworld", EntityTypes.STRIDER.getDescription()))
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.STRIDER))
            .tags(BingoTags.ACTION, BingoTags.NETHER, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(KILL_WARDEN)
            .criterion(context, "kill", KilledTrigger.TriggerInstance.playerKilledEntity(
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.WARDEN)
            ))
            .name(Component.translatable("bingo.goal.kill_warden", EntityTypes.WARDEN.getDescription()))
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.WARDEN))
            .tags(BingoTags.ACTION, BingoTags.COMBAT, BingoTags.OVERWORLD)
            .reactant("pacifist"));
        addGoal(GoalBuilder.of(CROSSBOW_DIFFERENT_MOBS)
            .sub("count", BingoSub.random(3, 4))
            .criterion(
                context,
                "kill",
                KilledByArrowTrigger.TriggerInstance.crossbowKilled(items, MinMaxBounds.Ints.atLeast(1)),
                subber -> subber.sub("conditions.unique_entity_types.min", "count")
            )
            .name(Component.translatable("bingo.goal.crossbow_different_mobs", 0), subber -> subber.sub("with.0", "count"))
            .tooltip("crossbow_different_mobs")
            .icon(
                context,
                IndicatorIcon.infer(new EntityTypeTagCycleIcon(BingoEntityTypeTags.HOSTILE, 3), Items.CROSSBOW),
                subber -> subber.sub("base.count", "count")
            )
            .tags(BingoTags.ACTION, BingoTags.COMBAT)
            .reactant("pacifist"));
        addGoal(obtainItemGoal(
                FROGLIGHT,
                items,
                new ItemTagCycleIcon(BingoItemTags.FROGLIGHTS),
                ItemPredicate.Builder.item().of(items, BingoItemTags.FROGLIGHTS)
            )
            .name("froglight")
            .tooltip("froglight")
            .tags(BingoTags.NETHER, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .antisynergy("froglight"));

        addGoal(obtainSomeItemsFromTag(POLISHED_BLOCKS, BingoItemTags.POLISHED, "bingo.goal.polished_blocks", 6, 7)
            .tooltip("polished_blocks")
            .antisynergy("polished_blocks"));
    }
}
