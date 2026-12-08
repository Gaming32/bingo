package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.DistancePredicate;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

public record DistanceFromSpawnCondition(Optional<DistancePredicate> distance) implements LootItemCondition.ContextUser {
    public static final MapCodec<DistanceFromSpawnCondition> CODEC = DistancePredicate.CODEC
        .optionalFieldOf("distance")
        .xmap(DistanceFromSpawnCondition::new, DistanceFromSpawnCondition::distance);

    @Override
    public MapCodec<DistanceFromSpawnCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        final Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        final Vec3 spawnVec = Vec3.atCenterOf(lootContext.getLevel().getRespawnData().pos());
        return distance.isEmpty() || (origin != null && distance.get().matches(
            origin.x, origin.y, origin.z,
            spawnVec.x, spawnVec.y, spawnVec.z
        ));
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return distance.isPresent() ? Set.of(LootContextParams.ORIGIN) : Set.of();
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        if (distance.isEmpty()) {
            return true;
        }

        return ContextUser.super.constantValue(context);
    }
}
