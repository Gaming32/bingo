package io.github.gaming32.bingo.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.gaming32.bingo.util.BingoUtil;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public record ToolIsEnchantedCondition(boolean nonCurse) implements LootItemCondition.ContextUser {
    public static final MapCodec<ToolIsEnchantedCondition> CODEC = Codec.BOOL
        .optionalFieldOf("non_curse", false)
        .xmap(ToolIsEnchantedCondition::new, ToolIsEnchantedCondition::nonCurse);

    public ToolIsEnchantedCondition() {
        this(false);
    }

    @Override
    public MapCodec<ToolIsEnchantedCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        ItemInstance toolInstance = lootContext.getOptional(LootContextParams.TOOL);
        if (toolInstance == null) {
            return false;
        }
        ItemStack tool = BingoUtil.toItemStack(toolInstance);
        if (!tool.isEnchanted()) {
            return false;
        }
        if (nonCurse && tool.getEnchantments().keySet().stream().anyMatch(e -> e.is(EnchantmentTags.CURSE))) {
            return false;
        }
        return true;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.TOOL);
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
