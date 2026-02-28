package com.example.clearlag;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClearLagMod implements ModInitializer {
    public static final String MOD_ID = "clearlag";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final int CLEAR_INTERVAL_TICKS = 20 * 60 * 10; // 10 minutes
    private static final int WARNING_TICKS_BEFORE_CLEAR = 20 * 60; // 1 minute

    private int ticksUntilClear = CLEAR_INTERVAL_TICKS;

    @Override
    public void onInitialize() {
        LOGGER.info("ClearLag initialized (Fabric Loader 0.17.2)");

        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register(this::registerCommands);
    }

    private void onServerTick(MinecraftServer server) {
        ticksUntilClear--;

        if (ticksUntilClear == WARNING_TICKS_BEFORE_CLEAR) {
            server.getPlayerManager().broadcast(Text.literal("§e[ClearLag] Nettoyage des entités dans 60 secondes."), false);
        }

        if (ticksUntilClear <= 0) {
            int removed = clearLag(server);
            server.getPlayerManager().broadcast(Text.literal("§a[ClearLag] Nettoyage terminé : " + removed + " entités supprimées."), false);
            ticksUntilClear = CLEAR_INTERVAL_TICKS;
        }
    }

    private void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher,
                                  CommandRegistryAccess registryAccess,
                                  CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("clearlag")
            .requires(source -> source.hasPermissionLevel(2))
            .executes(context -> {
                int removed = clearLag(context.getSource().getServer());
                context.getSource().sendFeedback(() -> Text.literal("§a[ClearLag] Suppression manuelle : " + removed + " entités."), true);
                ticksUntilClear = CLEAR_INTERVAL_TICKS;
                return removed;
            }));
    }

    private int clearLag(MinecraftServer server) {
        int removedCount = 0;

        for (ServerWorld world : server.getWorlds()) {
            for (Entity entity : world.iterateEntities()) {
                if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity) {
                    entity.discard();
                    removedCount++;
                }
            }
        }

        LOGGER.info("ClearLag removed {} entities.", removedCount);
        return removedCount;
    }
}
