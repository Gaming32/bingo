package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gaming32.bingo.util.BingoUtil;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record PassengersCondition(List<Holder<LootItemCondition>> passengers, boolean requireFull) implements LootItemCondition.ContextUser {
    public static final MapCodec<PassengersCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            LootItemCondition.CODEC.listOf().fieldOf("passengers").forGetter(PassengersCondition::passengers),
            Codec.BOOL.optionalFieldOf("require_full", false).forGetter(PassengersCondition::requireFull)
        ).apply(instance, PassengersCondition::new)
    );

    @Override
    public MapCodec<PassengersCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        final Entity thisEntity = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        final Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        if (thisEntity == null || origin == null || thisEntity.getPassengers().size() < passengers.size()) {
            return false;
        }
        final Set<Entity> toTest = new LinkedHashSet<>(thisEntity.getPassengers());
        topLevel:
        for (final Holder<LootItemCondition> passenger : passengers) {
            final Iterator<Entity> it = toTest.iterator();
            while (it.hasNext()) {
                final Entity testPassenger = it.next();
                final LootParams subParams = new LootParams.Builder(lootContext.getLevel())
                    .withParameter(LootContextParams.ORIGIN, origin)
                    .withParameter(LootContextParams.THIS_ENTITY, testPassenger)
                    .create(LootContextParamSets.ADVANCEMENT_ENTITY);
                final LootContext subContext = new LootContext.Builder(subParams).create(Optional.empty());
                if (passenger.value().test(subContext)) {
                    it.remove();
                    continue topLevel;
                }
            }
            return false;
        }
        return !requireFull || toTest.isEmpty();
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY, LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {
        final ValidationContext passengerContext = BingoUtil.withContextKeySet(context, LootContextParamSets.ADVANCEMENT_ENTITY);
        Validatable.validateHolder(passengerContext, "passengers", passengers);
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        final Boolean contextResult = ContextUser.super.constantValue(context);
        if (contextResult != null) {
            return contextResult;
        }
        final ConstantConditionEvaluationContext passengerContext =
            new ConstantConditionEvaluationContext(context.visitedObjects(), LootContextParamSets.ADVANCEMENT_ENTITY);
        for (final Holder<LootItemCondition> passenger : passengers) {
            final LootItemCondition condition = passenger.value();
            if (!passengerContext.push(condition)) {
                return null;
            }
            final Boolean result = condition.constantValue(passengerContext);
            passengerContext.pop(condition);
            if (result == Boolean.FALSE) {
                // A passenger that can never match means the whole condition can never match
                return false;
            }
        }
        return null;
    }
}
