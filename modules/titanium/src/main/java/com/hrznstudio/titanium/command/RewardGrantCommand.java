/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.command;


import net.minecraft.commands.suggestions.SuggestionProviders;
import com.hrznstudio.titanium.reward.Reward;
import com.hrznstudio.titanium.reward.RewardManager;
import com.hrznstudio.titanium.reward.storage.RewardWorldStorage;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class RewardGrantCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("titanium-rewards-grant")
            .then(Commands.argument("reward", IdentifierArgument.id()).suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggestResource(RewardManager.get().getRewards().values().stream().flatMap(giver -> giver.getRewards().stream()).map(Reward::getIdentifier), builder)))
                        .executes(context -> {
                            execute(context);
                            return 1;
                        })));
    }

    private static void execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Identifier resourceLocation = context.getArgument("reward", Identifier.class);
        for (Reward reward : RewardManager.get().getGiver(context.getSource().getPlayerOrException().getUUID(), context.getSource().getTextName()).getRewards()) {
            if (reward.getIdentifier().equals(resourceLocation)) {
                RewardWorldStorage rewardWorldStorage = RewardWorldStorage.get(context.getSource().getLevel());
                rewardWorldStorage.addFree(resourceLocation);
                rewardWorldStorage.setDirty();
                context.getSource().sendSuccess(() -> Component.translatable("titanium.rewards.granted_success"), true);
                return;
            }
        }
    }
}
