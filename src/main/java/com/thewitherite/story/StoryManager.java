package com.thewitherite.story;

import com.mojang.logging.LogUtils;
import com.thewitherite.block.GladosCoreBlock;
import com.thewitherite.entity.StormStarSymbiontEntity;
import com.thewitherite.network.ModNetwork;
import com.thewitherite.registry.ModBlocks;
import com.thewitherite.registry.ModEntities;
import com.thewitherite.registry.ModItems;
import com.thewitherite.storm.EnhancedStorms;
import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.world.ChristmasMode;
import com.thewitherite.world.WitheriteDimension;
import com.thewitherite.world.WitheriteWorldData;
import com.thewitherite.world.WorldMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.Locale;

/**
 * Server-side controller for Story Mode.
 *
 * <p>The story is stored in {@link WitheriteWorldData} and follows the
 * {@link StoryStage} order:</p>
 *
 * <pre>
 * NOT_STARTED -&gt; CUTSCENE -&gt; ARSENAL -&gt; ENTER_DIMENSION -&gt; DEFEAT_SYMBIONT
 *   -&gt; CRAFT_REVERSE -&gt; SUMMON_REVERSE -&gt; ACTIVATE_GLADOS -&gt; FAREWELL -&gt; COMPLETED
 * </pre>
 *
 * <p>Cutscenes freeze the story owner in place until the client reports that
 * the cinematic finished. The opening cutscene is completely automatic; the
 * player only regains control when Chell decides to return.</p>
 */
public final class StoryManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final int CUTSCENE_OPENING = 1;
    public static final int CUTSCENE_CASCADE = 2;
    public static final int CUTSCENE_FAREWELL = 3;

    /** Persistent tag marking the forced story boss so other Storm Stars do not count. */
    public static final String TAG_STORY_BOSS = "WitheriteStoryBoss";
    /** Persistent tag on the mobs spawned by the cascade resonance. */
    public static final String TAG_CASCADE = "WitheriteCascadeMob";

    private static final String[] CASCADE_MOBS = {
            "witherstormmod:sickened_zombie",
            "witherstormmod:sickened_skeleton",
            "witherstormmod:sickened_spider",
            "witherstormmod:sickened_creeper",
            "witherstormmod:sickened_phantom",
            "witherstormmod:sickened_villager"
    };

    public StoryManager() {
    }

    // ------------------------------------------------------------------
    // Entry points from the network packet and the GLaDOS core block
    // ------------------------------------------------------------------

    /**
     * Handles a client story action.
     *
     * <ul>
     *     <li>{@code start} - starts Story Mode if it has not been started;</li>
     *     <li>{@code cutscene_done} - value is the cutscene id that finished;</li>
     *     <li>{@code advance}/{@code restart} - operator debug helpers.</li>
     * </ul>
     */
    public static void handleAction(ServerPlayer player, String action, int value) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.story(server);
        String key = action == null ? "" : action.toLowerCase(Locale.ROOT);
        switch (key) {
            case "start" -> startStory(player, server, data);
            case "cutscene_done" -> completeCutscene(player, server, data, value);
            case "skin" -> {
                data.setStorySkin(value);
                ModNetwork.sendStory(player);
            }
            case "world_mode" -> applyWorldMode(player, server, data, value);
            case "advance" -> {
                if (player.hasPermissions(2)) {
                    forceAdvance(server, data);
                }
            }
            case "restart" -> {
                if (player.hasPermissions(2)) {
                    restart(server, data);
                }
            }
            default -> {
            }
        }
    }

    private static void applyWorldMode(ServerPlayer player, MinecraftServer server, WitheriteWorldData data, int value) {
        if (!WitheriteConfig.enableWorldModes()) {
            return;
        }
        WorldMode mode = WorldMode.byOrdinal(value);
        boolean freshWorld = !data.isStoryActive() && data.getWorldMode() == WorldMode.STANDARD
                && !data.isStudyBuilt();
        if (!freshWorld && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("message.witherite.mode.not_allowed")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        data.setWorldMode(mode);
        if (mode == WorldMode.CHRISTMAS && WitheriteConfig.christmasSnowInWorldModes()) {
            WitheriteWorldData.setChristmasMode(server, ChristmasMode.ON);
            ModNetwork.broadcastChristmas(server);
        } else if (mode == WorldMode.STUDY && WitheriteConfig.enableStudyMode()) {
            StudyManager.ensureBuilt(server, player);
        } else if (mode == WorldMode.STORY && !data.isStoryActive() && WitheriteConfig.autoStartStory()) {
            startStory(player, server, data);
        }
        ModNetwork.broadcastStory(server);
        player.displayClientMessage(Component.translatable("message.witherite.mode.set", mode.displayName())
                .withStyle(ChatFormatting.AQUA), false);
    }

    /** Called when a player interacts with a GLaDOS core block. */
    public static void useGladosCore(ServerPlayer player, BlockPos pos) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (!data.isStoryActive()) {
            player.displayClientMessage(Component.translatable("message.witherite.glados.dormant")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!isOwner(data, player)) {
            player.displayClientMessage(Component.translatable("message.witherite.story.not_owner")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
        if (stage == StoryStage.COMPLETED) {
            player.displayClientMessage(Component.translatable("message.witherite.glados.free")
                    .withStyle(ChatFormatting.GOLD), true);
            return;
        }

        // The cracked core has to be held together with the four gels before it can wake.
        boolean justStabilized = false;
        if (!data.isGladosSaved()) {
            if (!stabilizeGlados(server, player, data, pos)) {
                player.displayClientMessage(Component.translatable("message.witherite.glados.needs_gels")
                        .withStyle(ChatFormatting.GRAY), true);
                return;
            }
            justStabilized = true;
            broadcast(server, "message.witherite.glados.stabilized", ChatFormatting.AQUA);
            ModNetwork.broadcastStory(server);
        }

        if (stage != StoryStage.ACTIVATE_GLADOS && stage != StoryStage.FAREWELL) {
            // A Reverse Wither Storm can already be out in the world (for example when the
            // earlier objectives were skipped in creative or released from a soul). Releasing
            // the storm is the real trigger for GLaDOS waking up, so do not ask for it again.
            if (anyReverseStorm(server)) {
                completeCutsceneStage(server, data, StoryStage.ACTIVATE_GLADOS);
                stage = StoryStage.ACTIVATE_GLADOS;
            } else {
                syncGladosCore(server, data);
                if (!justStabilized) {
                    player.displayClientMessage(Component.translatable("message.witherite.glados.locked")
                            .withStyle(ChatFormatting.GRAY), true);
                }
                return;
            }
        }

        if (stage != StoryStage.ACTIVATE_GLADOS) {
            // The core is already awake and the farewell has been triggered once.
            syncGladosCore(server, data);
            player.displayClientMessage(Component.translatable("message.witherite.glados.free")
                    .withStyle(ChatFormatting.GOLD), true);
            return;
        }

        // GLaDOS boots up: move the player to the broken wheat field for the farewell.
        ServerLevel overworld = server.overworld();
        BlockPos wheat = data.getStoryWheat();
        if (wheat.equals(BlockPos.ZERO)) {
            wheat = player.blockPosition();
        }
        double wx = wheat.getX() + 0.5D;
        double wy = wheat.getY();
        double wz = wheat.getZ() + 2.5D;
        float yaw = 180.0F;
        float pitch = 0.0F;

        data.setStoryStage(StoryStage.FAREWELL.ordinal());
        data.setStoryCutscene(CUTSCENE_FAREWELL);
        data.setFreezePoint(overworld.dimension(), wx, wy, wz, yaw, pitch);
        player.teleportTo(overworld, wx, wy, wz, yaw, pitch);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;

        overworld.playSound(null, wheat, SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1.0F, 1.15F);
        overworld.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, wx, wy + 1.0D, wz - 2.0D,
                80, 1.4D, 1.2D, 1.4D, 0.15D);
        overworld.sendParticles(ParticleTypes.END_ROD, wx, wy + 1.5D, wz - 2.0D,
                50, 1.8D, 1.6D, 1.8D, 0.05D);
        syncGladosCore(server, data);
        ModNetwork.broadcastStory(server);
    }

    /** Called by {@link EnhancedStorms} whenever a Reverse Wither Storm appears in a level. */
    public static void onReverseStormReleased(ServerLevel level) {
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (!data.isStoryActive()) {
            return;
        }
        StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
        if (stage.ordinal() > StoryStage.CUTSCENE.ordinal()
                && stage.ordinal() < StoryStage.ACTIVATE_GLADOS.ordinal()) {
            completeCutsceneStage(server, data, StoryStage.ACTIVATE_GLADOS);
        }
    }

    /** True when the story has progressed far enough for GLaDOS to be awake. */
    public static boolean isGladosAwake(WitheriteWorldData data) {
        if (!data.isStoryActive() || !data.isGladosSaved()) {
            return false;
        }
        return StoryStage.byOrdinal(data.getStoryStage()).ordinal() >= StoryStage.ACTIVATE_GLADOS.ordinal();
    }

    /** Keeps the placed GLaDOS core block in its sleeping or awake visual state. */
    private static void syncGladosCore(MinecraftServer server, WitheriteWorldData data) {
        BlockPos pos = data.getStoryGlados();
        if (pos.equals(BlockPos.ZERO)) {
            return;
        }
        ServerLevel overworld = server.overworld();
        BlockState state = overworld.getBlockState(pos);
        if (!(state.getBlock() instanceof GladosCoreBlock)) {
            return;
        }
        boolean awake = isGladosAwake(data);
        if (state.getValue(GladosCoreBlock.AWAKE) != awake) {
            overworld.setBlock(pos, state.setValue(GladosCoreBlock.AWAKE, awake), Block.UPDATE_ALL);
        }
    }

    // ------------------------------------------------------------------
    // Story lifecycle
    // ------------------------------------------------------------------

    private static void startStory(ServerPlayer player, MinecraftServer server, WitheriteWorldData data) {
        if (data.isStoryActive() && data.getStoryStage() != StoryStage.NOT_STARTED.ordinal()) {
            player.displayClientMessage(Component.translatable("message.witherite.story.already_active")
                    .withStyle(ChatFormatting.GOLD), true);
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(Level.OVERWORLD)) {
            player.displayClientMessage(Component.translatable("message.witherite.story.overworld_only")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        StoryBuilder.Layout layout;
        if (data.isStoryBuilt() && !data.getStoryAperture().equals(BlockPos.ZERO)) {
            layout = new StoryBuilder.Layout(data.getStoryAperture(), data.getStoryLab(),
                    data.getStoryGlados(), data.getStoryWheat());
        } else {
            BlockPos origin = player.blockPosition();
            layout = StoryBuilder.build(level, origin);
        data.setStoryBuilt(true);
            data.setStoryOrigin(origin);
            data.setStoryAperture(layout.aperture());
            data.setStoryLab(layout.lab());
            data.setStoryGlados(layout.glados());
            data.setStoryWheat(layout.wheat());
        }

        data.setStoryActive(true);
        data.setStoryOwner(player.getUUID());
        data.setStoryStartTime(level.getGameTime());
        changeStage(server, data, StoryStage.CUTSCENE);
        data.setStoryCutscene(CUTSCENE_OPENING);
        unlockLore(server, data, player, LoreEntry.APERTURE_1947);
        unlockLore(server, data, player, LoreEntry.CAVE_JOHNSON);

        // Chell wakes up with nothing but the clothes on her back.
        player.getInventory().clearContent();
        player.setHealth(player.getMaxHealth());
        player.clearFire();
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5.0F);

        BlockPos aperture = layout.aperture();
        double x = aperture.getX() + 0.5D;
        double y = aperture.getY();
        double z = aperture.getZ() + 0.5D;
        float yaw = 90.0F;
        float pitch = 0.0F;

        data.setFreezePoint(level.dimension(), x, y, z, yaw, pitch);
        player.teleportTo(level, x, y, z, yaw, pitch);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        player.setRespawnPosition(level.dimension(), aperture, yaw, true, false);

        level.playSound(null, aperture, SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1.0F, 0.7F);
        level.sendParticles(ParticleTypes.PORTAL, x, y + 1.0D, z, 60, 1.2D, 1.0D, 1.2D, 0.05D);
        broadcast(server, "message.witherite.story.started", ChatFormatting.LIGHT_PURPLE);
        syncGladosCore(server, data);
        ModNetwork.broadcastStory(server);
    }

    private static void completeCutscene(ServerPlayer player, MinecraftServer server, WitheriteWorldData data, int id) {
        if (!data.isStoryActive() || id <= 0 || data.getStoryCutscene() != id) {
            return;
        }
        if (data.getStoryOwner() != null && !data.getStoryOwner().equals(player.getUUID())) {
            return;
        }
        data.setStoryCutscene(0);
        data.clearFreeze();

        if (id == CUTSCENE_OPENING) {
            changeStage(server, data, StoryStage.PORTAL_TRIALS);
            grantPortalGun(player);
            broadcast(server, "message.witherite.story.objective.portal_trials", ChatFormatting.AQUA);
            unlockLore(server, data, player, LoreEntry.HANDHELD_PORTAL_DEVICE);
        } else if (id == CUTSCENE_CASCADE) {
            changeStage(server, data, StoryStage.DEFEAT_SYMBIONT);
            ServerLevel dim = WitheriteDimension.level(server);
            if (dim != null) {
                if (player.level() instanceof ServerLevel playerLevel && playerLevel.dimension().equals(WitheriteDimension.KEY)) {
                    triggerCascadeResonance(playerLevel, player);
                    spawnStoryBoss(playerLevel, player);
                } else {
                    triggerCascadeResonance(dim, player);
                    spawnStoryBoss(dim, player);
                }
            }
            broadcast(server, "message.witherite.story.objective.defeat_symbiont", ChatFormatting.AQUA);
            broadcast(server, "message.witherite.story.cascade_done", ChatFormatting.LIGHT_PURPLE);
        } else if (id == CUTSCENE_FAREWELL) {
            changeStage(server, data, StoryStage.EPILOGUE);
            broadcast(server, "message.witherite.story.objective.epilogue", ChatFormatting.AQUA);
            unlockLore(server, data, player, LoreEntry.WHEAT_FIELD);
            ServerLevel overworld = server.overworld();
            BlockPos wheat = data.getStoryWheat();
            if (wheat.equals(BlockPos.ZERO)) {
                wheat = player.blockPosition();
            }
            overworld.sendParticles(ParticleTypes.HAPPY_VILLAGER, wheat.getX() + 0.5D, wheat.getY() + 1.0D,
                    wheat.getZ() + 0.5D, 120, 6.0D, 1.5D, 6.0D, 0.1D);
            overworld.playSound(null, wheat, SoundEvents.BELL_RESONATE, SoundSource.MASTER, 1.2F, 1.0F);
        }
        syncGladosCore(server, data);
        ModNetwork.broadcastStory(server);
    }

    /** Moves the story to a new stage and restarts the radio line queue for it. */
    private static void changeStage(MinecraftServer server, WitheriteWorldData data, StoryStage stage) {
        data.setStoryStage(stage.ordinal());
        data.setRadioProgress(-1, 0);
        if (server != null) {
            ModNetwork.broadcastStory(server);
        }
    }

    private static void finishEpilogue(MinecraftServer server, WitheriteWorldData data, ServerPlayer player) {
        if (StoryStage.byOrdinal(data.getStoryStage()) != StoryStage.EPILOGUE) {
            return;
        }
        changeStage(server, data, StoryStage.COMPLETED);
        broadcast(server, "message.witherite.story.completed", ChatFormatting.GOLD);
        unlockLore(server, data, player, LoreEntry.GLADOS);
        unlockLore(server, data, player, LoreEntry.POTATOS);
        unlockLore(server, data, player, LoreEntry.COMPANION_CUBE);
        if (player != null) {
            player.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.MASTER, 1.0F, 1.0F);
        }
    }

    /** Gives the story owner a portal gun (once): the first test of Story Mode. */
    private static void grantPortalGun(ServerPlayer player) {
        if (hasItem(player, ModItems.PORTAL_GUN.get())) {
            return;
        }
        ItemStack gun = new ItemStack(ModItems.PORTAL_GUN.get());
        if (!player.getInventory().add(gun)) {
            player.drop(gun, false);
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable("message.witherite.story.portal_gun_given")
                .withStyle(ChatFormatting.AQUA), false);
    }

    private static boolean hasLinkedPortalGun(Player player) {
        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items) {
            if (isLinkedPortalGun(stack)) {
                return true;
            }
        }
        for (ItemStack stack : inventory.offhand) {
            if (isLinkedPortalGun(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLinkedPortalGun(ItemStack stack) {
        return stack.is(ModItems.PORTAL_GUN.get())
                && stack.getTag() != null
                && stack.getTag().getBoolean(com.thewitherite.item.PortalGunItem.TAG_HAS_A)
                && stack.getTag().getBoolean(com.thewitherite.item.PortalGunItem.TAG_HAS_B);
    }

    public static void unlockLore(MinecraftServer server, WitheriteWorldData data, ServerPlayer player, LoreEntry entry) {
        if (entry == null || (data.getLoreMask() & entry.bit()) != 0) {
            return;
        }
        data.unlockLore(entry.ordinal());
        if (player != null && WitheriteConfig.enableLoreCodex() && WitheriteConfig.loreCodexHints()) {
            player.displayClientMessage(Component.translatable("message.witherite.lore.unlocked",
                            Component.translatable(entry.titleKey())).withStyle(ChatFormatting.LIGHT_PURPLE), false);
            player.playNotifySound(SoundEvents.UI_TOAST_IN, SoundSource.MASTER, 0.55F, 1.45F);
        }
        if (server != null) {
            ModNetwork.broadcastStory(server);
        }
    }

    /** Story radio: one GLaDOS line per configured interval. */
    private static void tickRadio(MinecraftServer server, WitheriteWorldData data, ServerPlayer owner) {
        if (!WitheriteConfig.enableStoryDialogue()) {
            return;
        }
        StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
        if (stage == StoryStage.NOT_STARTED || stage == StoryStage.COMPLETED
                || stage == StoryStage.CUTSCENE || stage == StoryStage.FAREWELL) {
            return;
        }
        java.util.List<String> lines = StoryRadio.lines(stage);
        if (lines.isEmpty()) {
            return;
        }
        int stageOrdinal = stage.ordinal();
        int line = data.getRadioStage() == stageOrdinal ? data.getRadioLine() : 0;
        if (line >= lines.size()) {
            if (stage == StoryStage.EPILOGUE) {
                finishEpilogue(server, data, owner);
            }
            return;
        }
        if (owner != null) {
            ModNetwork.sendSubtitle(owner, lines.get(line), WitheriteConfig.storyRadioInterval() + 25, 0);
        }
        data.setRadioProgress(stageOrdinal, line + 1);
    }

    /** Operator command helper: forces the story to the next stage. */
    public static void forceAdvance(MinecraftServer server, WitheriteWorldData data) {
        if (!data.isStoryActive()) {
            return;
        }
        StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
        if (stage == StoryStage.COMPLETED) {
            return;
        }
        StoryStage next = stage.next();
        data.setStoryCutscene(0);
        data.clearFreeze();
        changeStage(server, data, next);
        announceStage(server, next);
        syncGladosCore(server, data);
        ModNetwork.broadcastStory(server);
    }

    /** Operator command helper: resets Story Mode so it can be started again. */
    public static void restart(MinecraftServer server, WitheriteWorldData data) {
        data.setStoryActive(false);
        data.setStoryStage(StoryStage.NOT_STARTED.ordinal());
        data.setStoryCutscene(0);
        data.clearFreeze();
        data.setStoryOwner(null);
        data.setStoryStartTime(0L);
        data.setStoryBuilt(false);
        data.setGladosSaved(false);
        syncGladosCore(server, data);
        data.setStoryOrigin(BlockPos.ZERO);
        data.setStoryAperture(BlockPos.ZERO);
        data.setStoryLab(BlockPos.ZERO);
        data.setStoryGlados(BlockPos.ZERO);
        data.setStoryWheat(BlockPos.ZERO);
        data.setRadioProgress(-1, 0);
        ModNetwork.broadcastStory(server);
    }

    private static void completeCutsceneStage(MinecraftServer server, WitheriteWorldData data, StoryStage stage) {
        changeStage(server, data, stage);
        announceStage(server, stage);
        syncGladosCore(server, data);
        ModNetwork.broadcastStory(server);
    }

    private static void announceStage(MinecraftServer server, StoryStage stage) {
        String key = objectiveKey(stage);
        if (key != null) {
            broadcast(server, key, stage == StoryStage.COMPLETED ? ChatFormatting.GOLD : ChatFormatting.AQUA);
        }
    }

    public static String objectiveKey(StoryStage stage) {
        return switch (stage) {
            case NOT_STARTED -> null;
            case CUTSCENE -> "message.witherite.story.objective.cutscene";
            case PORTAL_TRIALS -> "message.witherite.story.objective.portal_trials";
            case ARSENAL -> "message.witherite.story.objective.arsenal";
            case ENTER_DIMENSION -> "message.witherite.story.objective.enter_dimension";
            case DEFEAT_SYMBIONT -> "message.witherite.story.objective.defeat_symbiont";
            case CRAFT_REVERSE -> "message.witherite.story.objective.craft_reverse";
            case SUMMON_REVERSE -> "message.witherite.story.objective.summon_reverse";
            case ACTIVATE_GLADOS -> "message.witherite.story.objective.activate_glados";
            case FAREWELL -> "message.witherite.story.objective.farewell";
            case EPILOGUE -> "message.witherite.story.objective.epilogue";
            case COMPLETED -> "message.witherite.story.completed";
        };
    }

    // ------------------------------------------------------------------
    // Cascade resonance and the forced boss
    // ------------------------------------------------------------------

    private static void beginCascade(ServerPlayer player, MinecraftServer server, WitheriteWorldData data) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        data.setFreezePoint(level.dimension(), x, y, z, yaw, pitch);
        data.setStoryCutscene(CUTSCENE_CASCADE);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.AMBIENT, 1.0F, 0.55F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 1.0D, z, 120, 2.4D, 1.4D, 2.4D, 0.08D);
        level.sendParticles(ParticleTypes.FLASH, x, y + 1.0D, z, 12, 1.0D, 1.0D, 1.0D, 0.0D);
        ModNetwork.broadcastStory(server);
    }

    private static void triggerCascadeResonance(ServerLevel level, ServerPlayer around) {
        RandomSource random = level.random;
        // Withered mobs across a wide ring.
        int withered = 8 + random.nextInt(3);
        for (int i = 0; i < withered; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 8.0D + random.nextDouble() * 10.0D;
            String id = CASCADE_MOBS[random.nextInt(CASCADE_MOBS.length)];
            Entity entity = spawnAtSurface(level, around, id, angle, distance);
            if (entity != null) {
                entity.getPersistentData().putBoolean(TAG_CASCADE, true);
            }
        }
        // Storm Star debris ("stars") falling with the resonance.
        for (int i = 0; i < 2; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 13.0D + random.nextDouble() * 8.0D;
            Entity star = spawnAtSurface(level, around, "witherite:storm_star", angle, distance);
            if (star != null) {
                star.getPersistentData().putBoolean(TAG_CASCADE, true);
            }
        }
        // Withered Symbionts.
        for (int i = 0; i < 1 + random.nextInt(2); i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 12.0D + random.nextDouble() * 8.0D;
            Entity symbiont = spawnAtSurface(level, around, "witherstormmod:withered_symbiont", angle, distance);
            if (symbiont != null) {
                symbiont.getPersistentData().putBoolean(TAG_CASCADE, true);
            }
        }
        // A vanilla Wither rises over the wastes.
        double angle = random.nextDouble() * Math.PI * 2.0D;
        Entity wither = spawnAtSurface(level, around, "minecraft:wither", angle, 20.0D + random.nextDouble() * 6.0D);
        if (wither != null) {
            wither.getPersistentData().putBoolean(TAG_CASCADE, true);
        }

        BlockPos center = around.blockPosition();
        level.playSound(null, center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 0.8F);
        level.playSound(null, center, SoundEvents.END_PORTAL_SPAWN, SoundSource.AMBIENT, 1.0F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL, center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D,
                160, 6.0D, 3.0D, 6.0D, 0.12D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.getX() + 0.5D, center.getY() + 1.0D,
                center.getZ() + 0.5D, 100, 5.0D, 2.5D, 5.0D, 0.2D);
    }

    private static void spawnStoryBoss(ServerLevel level, ServerPlayer around) {
        Vec3 look = around.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        if (flat.lengthSqr() < 0.001D) {
            flat = new Vec3(1.0D, 0.0D, 0.0D);
        }
        flat = flat.normalize();
        BlockPos target = new BlockPos(
                Mth.floor(around.getX() + flat.x * 11.0D),
                0,
                Mth.floor(around.getZ() + flat.z * 11.0D));
        BlockPos surface = surfacePos(level, target, around.blockPosition());
        StormStarSymbiontEntity boss = ModEntities.STORM_STAR.get().create(level);
        if (boss == null) {
            return;
        }
        float yaw = (float) (Math.toDegrees(Math.atan2(-flat.x, flat.z)));
        boss.moveTo(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D, yaw, 0.0F);
        boss.getPersistentData().putBoolean(TAG_STORY_BOSS, true);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, boss.getX(), boss.getY() + 1.0D, boss.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, boss.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3.0F, 0.6F);
        broadcast(level.getServer(), "message.witherite.story.boss_spawned", ChatFormatting.DARK_PURPLE);
    }

    private static Entity spawnAtSurface(ServerLevel level, ServerPlayer around, String entityId,
                                         double angle, double distance) {
        ResourceLocation location = ResourceLocation.tryParse(entityId);
        if (location == null) {
            return null;
        }
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(location);
        if (type == null) {
            return null;
        }
        BlockPos target = new BlockPos(
                Mth.floor(around.getX() + Math.cos(angle) * distance),
                0,
                Mth.floor(around.getZ() + Math.sin(angle) * distance));
        BlockPos surface = surfacePos(level, target, around.blockPosition());
        Entity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.moveTo(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(surface), MobSpawnType.EVENT, null, null);
        }
        level.addFreshEntity(entity);
        return entity;
    }

    private static BlockPos surfacePos(ServerLevel level, BlockPos target, BlockPos fallback) {
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target);
        int y = pos.getY();
        if (y < level.getMinBuildHeight() + 2 || y > level.getMaxBuildHeight() - 8) {
            y = Mth.clamp(fallback.getY(), level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 8);
        }
        return new BlockPos(target.getX(), y, target.getZ());
    }

    // ------------------------------------------------------------------
    // Forge event handlers
    // ------------------------------------------------------------------

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                WitheriteWorldData data = WitheriteWorldData.story(server);
                syncGladosCore(server, data);
                if (WitheriteConfig.enableWorldModes()) {
                    if (data.getWorldMode() == WorldMode.STORY && !data.isStoryActive()
                            && WitheriteConfig.autoStartStory()) {
                        startStory(player, server, data);
                    } else if (data.getWorldMode() == WorldMode.STUDY && WitheriteConfig.enableStudyMode()) {
                        StudyManager.onPlayerJoin(server, player);
                    }
                }
            }
            ModNetwork.syncAll(player);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncAll(player);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ModNetwork.syncAll(player);
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (!data.isStoryActive() || !isOwner(data, player)) {
            return;
        }
        if (event.getTo().equals(WitheriteDimension.KEY)) {
            StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
            if (stage == StoryStage.ENTER_DIMENSION && data.getStoryCutscene() == 0) {
                beginCascade(player, server, data);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (!data.isStoryActive() || !isOwner(data, player)) {
            return;
        }

        // Hold the player in place while a cutscene is playing.
        if (data.isFrozen() && data.isFreezeDimension(player.level().dimension())) {
            double fx = data.getFreezeX();
            double fy = data.getFreezeY();
            double fz = data.getFreezeZ();
            float yaw = data.getFreezeYaw();
            float pitch = data.getFreezePitch();
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0.0F;
            double dx = player.getX() - fx;
            double dy = player.getY() - fy;
            double dz = player.getZ() - fz;
            if (dx * dx + dy * dy + dz * dz > 0.0025D
                    || Math.abs(Mth.wrapDegrees(player.getYRot() - yaw)) > 1.0F
                    || Math.abs(player.getXRot() - pitch) > 1.0F) {
                if (player.level() instanceof ServerLevel level) {
                    player.teleportTo(level, fx, fy, fz, yaw, pitch);
                }
            }
            player.setDeltaMovement(Vec3.ZERO);
            return;
        }

        long gameTime = server.overworld().getGameTime();
        int radioInterval = Math.max(1, WitheriteConfig.storyRadioInterval());
        if (gameTime % radioInterval == 0L) {
            if (data.getStoryOwner() != null && data.getStoryOwner().equals(player.getUUID())) {
                tickRadio(server, data, player);
            }
        }
        if (gameTime % 10L != 0L) {
            return;
        }

        StoryStage stage = StoryStage.byOrdinal(data.getStoryStage());
        switch (stage) {
            case PORTAL_TRIALS -> {
                if (!hasItem(player, ModItems.PORTAL_GUN.get())) {
                    grantPortalGun(player);
                }
                if (hasLinkedPortalGun(player)) {
                    completeCutsceneStage(server, data, StoryStage.ARSENAL);
                    unlockLore(server, data, player, LoreEntry.PORTAL_PHYSICS);
                    unlockLore(server, data, player, LoreEntry.SHOWER_CURTAINS);
                    player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.MASTER, 0.6F, 1.3F);
                    if (!player.isCreative()) {
                        player.getInventory().add(new ItemStack(ModItems.WITHERITE.get(), 8));
                    }
                }
            }
            case ARSENAL -> {
                if (hasFullArsenal(player) && data.isGladosSaved()) {
                    completeCutsceneStage(server, data, StoryStage.ENTER_DIMENSION);
                    unlockLore(server, data, player, LoreEntry.ENRICHMENT_CENTER);
                }
            }
            case ENTER_DIMENSION -> {
                if (player.level().dimension().equals(WitheriteDimension.KEY) && data.getStoryCutscene() == 0) {
                    beginCascade(player, server, data);
                }
            }
            case DEFEAT_SYMBIONT -> {
                if (hasItem(player, ModItems.STAR_OF_WITHERITE.get())
                        && !bossStillAliveInStory(server)) {
                    completeCutsceneStage(server, data, StoryStage.CRAFT_REVERSE);
                    unlockLore(server, data, player, LoreEntry.TURRETS);
                }
            }
            case CRAFT_REVERSE -> {
                if (hasItem(player, ModItems.REVERSE_COMMAND_BLOCK_ITEM.get())) {
                    completeCutsceneStage(server, data, StoryStage.SUMMON_REVERSE);
                    unlockLore(server, data, player, LoreEntry.OLD_APERTURE);
                }
            }
            case SUMMON_REVERSE -> {
                if (anyReverseStorm(server)) {
                    completeCutsceneStage(server, data, StoryStage.ACTIVATE_GLADOS);
                    unlockLore(server, data, player, LoreEntry.OLD_APERTURE);
                }
            }
            default -> {
            }
        }
    }

    /** True while the forced story boss is still alive in any dimension. */
    private static boolean bossStillAliveInStory(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof StormStarSymbiontEntity boss && boss.isAlive()
                        && boss.getPersistentData().getBoolean(TAG_STORY_BOSS)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (data.isStoryActive() && data.isFrozen() && isOwner(data, player)
                && data.isFreezeDimension(player.level().dimension())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof StormStarSymbiontEntity boss)) {
            return;
        }
        if (!boss.getPersistentData().getBoolean(TAG_STORY_BOSS)) {
            return;
        }
        if (!(boss.level() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.getServer();
        WitheriteWorldData data = WitheriteWorldData.story(server);
        if (!data.isStoryActive()) {
            return;
        }
        if (StoryStage.byOrdinal(data.getStoryStage()) != StoryStage.DEFEAT_SYMBIONT) {
            return;
        }
        completeCutsceneStage(server, data, StoryStage.CRAFT_REVERSE);
        ServerPlayer owner = ownerPlayer(server, data);
        if (owner != null) {
            owner.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1.0F, 1.0F);
            unlockLore(server, data, owner, LoreEntry.TURRETS);
        }
        // Make sure the Star is never lost if the drop could not be placed.
        if (owner != null && !hasItem(owner, ModItems.STAR_OF_WITHERITE.get())) {
            ItemEntity star = new ItemEntity(level, boss.getX(), boss.getY() + 1.0D, boss.getZ(),
                    new ItemStack(ModItems.STAR_OF_WITHERITE.get()));
            star.setDefaultPickUpDelay();
            level.addFreshEntity(star);
        }
    }

    // ------------------------------------------------------------------
    // Saving GLaDOS: stabilize the cracked core with the four gels
    // ------------------------------------------------------------------

    /**
     * Spends one of each gel (speed, repulsion, witherite speed and witherite
     * sticky repulsion) to stabilize the cracked GLaDOS core. Creative players
     * do not spend the gels. Returns false when any gel is missing.
     */
    private static boolean stabilizeGlados(MinecraftServer server, ServerPlayer player, WitheriteWorldData data, BlockPos pos) {
        Item[] gels = {
                ModItems.SPEED_GEL_ITEM.get(),
                ModItems.REPULSION_GEL_ITEM.get(),
                ModItems.WITHERITE_SPEED_GEL_ITEM.get(),
                ModItems.WITHERITE_REPULSION_GEL_ITEM.get()
        };
        for (Item gel : gels) {
            if (!hasItem(player, gel)) {
                return false;
            }
        }
        if (!player.isCreative()) {
            Inventory inventory = player.getInventory();
            for (Item gel : gels) {
                consumeOne(inventory, gel);
            }
        }
        data.setGladosSaved(true);
        unlockLore(server, data, player, LoreEntry.GELS);
        if (player.level() instanceof ServerLevel level) {
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.35F);
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.85D, pos.getZ() + 0.5D,
                    26, 0.45D, 0.55D, 0.45D, 0.02D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5D, pos.getY() + 0.85D,
                    pos.getZ() + 0.5D, 18, 0.35D, 0.35D, 0.35D, 0.03D);
        }
        return true;
    }

    private static void consumeOne(Inventory inventory, Item item) {
        for (int i = 0; i < inventory.items.size(); i++) {
            if (inventory.items.get(i).is(item)) {
                inventory.items.get(i).shrink(1);
                return;
            }
        }
        for (int i = 0; i < inventory.offhand.size(); i++) {
            if (inventory.offhand.get(i).is(item)) {
                inventory.offhand.get(i).shrink(1);
                return;
            }
        }
    }

    // ------------------------------------------------------------------
    // Progression checks
    // ------------------------------------------------------------------

    private static boolean hasFullArsenal(Player player) {
        return hasItem(player, ModItems.WITHERITE_HELMET.get())
                && hasItem(player, ModItems.WITHERITE_CHESTPLATE.get())
                && hasItem(player, ModItems.WITHERITE_LEGGINGS.get())
                && hasItem(player, ModItems.WITHERITE_BOOTS.get())
                && hasItem(player, ModItems.WITHERITE_SWORD.get())
                && hasItem(player, ModItems.WITHERITE_PICKAXE.get())
                && hasItem(player, ModItems.WITHERITE_AXE.get())
                && hasItem(player, ModItems.WITHERITE_SHOVEL.get())
                && hasItem(player, ModItems.WITHERITE_HOE.get())
                && hasItem(player, ModItems.STORMBREAKER.get());
    }

    private static boolean hasItem(Player player, Item item) {
        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items) {
            if (stack.is(item)) {
                return true;
            }
        }
        for (ItemStack stack : inventory.armor) {
            if (stack.is(item)) {
                return true;
            }
        }
        for (ItemStack stack : inventory.offhand) {
            if (stack.is(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean anyReverseStorm(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm
                        && storm.isAlive() && EnhancedStorms.isReverse(storm)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isOwner(WitheriteWorldData data, ServerPlayer player) {
        return data.getStoryOwner() == null || data.getStoryOwner().equals(player.getUUID());
    }

    private static ServerPlayer ownerPlayer(MinecraftServer server, WitheriteWorldData data) {
        if (data.getStoryOwner() == null) {
            return null;
        }
        return server.getPlayerList().getPlayer(data.getStoryOwner());
    }

    private static void broadcast(MinecraftServer server, String key, ChatFormatting color) {
        if (server == null) {
            return;
        }
        Component message = Component.translatable(key).withStyle(color);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.displayClientMessage(message, false);
        }
    }
}
