package xyz.eclipseisoffline.commonpermissionsapi.impl;

import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/// This is a little cursed: since 26.4, we receive a {@link ParseContext} when evaluating command predicates,
/// which doesn't easily expose a {@link ServerPlayer} to us. We, or rather, the NeoForge implementation,
/// needs a {{@link ServerPlayer}} however to evaluate permission predicates. We could implement an interface on top of
/// {@link ParseContext.Simple}, however other mods (like LuckPerms) write custom implementations of {@link ParseContext}
/// with extra data, because they face the same problems as us. So we keep a weak map of {@link ParseContext} -> {@link ServerPlayer},
/// to hopefully ensure maximum compatibility.
///
/// Also see {@link CommonPermissionPredicate}, {@link xyz.eclipseisoffline.commonpermissionsapi.mixin.CommandBoxMixin},
/// and {@link xyz.eclipseisoffline.commonpermissionsapi.mixin.ParseContextMixin}.
public interface ParseContextPlayerHolder {
    Map<ParseContext, @Nullable ServerPlayer> PLAYERS = new WeakHashMap<>();

    static Optional<ServerPlayer> common_permissions_api$getPlayer(ParseContext context) {
        return Optional.ofNullable(PLAYERS.get(context));
    }

    static void common_permissions_api$setPlayer(ParseContext context, @Nullable ServerPlayer player) {
        PLAYERS.put(context, player);
    }
}
