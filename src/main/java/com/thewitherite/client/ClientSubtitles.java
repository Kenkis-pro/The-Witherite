package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.story.StoryStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Client subtitle queue used by GLaDOS radio lines, Study Mode triggers and
 * system announcements. Renders in the lower third like cinematic captions.
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientSubtitles {
    public static final int KIND_RADIO = 0;
    public static final int KIND_STUDY = 1;
    public static final int KIND_SYSTEM = 2;

    private static final List<Line> QUEUE = new ArrayList<>();
    private static Line current;

    private static final class Line {
        final String key;
        final int kind;
        int ticks;

        Line(String key, int kind, int ticks) {
            this.key = key;
            this.kind = kind;
            this.ticks = ticks;
        }
    }

    private ClientSubtitles() {
    }

    public static void show(String key, int durationTicks, int kind) {
        if (key == null || key.isEmpty()) {
            return;
        }
        if (kind == KIND_STUDY && !WitheriteConfig.showStudySubtitles()) {
            return;
        }
        if (kind != KIND_STUDY && !WitheriteConfig.showSubtitles()) {
            return;
        }
        Line line = new Line(key, kind, Math.max(20, durationTicks));
        if (kind == KIND_RADIO && WitheriteConfig.storyRadioChat() && WitheriteConfig.enableStoryDialogue()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(
                        Component.translatable(key).withStyle(style -> style.withColor(0xFFB48CE0)), false);
            }
        }
        if (current != null && current.key.equals(key)) {
            current.ticks = Math.max(current.ticks, Math.max(20, durationTicks));
            return;
        }
        for (Line queued : QUEUE) {
            if (queued.key.equals(key)) {
                queued.ticks = Math.max(queued.ticks, Math.max(20, durationTicks));
                return;
            }
        }
        if (current == null) {
            current = line;
        } else if (QUEUE.size() < 8) {
            QUEUE.add(line);
        }
    }

    public static void clear() {
        current = null;
        QUEUE.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (current == null) {
            if (!QUEUE.isEmpty()) {
                current = QUEUE.remove(0);
            }
            return;
        }
        current.ticks--;
        if (current.ticks <= 0) {
            current = QUEUE.isEmpty() ? null : QUEUE.remove(0);
        }
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || current == null) {
            return;
        }
        if (minecraft.screen instanceof StoryCutsceneScreen) {
            return;
        }
        float scale = Math.max(0.5F, WitheriteConfig.subtitleSize() / 100.0F);
        Component text = Component.translatable(current.key);
        Font font = minecraft.font;
        int maxWidth = (int) (Math.min(360, width - 40) / scale);
        List<FormattedCharSequence> allLines = font.split(text, maxWidth);
        List<FormattedCharSequence> lines = allLines.size() > 3 ? allLines.subList(0, 3) : allLines;
        int lineHeight = 10;
        int boxWidth = 0;
        for (FormattedCharSequence line : lines) {
            boxWidth = Math.max(boxWidth, font.width(line));
        }
        int boxHeight = lines.size() * lineHeight + 8;
        int accent = switch (current.kind) {
            case KIND_STUDY -> 0xFFFFC857;
            case KIND_SYSTEM -> 0xFF7CE7FF;
            default -> 0xFFB48CE0;
        };
        graphics.pose().pushPose();
        graphics.pose().translate(width / 2.0F, height - 78.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        int half = boxWidth / 2 + 8;
        graphics.fill(-half, -4, half, boxHeight - 4, 0xB80B0714);
        graphics.fill(-half, -4, -half + 2, boxHeight - 4, accent);
        int y = 0;
        for (FormattedCharSequence line : lines) {
            graphics.drawCenteredString(font, line, 0, y, 0xFFF2ECFF);
            y += lineHeight;
        }
        String speaker = current.kind == KIND_STUDY ? "screen.witherite.subtitle.speaker.study"
                : current.kind == KIND_SYSTEM ? "screen.witherite.subtitle.speaker.system"
                : "screen.witherite.subtitle.speaker.radio";
        graphics.drawCenteredString(font, Component.translatable(speaker), 0, -14, 0xFFB48CE0);
        graphics.pose().popPose();
    }

    /** Objective hint for the Study Mode overlay. */
    public static String studyObjectiveKey() {
        if (ClientStory.studyComplete()) {
            return "hud.witherite.study.complete";
        }
        return "hud.witherite.study.objective." + Math.min(ClientStory.studyProgress(), 14);
    }

    public static boolean studyActive() {
        return ClientStory.mode() == com.thewitherite.world.WorldMode.STUDY;
    }

    public static int studyStagePrefix() {
        return StoryStage.byOrdinal(ClientStory.stage()).ordinal();
    }
}
