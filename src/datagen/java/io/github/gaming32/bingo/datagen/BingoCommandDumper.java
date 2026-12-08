package io.github.gaming32.bingo.datagen;

import com.mojang.brigadier.CommandDispatcher;
import io.github.gaming32.bingo.BingoCommand;
import net.minecraft.commands.ArgumentUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class BingoCommandDumper implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public BingoCommandDumper(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        final Path result = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("bingo_command.json");
        return registries.thenCompose(provider -> {
            final CommandDispatcher<CommandSourceStack> commandDispatcher = new CommandDispatcher<>();
            BingoCommand.register(commandDispatcher, Commands.createValidationContext(), Commands.CommandSelection.ALL);
            return DataProvider.saveStable(output, ArgumentUtils.serializeNodeToJson(
                commandDispatcher, commandDispatcher.getRoot().getChild("bingo")
            ), result);
        });
    }

    @Override
    public String getName() {
        return "bingo Command";
    }
}
