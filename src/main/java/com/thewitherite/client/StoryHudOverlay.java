package com.thewitherite.client;

import com.thewitherite.story.StoryStage;
import com.thewitherite.config.WitheriteConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.List;

/** Small top-left objective tracker shown while Story Mode is active. */
public final class StoryHudOverlay {
    private StoryHudOverlay() {
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        if (!ClientStory.isActive() || !WitheriteConfig.storyHudEnabled()
                || minecraft.screen instanceof StoryCutsceneScreen) {
            return;
        }
        StoryStage stage = StoryStage.byOrdinal(ClientStory.stage());
        if (stage == StoryStage.NOT_STARTED) {
            return;
        }

        Font font = minecraft.font;
        Component header = Component.translatable("hud.witherite.story.header").withStyle(ChatFormatting.LIGHT_PURPLE);
        Component objective = Component.translatable(objectiveKey(stage));
        List<FormattedCharSequence> lines = font.split(objective, 196);

        float scale = Math.max(0.5F, WitheriteConfig.storyHudScale() / 100.0F);
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1.0F);
        int x = Math.round(8 / scale);
        int y = Math.round(8 / scale);
        int lineHeight = 10;
        int boxWidth = Math.min(208, Math.max(144, width / 3));
        int boxHeight = Math.min(58, 18 + lines.size() * lineHeight + 4);
        graphics.fill(x, y, x + boxWidth, y + boxHeight, 0x8C120A20);
        graphics.fill(x, y, x + 2, y + boxHeight, 0xFFB48CE0);
        graphics.drawString(font, header, x + 8, y + 5, 0xFFE7D8FF, true);
        int ty = y + 17;
        int visible = Math.max(0, (boxHeight - 18) / lineHeight);
        for (int i = 0; i < Math.min(lines.size(), visible); i++) {
            FormattedCharSequence line = lines.get(i);
            graphics.drawString(font, line, x + 8, ty, 0xFFEDE6FF, true);
            ty += lineHeight;
        }
        graphics.pose().popPose();
    }

    private static String objectiveKey(StoryStage stage) {
        return switch (stage) {
            case NOT_STARTED -> "hud.witherite.story.header";
            case CUTSCENE -> "message.witherite.story.objective.cutscene";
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
}
