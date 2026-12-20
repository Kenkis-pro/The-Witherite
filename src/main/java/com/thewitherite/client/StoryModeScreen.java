package com.thewitherite.client;

import com.thewitherite.story.StorySkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * The Story Mode hub opened from the title screen. It plays the Story Mode
 * menu theme (handled by {@link ModMusic}) and lets the player start a story
 * in a new world or in an existing save.
 */
public class StoryModeScreen extends Screen {
    private static final int LINE_HEIGHT = 10;

    private final Screen parent;
    private List<FormattedCharSequence> descriptionLines = List.of();
    private List<FormattedCharSequence> hintLines = List.of();
    private int titleY;
    private int subtitleY;
    private int descriptionY;
    private int hintY;
    private int footerY;
    private StorySkin selectedSkin;

    public StoryModeScreen(Screen parent) {
        super(Component.translatable("screen.witherite.story_mode.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.selectedSkin = StorySkin.byOrdinal(ClientStory.skin());
        int textWidth = Math.min(420, Math.max(160, this.width - 40));
        this.descriptionLines = this.font.split(
                Component.translatable("screen.witherite.story_mode.description"), textWidth);
        this.hintLines = this.font.split(
                Component.translatable("screen.witherite.story_mode.hint"), textWidth);

        // Lay everything out vertically from the actual wrapped text height so
        // the hub still fits small (240p-equivalent) GUI scales.
        int textHeight = 28 + this.descriptionLines.size() * LINE_HEIGHT + 4
                + this.hintLines.size() * LINE_HEIGHT;
        int buttonsHeight = 20 + 6 + 20 + 6 + 20 + 6 + 20;
        int footerReserve = 18;
        int total = textHeight + 8 + buttonsHeight;
        int start = Math.max(4, (this.height - footerReserve - total) / 2);

        this.titleY = start;
        this.subtitleY = start + 12;
        this.descriptionY = start + 28;
        this.hintY = this.descriptionY + this.descriptionLines.size() * LINE_HEIGHT + 4;
        this.footerY = this.height - 12;
        int buttonsTop = this.hintY + this.hintLines.size() * LINE_HEIGHT + 8;

        int cx = this.width / 2;
        this.addRenderableWidget(Button.builder(
                        this.skinLabel(),
                        button -> {
                            this.selectedSkin = this.selectedSkin.cycle(1);
                            ClientStory.requestSkin(this.selectedSkin.ordinal());
                            button.setMessage(this.skinLabel());
                        })
                .bounds(cx - 110, buttonsTop, 220, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("screen.witherite.story_mode.new_world"),
                        button -> {
                            ClientStory.requestStart();
                            CreateWorldScreen.openFresh(this.minecraft, this);
                        })
                .bounds(cx - 110, buttonsTop + 26, 220, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("screen.witherite.story_mode.load_world"),
                        button -> {
                            ClientStory.requestStart();
                            Minecraft.getInstance().setScreen(new SelectWorldScreen(this));
                        })
                .bounds(cx - 110, buttonsTop + 52, 220, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.back"),
                        button -> this.onClose())
                .bounds(cx - 110, buttonsTop + 78, 220, 20)
                .build());
    }

    private Component skinLabel() {
        return Component.translatable("screen.witherite.story_mode.skin_select", this.selectedSkin.displayName());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderDirtBackground(guiGraphics);
        int cx = this.width / 2;

        guiGraphics.drawCenteredString(this.font, this.title, cx, this.titleY, 0xFFE4C6FF);
        guiGraphics.drawCenteredString(this.font,
                Component.translatable("screen.witherite.story_mode.subtitle"),
                cx, this.subtitleY, 0xFFB48CE0);

        int y = this.descriptionY;
        for (FormattedCharSequence line : this.descriptionLines) {
            guiGraphics.drawCenteredString(this.font, line, cx, y, 0xFFD6D6DE);
            y += LINE_HEIGHT;
        }
        y = this.hintY;
        for (FormattedCharSequence line : this.hintLines) {
            guiGraphics.drawCenteredString(this.font, line, cx, y, 0xFF9C8AB8);
            y += LINE_HEIGHT;
        }

        guiGraphics.drawCenteredString(this.font,
                Component.translatable("screen.witherite.story_mode.original_score"),
                cx, this.footerY, 0xFF776A8C);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
