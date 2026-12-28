package xyz.eclipseisoffline.commonpermissionsapi.api;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.util.TriState;
import xyz.eclipseisoffline.commonpermissionsapi.impl.CommonPermissionPredicate;
import xyz.eclipseisoffline.commonpermissionsapi.impl.CommonPermissionsImpl;

import java.util.function.Predicate;

public interface CommonPermissions {

    static Predicate<CommandSourceStack> safeWrap(Predicate<PermissionSetSupplier> predicate) {
        return CommonPermissionPredicate.wrap(player -> predicate.test(player::permissions), predicate);
    }

    static Predicate<CommandSourceStack> require(CommonPermissionNode node) {
        return CommonPermissionPredicate.wrap(source -> check(source, node), _ -> false);
    }

    static Predicate<CommandSourceStack> require(CommonPermissionNode node, PermissionLevel fallback) {
        return CommonPermissionPredicate.wrap(source -> check(source, node, fallback),
                set -> hasPermissionLevel(set, fallback));
    }

    static Predicate<CommandSourceStack> require(CommonPermissionNode node, boolean defaultValue) {
        return CommonPermissionPredicate.wrap(source -> check(source, node, defaultValue),
                _ -> defaultValue);
    }

    static boolean check(PermissionSetSupplier set, CommonPermissionNode node) {
        return CommonPermissionPredicate.playerFromPermissions(set)
                .map(player -> check(player, node))
                .orElse(false);
    }

    static boolean check(ServerPlayer player, CommonPermissionNode node) {
        return check(player, node, false);
    }

    static boolean check(PermissionSetSupplier set, CommonPermissionNode node, PermissionLevel fallback) {
        return CommonPermissionPredicate.playerFromPermissions(set)
                .map(player -> check(player, node, fallback))
                .orElseGet(() -> hasPermissionLevel(set, fallback));
    }

    static boolean check(ServerPlayer player, CommonPermissionNode node, PermissionLevel fallback) {
        return getPermission(player, node).toBoolean(hasPermissionLevel(player::permissions, fallback));
    }

    static boolean check(PermissionSetSupplier set, CommonPermissionNode node, boolean defaultValue) {
        return CommonPermissionPredicate.playerFromPermissions(set)
                .map(player -> check(player, node, defaultValue))
                .orElse(defaultValue);
    }

    static boolean check(ServerPlayer player, CommonPermissionNode node, boolean defaultValue) {
        return getPermission(player, node).toBoolean(defaultValue);
    }

    static TriState getPermission(ServerPlayer player, CommonPermissionNode node) {
        return getInstance().getPermissionValue(player, node);
    }

    static CommonPermissionNode node(String namespace, String path) {
        return node(Identifier.fromNamespaceAndPath(namespace, path));
    }

    static CommonPermissionNode node(Identifier identifier) {
        return getInstance().createNode(identifier);
    }

    CommonPermissionNode createNode(Identifier identifier);

    TriState getPermissionValue(ServerPlayer player, CommonPermissionNode node);

    private static CommonPermissions getInstance() {
        return CommonPermissionsImpl.getImplementation();
    }

    private static boolean hasPermissionLevel(PermissionSetSupplier set, PermissionLevel level) {
        return set.permissions().hasPermission(new Permission.HasCommandLevel(level));
    }
}
