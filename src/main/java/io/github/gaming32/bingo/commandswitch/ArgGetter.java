package io.github.gaming32.bingo.commandswitch;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ArgGetter<T extends @Nullable Object> {
    T get(CommandContext<CommandSourceStack> context, String arg) throws CommandSyntaxException;
}
