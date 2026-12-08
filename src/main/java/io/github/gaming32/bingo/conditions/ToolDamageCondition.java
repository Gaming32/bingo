package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.MapCodec;
import io.github.gaming32.bingo.util.BingoUtil;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

import java.util.Set;

public record ToolDamageCondition(MinMaxBounds.Ints damage) implements LootItemCondition.ContextUser {
    public static final MapCodec<ToolDamageCondition> CODEC = MinMaxBounds.Ints.CODEC
        .fieldOf("damage")
        .xmap(ToolDamageCondition::new, ToolDamageCondition::damage);

    @Override
    public MapCodec<ToolDamageCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        ItemInstance toolInstance = lootContext.getOptional(LootContextParams.TOOL);
        if (toolInstance == null) {
            return false;
        }
        ItemStack tool = BingoUtil.toItemStack(toolInstance);
        return tool.isDamageableItem() && damage.matches(tool.getDamageValue());
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.TOOL);
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        if (damage.max().isPresent() && damage.max().get() < 0) {
            // Damage values are never negative
            return false;
        }

        return ContextUser.super.constantValue(context);
    }
}
