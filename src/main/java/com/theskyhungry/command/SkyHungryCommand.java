package com.theskyhungry.command;

import com.mojang.brigadier.CommandDispatcher;
import com.theskyhungry.registry.ModEntities;
import com.theskyhungry.event.SkyHungryEventData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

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
                }))
                .then(Commands.literal("observer").executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    ServerLevel level = source.getLevel();
                    Entity observer = ModEntities.OBSERVER.get().create(level);
                    if (observer == null) {
                        source.sendFailure(Component.literal("The Observer could not be created."));
                        return 0;
                    }
                    observer.moveTo(source.getPosition().x, source.getPosition().y, source.getPosition().z,
                            source.getRotation().y, 0.0F);
                    if (!level.addFreshEntity(observer)) {
                        source.sendFailure(Component.literal("The Observer could not be spawned."));
                        return 0;
                    }
                    source.sendSuccess(() -> Component.literal("The Observer is watching."), true);
                    return 1;
                })));
    }
}
