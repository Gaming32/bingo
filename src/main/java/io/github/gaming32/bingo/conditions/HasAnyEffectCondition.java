package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public record HasAnyEffectCondition(LootContext.EntityTarget entityTarget) implements LootItemCondition.ContextUser {
    public static final MapCodec<HasAnyEffectCondition> CODEC = LootContext.EntityTarget.CODEC
        .xmap(HasAnyEffectCondition::new, HasAnyEffectCondition::entityTarget)
        .fieldOf("entity");

    @Override
    public MapCodec<HasAnyEffectCondition> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(entityTarget.contextParam());
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public boolean test(LootContext lootContext) {
        return lootContext.getOptional(entityTarget.contextParam()) instanceof LivingEntity livingEntity
            && !livingEntity.getActiveEffectsMap().isEmpty();
    }
}
