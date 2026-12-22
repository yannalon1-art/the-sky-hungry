package com.theskyhungry.command;

import com.mojang.brigadier.CommandDispatcher;
import com.theskyhungry.event.SkyHungryEventData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class SkyHungryCommand {
    private SkyHungryCommand() {}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("skyhungry").requires(s -> s.hasPermission(2))
                .then(Commands.literal("start").executes(ctx -> {
                    boolean wasActive = SkyHungryEventData.isActive();
                    SkyHungryEventData.start(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal(wasActive ? "Sky Hunger is already active." : "Sky Hunger started."), true);
                    return wasActive ? 0 : 1;
                }))
                .then(Commands.literal("stop").executes(ctx -> {
                    boolean wasActive = SkyHungryEventData.isActive();
                    SkyHungryEventData.stop(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal(wasActive ? "Sky Hunger stopped." : "Sky Hunger is not active."), true);
                    return wasActive ? 1 : 0;
                })));
    }
}
