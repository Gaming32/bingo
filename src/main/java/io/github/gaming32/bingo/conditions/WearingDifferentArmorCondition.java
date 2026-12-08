package io.github.gaming32.bingo.conditions;

import com.google.common.collect.Iterables;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gaming32.bingo.data.tags.convention.ConventionItemTags;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public record WearingDifferentArmorCondition(
    MinMaxBounds.Ints equippedArmor,
    MinMaxBounds.Ints differentTypes
) implements LootItemCondition.ContextUser {
    public static final MapCodec<WearingDifferentArmorCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            MinMaxBounds.Ints.CODEC
                .optionalFieldOf("equipped_armor", MinMaxBounds.Ints.ANY)
                .forGetter(WearingDifferentArmorCondition::equippedArmor),
            MinMaxBounds.Ints.CODEC
                .optionalFieldOf("different_types", MinMaxBounds.Ints.ANY)
                .forGetter(WearingDifferentArmorCondition::differentTypes)
        ).apply(instance, WearingDifferentArmorCondition::new)
    );

    @Override
    public MapCodec<WearingDifferentArmorCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        final Entity entity = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof LivingEntity livingEntity)) {
            return false;
        }
        int wearingCount = 0;
        final var models = HashSet.<ResourceKey<EquipmentAsset>>newHashSet(4);
        for (final var slot : EquipmentSlotGroup.ARMOR) {
            final var stack = livingEntity.getItemBySlot(slot);
            if (!stack.is(ConventionItemTags.ARMORS)) continue;
            final var equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable == null) continue;
            equippable.assetId().ifPresent(models::add);
            wearingCount++;
        }
        return equippedArmor.matches(wearingCount) && differentTypes.matches(models.size());
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        final Boolean contextResult = ContextUser.super.constantValue(context);
        if (contextResult != null) {
            return contextResult;
        }

        // The number of different types can be at most the number of armor pieces worn
        final int armorSlots = Iterables.size(EquipmentSlotGroup.ARMOR);
        for (int wearing = 0; wearing <= armorSlots; wearing++) {
            if (!equippedArmor.matches(wearing)) {
                continue;
            }

            for (int types = 0; types <= wearing; types++) {
                if (differentTypes.matches(types)) {
                    return null;
                }
            }
        }
        return false;
    }
}
