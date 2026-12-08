package io.github.gaming32.bingo.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class FallThroughBlockTrigger extends SimpleCriterionTrigger<FallThroughBlockTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, BlockPos blockPos) {
        trigger(player, instance -> instance.matches(player.level(), blockPos));
    }

    public record TriggerInstance(
        Optional<Holder<LootItemCondition>> player,
        Optional<LocationPredicate> block
    ) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                LocationPredicate.CODEC.optionalFieldOf("block").forGetter(TriggerInstance::block)
            ).apply(instance, TriggerInstance::new)
        );

        public static Criterion<TriggerInstance> fallThroughBlock(BlockPredicate.Builder block) {
            return BingoTriggers.FALL_THROUGH_BLOCK.get().createCriterion(new TriggerInstance(
                Optional.empty(), Optional.of(LocationPredicate.Builder.location().setBlock(block).build())
            ));
        }

        public boolean matches(ServerLevel level, BlockPos pos) {
            return block.isEmpty() || block.get().matches(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        }
    }
}
