package io.github.ganyuke.invitation.neoforge.permissions;

import io.github.ganyuke.invitation.common.commands.CommandPermissionGate;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

import java.util.function.Predicate;

public final class NeoForgeCommandPermissions implements CommandPermissionGate {
    @Override
    public Predicate<CommandSourceStack> inviteUse() {
        return require(InvitationPermissionNodes.INVITE_USE);
    }

    @Override
    public Predicate<CommandSourceStack> inviteLog() {
        return require(InvitationPermissionNodes.INVITE_LOG);
    }

    private static Predicate<CommandSourceStack> require(PermissionNode<Boolean> node) {
        return source -> {
            if (!source.isPlayer()) return true;

            var player = source.getPlayer();
            return player != null && PermissionAPI.getPermission(player, node);
        };
    }
}