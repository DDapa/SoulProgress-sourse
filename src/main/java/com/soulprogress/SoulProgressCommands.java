package com.soulprogress;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Operator-only commands for administering SoulProgress player progression. */
public final class SoulProgressCommands {
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("soulprogress")
                .requires(source -> source.hasPermission(2));

        root.then(Commands.literal("level")
                .then(Commands.literal("add")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            int before = PlayerProgress.get(target).getInt("level");
                                            PlayerProgress.addLevels(target, amount);
                                            int granted = PlayerProgress.get(target).getInt("level") - before;
                                            if (granted <= 0) {
                                                context.getSource().sendFailure(new TextComponent(
                                                        "Не удалось увеличить уровень: достигнут предел."));
                                                return 0;
                                            }
                                            long points = (long) granted * SoulConfig.POINTS_PER_LEVEL.get();
                                            context.getSource().sendSuccess(new TextComponent(
                                                    "Игроку " + target.getGameProfile().getName()
                                                            + " добавлено уровней SoulProgress: " + granted
                                                            + ". Начислено очков характеристик: " + points + "."),
                                                    true);
                                            return 1;
                                        })))));

        root.then(Commands.literal("xp")
                .then(Commands.literal("add")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            PlayerProgress.addXp(target, amount);
                                            context.getSource().sendSuccess(new TextComponent(
                                                    "Игроку " + target.getGameProfile().getName()
                                                            + " выдано " + amount + " Soul XP."),
                                                    true);
                                            return 1;
                                        })))));
        event.getDispatcher().register(root);
    }
}
