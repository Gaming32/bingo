package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

public record PillarCondition(int minHeight, Optional<BlockPredicate> block) implements LootItemCondition.ContextUser {
    public static final MapCodec<PillarCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Codec.INT.fieldOf("min_height").forGetter(PillarCondition::minHeight),
            BlockPredicate.CODEC.optionalFieldOf("block").forGetter(PillarCondition::block)
        ).apply(instance, PillarCondition::new)
    );

    @Override
    public MapCodec<PillarCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        final ServerLevel level = lootContext.getLevel();
        Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        if (origin == null) {
            return false;
        }
        final BlockPos.MutableBlockPos pos = BlockPos.containing(origin).mutable();
        final BiPredicate<ServerLevel, BlockPos> predicate = block.isPresent()
            ? block.get()::matches
            : (l, b) -> !l.getBlockState(b).isAir();

        int height = 0;
        while (true) {
            if (!predicate.test(level, pos)) {
                return false;
            }
            height++;
            if (height >= minHeight) {
                return true;
            }
            pos.move(0, 1, 0);
        }
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
