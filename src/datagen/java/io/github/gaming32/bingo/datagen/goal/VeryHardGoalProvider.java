package io.github.gaming32.bingo.datagen.goal;

import com.google.common.collect.ImmutableSortedSet;
import io.github.gaming32.bingo.conditions.HasOnlyBeenDamagedByCondition;
import io.github.gaming32.bingo.data.BingoDifficulties;
import io.github.gaming32.bingo.data.BingoTags;
import io.github.gaming32.bingo.data.goal.BingoGoal;
import io.github.gaming32.bingo.data.icons.CycleIcon;
import io.github.gaming32.bingo.data.icons.EntityIcon;
import io.github.gaming32.bingo.data.icons.InstrumentCycleIcon;
import io.github.gaming32.bingo.data.icons.ItemIcon;
import io.github.gaming32.bingo.data.icons.ItemTagCycleIcon;
import io.github.gaming32.bingo.data.progresstrackers.AchievedRequirementsProgressTracker;
import io.github.gaming32.bingo.data.subs.BingoSub;
import io.github.gaming32.bingo.data.tags.bingo.BingoBlockTags;
import io.github.gaming32.bingo.data.tags.bingo.BingoItemTags;
import io.github.gaming32.bingo.datagen.BingoDataGenUtil;
import io.github.gaming32.bingo.triggers.BeaconEffectTrigger;
import io.github.gaming32.bingo.triggers.CompleteMapTrigger;
import io.github.gaming32.bingo.triggers.DifferentPotionsTrigger;
import io.github.gaming32.bingo.triggers.EntityDieNearPlayerTrigger;
import io.github.gaming32.bingo.triggers.EntityTrigger;
import io.github.gaming32.bingo.triggers.ExperienceChangeTrigger;
import io.github.gaming32.bingo.triggers.ItemPickedUpTrigger;
import io.github.gaming32.bingo.triggers.PartyParrotsTrigger;
import io.github.gaming32.bingo.triggers.PowerConduitTrigger;
import io.github.gaming32.bingo.triggers.ZombifyPigTrigger;
import io.github.gaming32.bingo.util.BingoUtil;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.predicates.DamagePredicate;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.DistancePredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.KilledTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.advancements.triggers.TradeTrigger;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;

import static io.github.gaming32.bingo.datagen.goal.GoalIds.VeryHard.*;

public class VeryHardGoalProvider extends DifficultyGoalProvider {
    public VeryHardGoalProvider(BootstrapContext<BingoGoal> context) {
        super(BingoDifficulties.VERY_HARD, context);
    }

    @Override
    public void addGoals() {
        final var structures = context.lookup(Registries.STRUCTURE);
        final var items = context.lookup(Registries.ITEM);
        final var entityTypes = context.lookup(Registries.ENTITY_TYPE);
        final var instruments = context.lookup(Registries.INSTRUMENT);

        addGoal(obtainSomeItemsFromTag(ORES, ConventionalItemTags.ORES, "bingo.goal.ores", 5, 7)
            .tooltip("ores")
            .tags(BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(DIFFERENT_POTIONS)
            .sub("count", BingoSub.random(12, 15))
            .criterion(
                context,
                "potions",
                DifferentPotionsTrigger.TriggerInstance.differentPotions(1),
                subber -> subber.sub("conditions.min_count", "count")
            )
            .progress("potions")
            .tags(BingoTags.ITEM, BingoTags.NETHER, BingoTags.COMBAT, BingoTags.OVERWORLD)
            .reactant("pacifist")
            .name(
                Component.translatable("bingo.goal.different_potions", 0),
                subber -> subber.sub("with.0", "count")
            )
            .tooltip("different_potions")
            .icon(
                context,
                createPotionsIcon(context, Items.POTION),
                subber -> subber.sub("icons.*.item.count", "count")
            )
        );
        addGoal(obtainAllItemsFromTag(ItemTags.CHEST_ARMOR, "chestplates")
            .tags(BingoTags.NETHER)
            .tooltip("all_somethings.armor")
        );
        addGoal(obtainItemGoal(
            ANY_HEAD,
            items,
            new ItemStackTemplate(Items.ZOMBIE_HEAD),
            ItemPredicate.Builder.item().of(
                items,
                Items.SKELETON_SKULL,
                Items.PLAYER_HEAD,
                Items.ZOMBIE_HEAD,
                Items.CREEPER_HEAD,
                Items.DRAGON_HEAD,
                Items.PIGLIN_HEAD
            ))
            .tags(BingoTags.COMBAT, BingoTags.OVERWORLD)
            .name("any_head")
            .tooltip("any_head"));

        addGoal(obtainAllItemsFromTag(ItemTags.DYES, "dyes")
            .tags(BingoTags.COLOR, BingoTags.OVERWORLD)
            .tooltip(Component.translatable(
                "bingo.sixteen_bang",
                Arrays.stream(DyeColor.values())
                    .map(color -> Component.translatable("color.minecraft." + color.getName()))
                    .toArray(Object[]::new)
            ))
            .antisynergy("every_color")
            .reactant("use_furnace")
        );
        addGoal(GoalBuilder.of(LEVELS)
            .criterion(context, "obtain", ExperienceChangeTrigger.builder().levels(MinMaxBounds.Ints.atLeast(50)).build())
            .tags(BingoTags.STAT)
            .name(Component.translatable("bingo.goal.levels", 50))
            .icon(context, new ItemStackTemplate(Items.EXPERIENCE_BOTTLE, 50))
            .infrequency(2)
            .antisynergy("levels"));
        addGoal(obtainItemGoal(TIPPED_ARROW, items, Items.TIPPED_ARROW, 16, 32)
            .tags(BingoTags.NETHER, BingoTags.OVERWORLD)
            .icon(
                context,
                createPotionsIcon(context, Items.TIPPED_ARROW),
                subber -> subber.sub("icons.*.item.count", "count")
            )
        );
        addGoal(mineralPillarGoal(ALL_MINERAL_BLOCKS, BingoBlockTags.ALL_MINERAL_BLOCKS)
            .name("all_mineral_blocks")
            .tooltip("all_mineral_blocks")
            .tags(BingoTags.OVERWORLD, BingoTags.NETHER)
            .icon(context, new ItemTagCycleIcon(BingoItemTags.ALL_MINERAL_BLOCKS))
        );
        addGoal(GoalBuilder.of(SLEEP_IN_MANSION)
            .criterion(context, "sleep", CriteriaTriggers.SLEPT_IN_BED.createCriterion(
                new PlayerTrigger.TriggerInstance(
                    Optional.of(EntityPredicate.wrap(
                        EntityPredicate.Builder.entity()
                            .located(LocationPredicate.Builder.inStructure(structures.getOrThrow(BuiltinStructures.WOODLAND_MANSION)))
                            .build()
                    ))
                )
            ))
            .tags(BingoTags.ACTION, BingoTags.RARE_BIOME, BingoTags.OVERWORLD)
            .name("sleep_in_mansion")
            .icon(context, Items.BED.brown()));
        addGoal(obtainItemGoal(MYCELIUM, items, Items.MYCELIUM, 10, 32)
            .tags(BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(CORAL_BLOCKS)
            .criterion(context, "obtain", InventoryChangeTrigger.TriggerInstance.hasItems(
                Items.TUBE_CORAL_BLOCK, Items.BRAIN_CORAL_BLOCK, Items.BUBBLE_CORAL_BLOCK,
                Items.FIRE_CORAL_BLOCK, Items.HORN_CORAL_BLOCK
            ))
            .tags(BingoTags.ITEM, BingoTags.RARE_BIOME, BingoTags.OCEAN, BingoTags.OVERWORLD)
            .name("coral_blocks")
            .icon(context, new CycleIcon(
                ItemIcon.ofItem(Items.TUBE_CORAL_BLOCK),
                ItemIcon.ofItem(Items.BRAIN_CORAL_BLOCK),
                ItemIcon.ofItem(Items.BUBBLE_CORAL_BLOCK),
                ItemIcon.ofItem(Items.FIRE_CORAL_BLOCK),
                ItemIcon.ofItem(Items.HORN_CORAL_BLOCK)
            ))
        );
        addGoal(obtainItemGoal(BLUE_ICE, items, Items.BLUE_ICE, 32, 64)
            .tags(BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(FULL_POWER_CONDUIT)
            .criterion(context, "power", PowerConduitTrigger.TriggerInstance.powerConduit(MinMaxBounds.Ints.exactly(6)))
            .tags(BingoTags.BUILD, BingoTags.OCEAN, BingoTags.OVERWORLD)
            .name("full_power_conduit")
            .icon(context, Items.CONDUIT));
        addGoal(GoalBuilder.of(ALL_DIAMOND_CRAFTABLES)
            .criterion(context, "obtain", InventoryChangeTrigger.TriggerInstance.hasItems(
                Items.DIAMOND_BLOCK, Items.DIAMOND_AXE, Items.DIAMOND_BOOTS,
                Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET, Items.DIAMOND_HOE,
                Items.DIAMOND_LEGGINGS, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL,
                Items.DIAMOND_SWORD, Items.ENCHANTING_TABLE, Items.FIREWORK_STAR, Items.JUKEBOX
            ))
            .name("all_diamond_craftables")
            .tooltip("all_diamond_craftables")
            .icon(context, new CycleIcon(
                ItemIcon.ofItem(Items.DIAMOND_BLOCK),
                ItemIcon.ofItem(Items.DIAMOND_AXE),
                ItemIcon.ofItem(Items.DIAMOND_BOOTS),
                ItemIcon.ofItem(Items.DIAMOND_CHESTPLATE),
                ItemIcon.ofItem(Items.DIAMOND_HELMET),
                ItemIcon.ofItem(Items.DIAMOND_HOE),
                ItemIcon.ofItem(Items.DIAMOND_LEGGINGS),
                ItemIcon.ofItem(Items.DIAMOND_PICKAXE),
                ItemIcon.ofItem(Items.DIAMOND_SHOVEL),
                ItemIcon.ofItem(Items.DIAMOND_SWORD),
                ItemIcon.ofItem(Items.ENCHANTING_TABLE),
                ItemIcon.ofItem(Items.FIREWORK_STAR),
                ItemIcon.ofItem(Items.JUKEBOX)
            ))
            .antisynergy("diamond_items")
        );
        addGoal(GoalBuilder.of(SHULKER_IN_OVERWORLD)
            .criterion(context, "kill", KilledTrigger.TriggerInstance.playerKilledEntity(
                EntityPredicate.Builder.entity()
                    .of(entityTypes, EntityTypes.SHULKER)
                    .located(LocationPredicate.Builder.inDimension(Level.OVERWORLD))
            ))
            .tags(BingoTags.ACTION, BingoTags.COMBAT, BingoTags.END, BingoTags.OVERWORLD)
            .name("shulker_in_overworld")
            .icon(context, Items.SHULKER_SHELL)
            .reactant("pacifist"));
        addGoal(obtainItemGoal(DIAMOND_BLOCK, items, Items.DIAMOND_BLOCK, 5, 10)
            .infrequency(2));
        addGoal(GoalBuilder.of(COMPLETE_FULL_SIZE_END_MAP)
            .criterion(context, "complete", CompleteMapTrigger.TriggerInstance.completeMap(
                MinMaxBounds.Ints.atLeast(MapItemSavedData.MAX_SCALE),
                LocationPredicate.Builder.inDimension(Level.END).build()
            ))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.END)
            .name("complete_full_size_end_map")
            .icon(context, Items.FILLED_MAP)
            .antisynergy("complete_map"));
        addGoal(obtainItemGoal(WITHER_ROSE, items, Items.WITHER_ROSE, 32, 64)
            .reactant("pacifist")
            .tags(BingoTags.NETHER, BingoTags.COMBAT));
        addGoal(GoalBuilder.of(PANDA_SLIME_BALL)
            // Currently untested. They have a 1/175,000 or a 1/2,100,000 chance to drop one on a tick.
            .criterion(context, "pickup", ItemPickedUpTrigger.TriggerInstance.pickedUpFrom(
                ItemPredicate.Builder.item().of(items, Items.SLIME_BALL).build(),
                EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.PANDA).build()
            ))
            .tags(BingoTags.ITEM, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .name("panda_slime_ball")
            .icon(context, Items.SLIME_BALL));
        addGoal(obtainItemGoal(NETHERITE_BLOCK, items, Items.NETHERITE_BLOCK, 2, 2)
            .tags(BingoTags.NETHER));
        addGoal(GoalBuilder.of(FULL_NETHERITE_ARMOR_AND_TOOLS)
            .criterion(context, "obtain", InventoryChangeTrigger.TriggerInstance.hasItems(
                Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET,
                Items.NETHERITE_SWORD, Items.NETHERITE_SHOVEL, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE, Items.NETHERITE_HOE
            ))
            .tags(BingoTags.ITEM, BingoTags.NETHER)
            .name("full_netherite_armor_and_tools")
            .icon(context, new CycleIcon(
                ItemIcon.ofItem(Items.NETHERITE_BOOTS),
                ItemIcon.ofItem(Items.NETHERITE_LEGGINGS),
                ItemIcon.ofItem(Items.NETHERITE_CHESTPLATE),
                ItemIcon.ofItem(Items.NETHERITE_HELMET),
                ItemIcon.ofItem(Items.NETHERITE_SWORD),
                ItemIcon.ofItem(Items.NETHERITE_SHOVEL),
                ItemIcon.ofItem(Items.NETHERITE_PICKAXE),
                ItemIcon.ofItem(Items.NETHERITE_AXE),
                ItemIcon.ofItem(Items.NETHERITE_HOE)
            ))
        );
        addGoal(GoalBuilder.of(ZOMBIFY_PIG)
            .criterion(context, "channeling", ZombifyPigTrigger.zombifyPig()
                .direct(true)
                .build()
            )
            .criterion(context, "nearby", ZombifyPigTrigger.zombifyPig()
                .pig(EntityPredicate.Builder.entity()
                    .distance(DistancePredicate.absolute(MinMaxBounds.Doubles.atMost(16)))
                    .build()
                )
                .direct(false)
                .build()
            )
            .requirements(AdvancementRequirements.Strategy.OR)
            .name("zombify_pig")
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD)
            .icon(context, Items.COOKED_PORKCHOP));
        addGoal(obtainItemGoal(TRIDENT, items, Items.TRIDENT)
            .tags(BingoTags.OCEAN, BingoTags.COMBAT, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(PARTY_PARROTS)
            .criterion(context, "party", PartyParrotsTrigger.TriggerInstance.partyParrots())
            .name("party_parrots")
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .icon(context, Items.MUSIC_DISC_CAT));
        addGoal(bedRowGoal(BED_ROW, 16, 16)
            .reactant("use_furnace")
            .antisynergy("every_color")
            .infrequency(2)
            .tags(BingoTags.ACTION)
            .tooltip(Component.translatable(
                "bingo.sixteen_bang",
                Arrays.stream(DyeColor.values())
                    .map(color -> Component.translatable("color.minecraft." + color.getName()))
                    .toArray(Object[]::new)
            ))
        );
        addGoal(GoalBuilder.of(KILL_ENDERMAN_WITH_ENDERMITES)
            .criterion(context, "kill", EntityDieNearPlayerTrigger.builder()
                .entity(BingoDataGenUtil.allOf(
                    LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.ENDERMAN)),
                    HasOnlyBeenDamagedByCondition.builder().entityType(EntityTypes.ENDERMITE)
                ))
                .killingBlow(DamagePredicate.Builder.damageInstance().sourceEntity(EntityPredicate.Builder.entity().of(entityTypes, EntityTypes.ENDERMITE).build()).build())
                .build()
            )
            .name("kill_enderman_with_endermites")
            .tooltip("kill_enderman_with_endermites")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.ENDERMITE))
            .tags(BingoTags.ACTION, BingoTags.COMBAT, BingoTags.END));
        addGoal(GoalBuilder.of(BEACON_REGEN)
            .criterion(context, "effect", BeaconEffectTrigger.TriggerInstance.effectApplied(MobEffects.REGENERATION))
            .tags(BingoTags.ITEM, BingoTags.NETHER, BingoTags.OVERWORLD, BingoTags.COMBAT)
            .name("beacon_regen")
            .icon(context, Blocks.BEACON)
            .reactant("pacifist"));
        addGoal(obtainSomeItemsFromTag(ARMOR_TRIMS, BingoItemTags.TRIM_TEMPLATES, "bingo.goal.armor_trims", 5, 5)
            .antisynergy("armor_trims"));
        addGoal(obtainAllGoatHorns());
        addGoal(obtainAllItemsFromTag(BingoItemTags.CLIMBABLE, "climbables")
            .tags(BingoTags.NETHER, BingoTags.RARE_BIOME, BingoTags.OVERWORLD));
        addGoal(obtainAllItemsFromTag(BingoItemTags.NAUTILUS_ARMOR, "nautilus_armor")
            .tags(BingoTags.OVERWORLD, BingoTags.OCEAN)
            .antisynergy("nautilus_armor"));
        addGoal(statusEffectsGoal(STATUS_EFFECTS, 11, 13));
        addGoal(tameWolfVariantsGoal(TAME_WOLF_VARIANTS, 5));
        addGoal(GoalBuilder.of(MASTER_VILLAGER_TRADE)
            .criterion(context, "trade", CriteriaTriggers.TRADE.createCriterion(new TradeTrigger.TriggerInstance(
                Optional.empty(),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity()
                    .of(entityTypes, EntityTypes.VILLAGER)
                    .nbt(new NbtPredicate(BingoUtil.compound(Map.of(
                        "VillagerData", BingoUtil.compound(Map.of("level", IntTag.valueOf(VillagerData.MAX_VILLAGER_LEVEL)))
                    ))))
                    .build()
                )),
                Optional.empty()
            )))
            .name("master_villager_trade")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.VILLAGER, BingoUtil.compound(Map.of(
                "VillagerData", BingoUtil.compound(Map.of(
                    "profession", StringTag.valueOf(VillagerProfession.LIBRARIAN.identifier().toString()),
                    "level", IntTag.valueOf(VillagerData.MAX_VILLAGER_LEVEL)
                ))
            ))))
            .tags(BingoTags.ACTION, BingoTags.VILLAGE, BingoTags.OVERWORLD));
        addGoal(obtainAllItemsFromTag(BingoItemTags.FROGLIGHTS, "froglights")
            .tooltip("all_froglights")
            .tags(BingoTags.NETHER, BingoTags.OVERWORLD, BingoTags.RARE_BIOME)
            .setAntisynergy("froglight"));
        addGoal(GoalBuilder.of(TORCHFLOWER_AND_PITCHER_PLANT)
            .criterion(context, "obtain", InventoryChangeTrigger.TriggerInstance.hasItems(Items.TORCHFLOWER, Items.PITCHER_PLANT))
            .name(Component.translatable(
                "bingo.goal.torchflower_and_pitcher_plant",
                Blocks.TORCHFLOWER.getName(),
                Blocks.PITCHER_PLANT.getName()
            ))
            .tooltip("torchflower_and_pitcher_plant")
            .icon(context, new CycleIcon(ItemIcon.ofItem(Items.TORCHFLOWER), ItemIcon.ofItem(Items.PITCHER_PLANT)))
            .tags(BingoTags.ITEM, BingoTags.OCEAN, BingoTags.OVERWORLD));
        addGoal(GoalBuilder.of(DUPLICATE_ALLAY)
            .criterion(context, "duplicate", EntityTrigger.TriggerInstance.duplicatedAllay())
            .name("duplicate_allay")
            .tooltip("duplicate_allay")
            .icon(context, EntityIcon.ofSpawnEgg(EntityTypes.ALLAY, 2))
            .tags(BingoTags.ACTION, BingoTags.OVERWORLD));
        addGoal(obtainSomeItemsFromTag(POLISHED_BLOCKS, BingoItemTags.POLISHED, "bingo.goal.polished_blocks", 9, 10)
            .tooltip("polished_blocks")
            .antisynergy("polished_blocks"));
    }

    @SuppressWarnings("deprecation")
    private GoalBuilder obtainAllGoatHorns() {
        final var items = context.lookup(Registries.ITEM);

        // TODO: why doesn't context.listContextElements work here?
        final var sortedInstruments = BingoDataGenUtil.getResourceKeysFromClass(Instruments.class, Registries.INSTRUMENT)
            .stream()
            .map(key -> context.lookup(Registries.INSTRUMENT).getOrThrow(key))
            .collect(ImmutableSortedSet.toImmutableSortedSet(
                Comparator.comparing(e -> e.key().identifier())
            ));

        final GoalBuilder builder = GoalBuilder.of(ALL_GOAT_HORNS);
        for (final var instrument : sortedInstruments) {
            final var location = instrument.key().identifier();
            builder.criterion(
                context,
                "obtain_" + location.getNamespace() + "_" + location.getPath(),
                InventoryChangeTrigger.TriggerInstance.hasItems(
                    ItemPredicate.Builder.item()
                        .of(items, Items.GOAT_HORN)
                        .withComponents(DataComponentMatchers.Builder.components()
                            .exact(DataComponentExactPredicate.builder()
                                .expect(DataComponents.INSTRUMENT, new InstrumentComponent(instrument))
                                .build()
                            )
                            .build()
                        )
                        .build()
                )
            );
        }

        return builder
            .tags(BingoTags.ITEM, BingoTags.OVERWORLD)
            .name("all_goat_horns")
            .tooltip(ComponentUtils.formatList(
                sortedInstruments,
                ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR,
                holder -> Component.translatable(Util.makeDescriptionId("instrument", holder.key().identifier()))
            ))
            .progress(AchievedRequirementsProgressTracker.INSTANCE)
            .icon(context, new InstrumentCycleIcon(Items.GOAT_HORN.builtInRegistryHolder()))
            .antisynergy("goat_horn");
    }
}
