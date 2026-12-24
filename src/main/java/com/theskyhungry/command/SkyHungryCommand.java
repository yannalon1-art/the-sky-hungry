package com.theskyhungry.command;

import com.mojang.brigadier.CommandDispatcher;
import com.theskyhungry.dimension.SkyRealm;
import com.theskyhungry.dimension.SkyRealmTeleporter;
import com.theskyhungry.event.ServerEvents;
import com.theskyhungry.registry.ModEntities;
import com.theskyhungry.event.SkyHungryEventData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
                }))
                .then(Commands.literal("sky").executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        source.sendFailure(Component.literal("Only a player can enter the Sky Realm."));
                        return 0;
                    }
                    ServerLevel sky = source.getServer().getLevel(SkyRealm.DIMENSION);
                    if (sky == null) {
                        source.sendFailure(Component.literal("The Sky Realm dimension is not available."));
                        return 0;
                    }
                    SkyRealmTeleporter.enter(player, sky);
                    source.sendSuccess(() -> Component.literal("You have entered the Sky Realm."), true);
                    return 1;
                }))
                .then(Commands.literal("return").executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        source.sendFailure(Component.literal("Only a player can return from the Sky Realm."));
                        return 0;
                    }
                    SkyRealmTeleporter.returnToOrigin(player, source.getServer());
                    source.sendSuccess(() -> Component.literal("You have returned to your previous location."), true);
                    return 1;
                }))
                .then(Commands.literal("temple").executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        source.sendFailure(Component.literal("Only a player can generate a temple."));
                        return 0;
                    }
                    if (!ServerEvents.generateTempleForTest(player)) {
                        source.sendFailure(Component.literal("A temple can only be generated once in the Overworld."));
                        return 0;
                    }
                    source.sendSuccess(() -> Component.literal("A broken ritual temple has been created nearby."), true);
                    return 1;
                }))
                .then(Commands.literal("devourer").executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    if (!(source.getEntity() instanceof ServerPlayer player)
                            || !ServerEvents.spawnDevourerForTest(player)) {
                        source.sendFailure(Component.literal("The Devourer could not be spawned here."));
                        return 0;
                    }
                    source.sendSuccess(() -> Component.literal("The Devourer is hunting you."), true);
                    return 1;
                })));
    }
}
