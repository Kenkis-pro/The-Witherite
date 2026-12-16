package com.thewitherite.command;

import com.thewitherite.network.ModNetwork;
import com.thewitherite.registry.ModBlocks;
import com.thewitherite.storm.EnhancedStorms;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteDimension;
import com.thewitherite.world.WitheriteWorldData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * {@code /witherite} - difficulty switch and structure locator.
 *
 * <ul>
 *     <li>{@code /witherite difficulty <normal|hard|impossible>}</li>
 *     <li>{@code /witherite locate [storm|forge]}</li>
 *     <li>{@code /witherite status}</li>
 * </ul>
 */
public final class WitheriteCommand {
    private static final int SEARCH_RADIUS = 48;

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("witherite")
                .then(Commands.literal("difficulty")
                        .then(Commands.argument("mode", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("normal");
                                    builder.suggest("hard");
                                    builder.suggest("impossible");
                                    return builder.buildFuture();
                                })
                                .executes(WitheriteCommand::setDifficulty)))
                .then(Commands.literal("locate")
                        .executes(context -> locate(context, "forge"))
                        .then(Commands.argument("structure", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("forge");
                                    builder.suggest("storm");
                                    return builder.buildFuture();
                                })
                                .executes(context -> locate(context, StringArgumentType.getString(context, "structure")))))
                .then(Commands.literal("status").executes(WitheriteCommand::status))
                .then(Commands.literal("dimension").executes(WitheriteCommand::dimension))
                .then(Commands.literal("clear_debris")
                        .requires(source -> source.hasPermission(2))
                        .executes(WitheriteCommand::clearDebris))
                .then(Commands.literal("reverse_storm")
                        .requires(source -> source.hasPermission(2))
                        .executes(WitheriteCommand::reverseStorm))
                .then(Commands.literal("summon")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("mob", StringArgumentType.word())
                                .suggests(WitheriteCommand::suggestMobs)
                                .executes(WitheriteCommand::summon))));
    }

    /** Removes leftover disguised Storm Star Symbionts (e.g. from old saves). */
    private static int clearDebris(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        int removed = 0;
        for (var entity : level.getAllEntities()) {
            if (entity instanceof com.thewitherite.entity.StormStarSymbiontEntity boss
                    && boss.isDisguised()) {
                boss.discard();
                removed++;
            }
        }
        final int count = removed;
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.cleared_debris", count)
                .withStyle(ChatFormatting.GREEN), true);
        return removed;
    }

    /** Spawns an enhanced Reverse Wither Storm at the player (debug / testing). */
    private static int reverseStorm(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        Vec3 pos = context.getSource().getPosition();
        var storm = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM
                .get().create(level);
        if (storm == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.players_only"));
            return 0;
        }
        storm.moveTo(pos.x, pos.y + 6.0D, pos.z, 0.0F, 0.0F);
        storm.makeInvulnerable();
        level.addFreshEntity(storm);
        com.thewitherite.storm.EnhancedStorms.enhanceExisting(level, storm, true);
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.reverse_storm_summoned",
                (int) pos.x, (int) pos.y, (int) pos.z).withStyle(ChatFormatting.DARK_PURPLE), true);
        return 1;
    }

    /** Every mob that can be summoned: all of CWSM's roster plus our boss. */
    private static final String[] SUMMONABLE = {
            "witherite:storm_star",
            "witherstormmod:wither_storm",
            "witherstormmod:wither_storm_segment",
            "witherstormmod:sickened_zombie",
            "witherstormmod:sickened_skeleton",
            "witherstormmod:sickened_spider",
            "witherstormmod:sickened_creeper",
            "witherstormmod:sickened_villager",
            "witherstormmod:sickened_phantom",
            "witherstormmod:sickened_chicken",
            "witherstormmod:sickened_parrot",
            "witherstormmod:sickened_wolf",
            "witherstormmod:sickened_cat",
            "witherstormmod:sickened_cow",
            "witherstormmod:sickened_pig",
            "witherstormmod:sickened_mushroom_cow",
            "witherstormmod:sickened_bee",
            "witherstormmod:sickened_pillager",
            "witherstormmod:sickened_vindicator",
            "witherstormmod:sickened_iron_golem",
            "witherstormmod:sickened_snow_golem",
            "witherstormmod:tainted_slime",
            "witherstormmod:withered_symbiont",
            "minecraft:wither",
            "minecraft:wither_skeleton"
    };

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestMobs(
            CommandContext<CommandSourceStack> context, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        for (String id : SUMMONABLE) {
            if (id.contains(remaining)) {
                builder.suggest(id);
            }
        }
        return builder.buildFuture();
    }

    private static int summon(CommandContext<CommandSourceStack> context) {
        String id = StringArgumentType.getString(context, "mob");
        if (!net.minecraft.resources.ResourceLocation.isValidResourceLocation(id)) {
            id = "witherite:" + id;
        }
        var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
                .getValue(new net.minecraft.resources.ResourceLocation(id));
        if (type == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.summon_unknown", id));
            return 0;
        }
        ServerLevel level = context.getSource().getLevel();
        Vec3 eye = context.getSource().getPosition();
        ServerPlayer player = context.getSource().getPlayer();
        double x;
        double y;
        double z;
        float yaw = 0.0F;
        if (player != null) {
            Vec3 look = player.getLookAngle();
            x = eye.x + look.x * 4.0D;
            y = eye.y + look.y * 4.0D;
            z = eye.z + look.z * 4.0D;
            yaw = player.getYRot();
        } else {
            x = eye.x + 4.0D;
            y = eye.y;
            z = eye.z;
        }
        final int fx = (int) Math.floor(x);
        final int fy = (int) Math.floor(y);
        final int fz = (int) Math.floor(z);
        var entity = type.create(level);
        if (entity == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.summon_unknown", id));
            return 0;
        }
        entity.moveTo(x, y, z, yaw, 0.0F);
        level.addFreshEntity(entity);
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.summon_done",
                        Component.translatable(type.getDescriptionId()), fx, fy, fz)
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return 1;
    }

    private static int setDifficulty(CommandContext<CommandSourceStack> context) {
        String mode = StringArgumentType.getString(context, "mode").toLowerCase();
        WitheriteDifficulty difficulty = switch (mode) {
            case "normal" -> WitheriteDifficulty.NORMAL;
            case "hard" -> WitheriteDifficulty.HARD;
            case "impossible" -> WitheriteDifficulty.IMPOSSIBLE;
            default -> null;
        };
        if (difficulty == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.difficulty_unknown", mode));
            return 0;
        }
        ServerLevel level = context.getSource().getLevel();
        WitheriteWorldData.setDifficulty(level, difficulty);
        WitheriteWorldData.setHardStartTime(level, level.getGameTime());
        ModNetwork.broadcastDifficulty(level.getServer(), difficulty);
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.difficulty_set",
                difficulty.displayName()).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        WitheriteDifficulty difficulty = WitheriteWorldData.difficulty(level);
        boolean storm = EnhancedStorms.anyEnhancedStorm(level);
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.status",
                        difficulty.displayName(),
                        Component.translatable(storm ? "message.witherite.status.storm"
                                : "message.witherite.status.no_storm"))
                .withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    private static int dimension(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.players_only"));
            return 0;
        }
        if (!WitheriteDimension.enter(player)) {
            context.getSource().sendFailure(Component.translatable("message.witherite.dimension_unavailable"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.dimension_enter")
                .withStyle(ChatFormatting.DARK_PURPLE), false);
        return 1;
    }

    private static int locate(CommandContext<CommandSourceStack> context, String structure) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.players_only"));
            return 0;
        }
        ServerLevel level = (ServerLevel) player.level();
        if ("storm".equals(structure)) {
            Vec3 pos = EnhancedStorms.nearestStormPosition(level);
            if (pos == null) {
                context.getSource().sendFailure(Component.translatable("message.witherite.no_storm"));
                return 0;
            }
            context.getSource().sendSuccess(() -> Component.translatable("message.witherite.located_storm",
                    (int) pos.x, (int) pos.y, (int) pos.z).withStyle(ChatFormatting.DARK_RED), false);
            return 1;
        }

        BlockPos origin = player.blockPosition();
        BlockPos found = nearestForge(level, origin);
        if (found == null) {
            context.getSource().sendFailure(Component.translatable("message.witherite.no_structure", SEARCH_RADIUS));
            return 0;
        }
        Direction direction = Direction.getNearest(found.getX() - origin.getX(), found.getY() - origin.getY(),
                found.getZ() - origin.getZ());
        context.getSource().sendSuccess(() -> Component.translatable("message.witherite.located_structure",
                        found.getX(), found.getY(), found.getZ(),
                        Component.translatable("message.witherite.direction." + direction.getName()))
                .withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    /** Walks the loaded columns around the player and returns the closest storm forge. */
    private static BlockPos nearestForge(ServerLevel level, BlockPos origin) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx += 2) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz += 2) {
                BlockPos column = origin.offset(dx, 0, dz);
                if (!level.isLoaded(column)) {
                    continue;
                }
                for (int dy = -24; dy <= 24; dy += 1) {
                    BlockPos pos = column.offset(0, dy, 0);
                    if (!level.getBlockState(pos).is(ModBlocks.STORM_FORGE.get())) {
                        continue;
                    }
                    double distance = pos.distSqr(origin);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }
}
