package xyz.eclipseisoffline.commonpermissionsapi.impl;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;
import java.util.function.Predicate;

@ApiStatus.Internal
public record CommonPermissionPredicate<S extends PermissionSetSupplier>(Predicate<ServerPlayer> predicate, Predicate<PermissionSetSupplier> fallback) implements Predicate<S> {

    public static CommonPermissionPredicate<CommandSourceStack> wrap(Predicate<ServerPlayer> predicate, Predicate<PermissionSetSupplier> fallback) {
        return new CommonPermissionPredicate<>(predicate, fallback);
    }

    public static Optional<ServerPlayer> playerFromPermissions(PermissionSetSupplier set) {
        return switch (set) {
            case SuggestionContext context when context.entity() instanceof ServerPlayer suggestionPlayer -> Optional.of(suggestionPlayer);
            case ParseContext context -> ParseContextPlayerHolder.common_permissions_api$getPlayer(context);
            case CommandSourceStack stack -> Optional.ofNullable(stack.getPlayer());
            default -> Optional.empty();
        };
    }

    @Override
    public boolean test(PermissionSetSupplier set) {
        return playerFromPermissions(set)
                .map(predicate::test)
                .orElseGet(() -> fallback.test(set));
    }

    @SuppressWarnings("unchecked")
    public <C extends PermissionSetSupplier> CommonPermissionPredicate<C> cast() {
        return (CommonPermissionPredicate<C>) this;
    }

    @Override
    public Predicate<S> and(Predicate<? super S> other) {
        if (other instanceof CommonPermissionPredicate<?>(Predicate<ServerPlayer> otherPredicate, Predicate<PermissionSetSupplier> otherFallback)) {
            return new CommonPermissionPredicate<>(predicate.and(otherPredicate), fallback.and(otherFallback));
        }
        return Predicate.super.and(other);
    }

    @Override
    public Predicate<S> negate() {
        return new CommonPermissionPredicate<>(predicate.negate(), fallback.negate());
    }

    @Override
    public Predicate<S> or(Predicate<? super S> other) {
        if (other instanceof CommonPermissionPredicate<?>(Predicate<ServerPlayer> otherPredicate, Predicate<PermissionSetSupplier> otherFallback)) {
            return new CommonPermissionPredicate<>(predicate.or(otherPredicate), fallback.or(otherFallback));
        }
        return Predicate.super.or(other);
    }
}
