package io.github.gaming32.bingo.commandswitch;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import io.github.gaming32.bingo.util.BingoUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public sealed interface CommandSwitch<T extends @Nullable Object> permits ArgumentSwitch, ConstantSwitch, RepeatableArgumentSwitch {
    String name();

    void addTo(CommandNode<CommandSourceStack> node);

    T get(CommandContext<CommandSourceStack> context);

    static CommandSwitch<Boolean> storeTrue(String name) {
        return storeConstant(name, true, false);
    }

    static CommandSwitch<Boolean> storeFalse(String name) {
        return storeConstant(name, false, true);
    }

    static <T> CommandSwitch<@Nullable T> storeConstant(String name, T value) {
        return storeConstant(name, value, null);
    }

    static <T extends @Nullable Object> CommandSwitch<T> storeConstant(String name, T value, T fallback) {
        return new ConstantSwitch<>(name, value, fallback);
    }

    static <T> ArgumentSwitchBuilder<T, T> argument(String name, ArgumentType<T> type) {
        return new ArgumentSwitchBuilder<>(name, type);
    }

    static <A, T> ArgumentSwitchBuilder<A, T> specialArgument(String name, ArgumentType<A> type) {
        return new ArgumentSwitchBuilder<>(name, type);
    }

    static <T> ResourceArgumentSwitchBuilder<T> resource(String name, ResourceKey<Registry<T>> registry) {
        return new ResourceArgumentSwitchBuilder<>(name, registry);
    }

    final class ArgumentSwitchBuilder<A, T> {
        private final String name;
        private final ArgumentType<A> type;
        private String argName;
        @Nullable
        private ArgGetter<T> getter;
        @Nullable
        private SuggestionProvider<CommandSourceStack> suggests = null;

        private ArgumentSwitchBuilder(String name, ArgumentType<A> type) {
            this.name = name;
            this.type = type;
            argName = inferArgName(name);
        }

        private static String inferArgName(String name) {
            return StringUtils.defaultIfEmpty(StringUtils.substringAfterLast(name, '-'), name);
        }

        public ArgumentSwitchBuilder<A, T> argName(String argName) {
            this.argName = argName;
            return this;
        }

        public ArgumentSwitchBuilder<A, T> getter(ArgGetter<T> getter) {
            this.getter = getter;
            return this;
        }

        public ArgumentSwitchBuilder<A, T> suggests(SuggestionProvider<CommandSourceStack> suggests) {
            this.suggests = suggests;
            return this;
        }

        public CommandSwitch<T> build(Function<CommandContext<CommandSourceStack>, T> defaultValue) {
            return buildInner(defaultValue);
        }

        public CommandSwitch<T> build(Supplier<T> defaultSupplier) {
            return buildInner(ctx -> defaultSupplier.get());
        }

        public CommandSwitch<T> build(T defaultValue) {
            return buildInner(ctx -> defaultValue);
        }

        public <C> CommandSwitch<C> buildRepeatable(Function<Collection<T>, C> collectionFunction) {
            return new RepeatableArgumentSwitch<>(
                buildInner(context -> null),
                (context, values) -> collectionFunction.apply(values)
            );
        }

        private ArgumentSwitch<A, T> buildInner(Function<CommandContext<CommandSourceStack>, T> defaultValue) {
            return new ArgumentSwitch<>(
                name, argName, type,
                Objects.requireNonNull(getter, "Must specify a getter() for a argument()"),
                defaultValue, suggests
            );
        }
    }

    final class ResourceArgumentSwitchBuilder<T> {
        private final String name;
        private final ResourceKey<Registry<T>> registry;
        private String argName;

        private ResourceArgumentSwitchBuilder(String name, ResourceKey<Registry<T>> registry) {
            this.name = name;
            this.registry = registry;
            argName = ArgumentSwitchBuilder.inferArgName(name);
        }

        public ResourceArgumentSwitchBuilder<T> argName(String argName) {
            this.argName = argName;
            return this;
        }

        public CommandSwitch<Holder.Reference<T>> build(ResourceKey<T> defaultValue) {
            final var registryKey = this.registry;
            return new ArgumentSwitch<>(
                name, argName,
                ResourceArgument.resource(registryKey),
                (context, arg) -> ResourceArgument.getResource(context, arg, registryKey),
                context -> lookup(context, registryKey).getOrThrow(defaultValue),
                null
            );
        }

        public CommandSwitch<HolderSet<T>> buildRepeatable() {
            final var registryKey = this.registry;
            return new RepeatableArgumentSwitch<>(
                new ArgumentSwitch<ResourceOrTagArgument.Result<?>, ResourceOrTagArgument.Result<T>>(
                    name, argName,
                    ResourceOrTagArgument.resourceOrTag(registryKey),
                    (context, arg) -> ResourceOrTagArgument.getResourceOrTag(context, arg, registryKey),
                    context -> null, null
                ),
                (context, values) -> switch (values.size()) {
                    case 0 -> HolderSet.empty();
                    case 1 -> BingoUtil.toHolderSet(values.iterator().next());
                    default -> HolderSet.direct(
                        values.stream()
                            .map(BingoUtil::toHolderSet)
                            .flatMap(HolderSet::stream)
                            .distinct()
                            .toList()
                    );
                }
            );
        }

        private static <T> HolderLookup.RegistryLookup<T> lookup(
            CommandContext<CommandSourceStack> context, ResourceKey<? extends Registry<? extends T>> registryKey
        ) {
            return context.getSource().holderLookups().lookupOrThrow(registryKey);
        }
    }
}
