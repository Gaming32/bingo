package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public enum StairwayToHeavenCondition implements LootItemCondition.ContextUser {
    INSTANCE;

    public static final MapCodec<StairwayToHeavenCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<StairwayToHeavenCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        final Entity thisEntity = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        if (thisEntity == null) {
            return false;
        }
        final BlockPos origin = thisEntity.getOnPos();
        if (!(thisEntity.level() instanceof ServerLevel level)) {
            return false;
        }

        final BlockState originState = level.getBlockState(origin);
        if (
            originState.is(BlockTags.STAIRS) &&
                scan(level, origin, originState.getValue(StairBlock.FACING).getOpposite())
        ) {
            return true;
        }

        return scan(level, origin.north(), Direction.NORTH)
            || scan(level, origin.south(), Direction.SOUTH)
            || scan(level, origin.east(), Direction.EAST)
            || scan(level, origin.west(), Direction.WEST);
    }

    private static boolean scan(ServerLevel level, BlockPos startPos, Direction direction) {
        final ServerChunkCache chunkSource = level.getChunkSource();
        final ChunkGenerator generator = chunkSource.getGenerator();
        final RandomState randomState = chunkSource.randomState();

        final Direction stairDirection = direction.getOpposite();
        final BlockPos.MutableBlockPos currentPos = startPos.mutable();
        while (true) {
            final BlockState state = level.getBlockState(currentPos);
            if (
                !state.is(BlockTags.STAIRS) ||
                    state.getValue(StairBlock.FACING) != stairDirection ||
                    state.getValue(StairBlock.HALF) != Half.BOTTOM
            ) {
                return generator.getFirstOccupiedHeight(
                    currentPos.getX(), currentPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, randomState
                ) >= currentPos.getY();
            }
            currentPos.move(direction.getStepX(), -1, direction.getStepZ());
        }
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
