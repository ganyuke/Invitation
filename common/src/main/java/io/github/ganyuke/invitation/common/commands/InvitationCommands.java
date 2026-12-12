package io.github.ganyuke.invitation.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.github.ganyuke.invitation.core.InvitationCore;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class InvitationCommands {
    private static final String LOG_USAGE =
            "/invitelog [recent [page]] OR /invitelog <sent|received> <player> [page]";

    private final Supplier<InvitationCore> core;
    private final Predicate<CommandSourceStack> inviteUse;
    private final Predicate<CommandSourceStack> inviteLog;

    private InvitationCommands(
            Supplier<InvitationCore> core,
            CommandPermissionGate permissions
    ) {
        this.core = core;
        this.inviteUse = permissions.inviteUse();
        this.inviteLog = permissions.inviteLog();
    }

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher,
            Supplier<InvitationCore> core,
            CommandPermissionGate permissions
    ) {
        new InvitationCommands(core, permissions).register(dispatcher);
    }

    private void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("invite")
                .then(argument("player", StringArgument.word())
                        .executes(this::invite)));

        dispatcher.register(literal("uninvite")
                .executes(this::uninvite));

        dispatcher.register(literal("invitelog")
                .executes(this::log)
                .then(literal("recent")
                        .executes(ctx -> log(ctx, "recent"))
                        .then(argument("page", IntegerArgument.integer(1))
                                .executes(ctx -> log(ctx, "recent", page(ctx)))))
                .then(logBranch("sent"))
                .then(logBranch("received")));
    }

    private LiteralArgumentBuilder<CommandSourceStack> logBranch(String action) {
        return literal(action)
                .then(argument("player", StringArgument.word())
                        .suggests(nameSuggestions())
                        .executes(ctx -> log(ctx, action, player(ctx)))
                        .then(argument("page", IntegerArgument.integer(1))
                                .executes(ctx -> log(ctx, action, player(ctx), page(ctx)))));
    }

    private int invite(CommandContext<CommandSourceStack> ctx)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        return requireCore(source, inviteUse).inviteService().handleInvite(
                CommandSources.toAudience(source),
                "invite",
                player(ctx)
        ) ? 1 : 0;
    }

    private int uninvite(CommandContext<CommandSourceStack> ctx)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        return requireCore(source, inviteUse).uninviteService().handleUninvite(
                CommandSources.toAudience(source)
        ) ? 1 : 0;
    }

    private int log(CommandContext<CommandSourceStack> ctx, String... args)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        return requireCore(source, inviteLog).inviteLogService().handleInviteLog(
                CommandSources.toAudience(source),
                LOG_USAGE,
                args
        ) ? 1 : 0;
    }

    private InvitationCore requireCore(
            CommandSourceStack source,
            Predicate<CommandSourceStack> permission
    ) throws CommandSyntaxException {
        var active = core.get();
        if (active == null || !permission.test(source)) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS
                    .dispatcherUnknownCommand().create();
        }
        return active;
    }

    private SuggestionProvider<CommandSourceStack> nameSuggestions() {
        return SuggestionProviders.serverOnly((server, ctx, builder) -> {
            var active = core.get();

            if (active == null || (ctx.getSource().entity() instanceof ServerPlayer player
                    && !inviteLog.test(player.createCommandSourceStack()))) {
                return builder.buildFuture();
            }

            String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);

            for (String name : active.database().getKnownPlayerNames(remaining)) {
                if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                    builder.suggest(name);
                }
            }

            return builder.buildFuture();
        });
    }

    private static String player(CommandContext<CommandSourceStack> ctx) {
        return StringArgument.getString(ctx, "player");
    }

    private static String page(CommandContext<CommandSourceStack> ctx) {
        return String.valueOf(IntegerArgument.getInteger(ctx, "page"));
    }
}