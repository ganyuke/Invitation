package io.github.ganyuke.invitation.fabric.permissions;

import io.github.ganyuke.invitation.common.commands.CommandPermissionGate;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.function.Predicate;

public final class FabricCommandPermissions implements CommandPermissionGate {
    @Override
    public Predicate<CommandSourceStack> inviteUse() {
        return PermissionPredicates.require(
                Identifier.fromNamespaceAndPath("invite", "use"),
                true
        );
    }

    @Override
    public Predicate<CommandSourceStack> inviteLog() {
        return PermissionPredicates.require(
                Identifier.fromNamespaceAndPath("invite", "log"),
                PermissionLevel.GAMEMASTERS
        );
    }
}