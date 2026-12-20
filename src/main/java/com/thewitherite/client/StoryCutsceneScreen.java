package com.thewitherite.client;

import com.thewitherite.story.StoryManager;
import com.thewitherite.config.WitheriteConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Full-screen, non-interactive story cutscene. Slides advance on their own;
 * Space / Enter skips to the next slide, but Escape does not close the scene
 * and the player cannot move until the server clears the cutscene freeze.
 */
public class StoryCutsceneScreen extends Screen {
    private static final int TICKS_PER_SLIDE = 100;
    private static final int FADE_TICKS = 14;

    private final int cutsceneId;
    private final Scene scene;
    private int slideIndex;
    private int slideTicks;

    public record Scene(String key, int slides) {
    }

    public StoryCutsceneScreen(int cutsceneId) {
        super(Component.translatable("screen.witherite.cutscene.title"));
        this.cutsceneId = cutsceneId;
        this.scene = sceneFor(cutsceneId);
    }

    public int cutsceneId() {
        return this.cutsceneId;
    }

    public static Scene sceneFor(int id) {
        if (id == StoryManager.CUTSCENE_CASCADE) {
            return new Scene("cascade", 5);
        }
        if (id == StoryManager.CUTSCENE_FAREWELL) {
            return new Scene("farewell", 6);
        }
        return new Scene("opening", 6);
    }

    @Override
    protected void init() {
        this.slideTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.slideTicks++;
        int duration = Math.max(25, Math.round(TICKS_PER_SLIDE * WitheriteConfig.cutsceneActSpeed() / 100.0F));
        if (this.slideTicks >= duration) {
            this.advance();
        }
    }

    private void advance() {
        this.slideTicks = 0;
        this.slideIndex++;
        if (this.slideIndex >= this.scene.slides()) {
            this.finish();
        }
    }

    private void finish() {
        int id = this.cutsceneId;
        ClientStory.markCutsceneDoneLocally(id);
        ClientStory.sendAction("cutscene_done", id);
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (WitheriteConfig.allowCutsceneSkip() && (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT)) {
            this.advance();
            return true;
        }
        // Swallow Escape and everything else while the cutscene plays.
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int width = this.width;
        int height = this.height;
        int slide = Math.min(this.slideIndex + 1, this.scene.slides());
        String base = "screen.witherite.cutscene." + this.scene.key() + "." + slide;

        float age = this.slideTicks + partialTick;
        float alpha = Math.min(1.0F, Math.min(age, TICKS_PER_SLIDE - age) / (float) FADE_TICKS);
        alpha = Mth.clamp(alpha, 0.0F, 1.0F);
        int a = (int) (alpha * 255.0F);

        // Deep purple-black backdrop with a soft vignette.
        graphics.fillGradient(0, 0, width, height, 0xFF07040E, 0xFF1A0F2B);
        graphics.fillGradient(0, 0, width, height / 3, (a << 24) | 0x000000, 0x00000000);
        graphics.fillGradient(0, height * 2 / 3, width, height, 0x00000000, (a << 24) | 0x000000);

        int cx = width / 2;
        int textWidth = Math.min(440, width - 50);

        // Slide title.
        Component title = Component.translatable(base + ".title");
        int titleColor = (a << 24) | 0xE7D8FF;
        graphics.drawCenteredString(this.font, title, cx, height / 2 - 64, titleColor);

        // Thin divider under the title.
        int lineColor = (int) (alpha * 150.0F) << 24 | 0xB48CE0;
        graphics.fill(cx - 70, height / 2 - 48, cx + 70, height / 2 - 47, lineColor);

        // Wrapped body text.
        Component body = Component.translatable(base + ".body");
        List<FormattedCharSequence> lines = this.font.split(body, textWidth);
        int y = height / 2 - 34;
        int bodyColor = (a << 24) | 0xD9D2E8;
        for (FormattedCharSequence line : lines) {
            graphics.drawCenteredString(this.font, line, cx, y, bodyColor);
            y += 12;
        }

        // Progress dots and footer.
        int dotsY = height - 44;
        int total = this.scene.slides();
        int dotStart = cx - (total - 1) * 6;
        for (int i = 0; i < total; i++) {
            int color = i == this.slideIndex ? 0xFFE7D8FF : 0xFF5A4A78;
            graphics.fill(dotStart + i * 12 - 2, dotsY, dotStart + i * 12 + 2, dotsY + 4, color);
        }
        Component hint = Component.translatable("screen.witherite.cutscene.hint");
        graphics.drawCenteredString(this.font, hint, cx, height - 26, (int) (alpha * 140.0F) << 24 | 0x8E7BA8);
    }
}
