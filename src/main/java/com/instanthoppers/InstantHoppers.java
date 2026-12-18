package com.instanthoppers;

import com.instanthoppers.config.ConfigManager;
import com.instanthoppers.config.ModConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InstantHoppers implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("instant_hoppers");

    @Override
    public void onInitialize() {
        ConfigManager.load();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
        LOGGER.info("Instant Hoppers loaded, mode={}", ConfigManager.get().mode);
    }

    private static void register(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("instanthoppers")
            .requires(s -> s.hasPermissionLevel(2))
            .executes(InstantHoppers::status)
            .then(CommandManager.literal("status").executes(InstantHoppers::status))
            .then(CommandManager.literal("reload").executes(c -> {
                ConfigManager.load();
                return msg(c, "Config reloaded. " + describe());
            }))
            .then(CommandManager.literal("mode")
                .then(CommandManager.literal("instant").executes(c -> setMode(c, ModConfig.Mode.INSTANT, -1)))
                .then(CommandManager.literal("vanilla").executes(c -> setMode(c, ModConfig.Mode.VANILLA, -1)))
                .then(CommandManager.literal("fast")
                    .executes(c -> setMode(c, ModConfig.Mode.FAST, -1))
                    .then(CommandManager.argument("ticks", IntegerArgumentType.integer(0, 8))
                        .executes(c -> setMode(c, ModConfig.Mode.FAST, IntegerArgumentType.getInteger(c, "ticks"))))))
            .then(CommandManager.literal("debug")
                .then(CommandManager.literal("on").executes(c -> setDebug(c, true)))
                .then(CommandManager.literal("off").executes(c -> setDebug(c, false)))));
    }

    private static String describe() {
        ModConfig cfg = ConfigManager.get();
        String cd = switch (cfg.mode) {
            case INSTANT -> "no cooldown (1 transfer/tick per hopper)";
            case FAST -> "cooldown " + cfg.transferCooldown + " ticks";
            case VANILLA -> "vanilla (8 ticks)";
        };
        return "Mode: " + cfg.mode + ", " + cd + ", debug: " + (cfg.debugMode ? "on" : "off");
    }

    private static int msg(CommandContext<ServerCommandSource> c, String text) {
        c.getSource().sendFeedback(() -> Text.literal(text), true);
        return 1;
    }

    private static int status(CommandContext<ServerCommandSource> c) { return msg(c, describe()); }

    private static int setMode(CommandContext<ServerCommandSource> c, ModConfig.Mode mode, int ticks) {
        ModConfig cfg = ConfigManager.get();
        cfg.mode = mode;
        if (ticks >= 0) cfg.transferCooldown = ticks;
        ConfigManager.apply();
        ConfigManager.save();
        return msg(c, describe());
    }

    private static int setDebug(CommandContext<ServerCommandSource> c, boolean on) {
        ConfigManager.get().debugMode = on;
        ConfigManager.apply();
        ConfigManager.save();
        return msg(c, describe());
    }
}
