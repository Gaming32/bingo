package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public record InStructureCondition(TagKey<Structure> structure) implements LootItemCondition.ContextUser {
    public static final MapCodec<InStructureCondition> CODEC = TagKey.hashedCodec(Registries.STRUCTURE)
        .fieldOf("structure")
        .xmap(InStructureCondition::new, InStructureCondition::structure);

    @Override
    public MapCodec<InStructureCondition> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public boolean test(LootContext lootContext) {
        Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        return origin != null && lootContext.getLevel().structureManager().getStructureWithPieceAt(BlockPos.containing(origin), structure) != null;
    }
}
