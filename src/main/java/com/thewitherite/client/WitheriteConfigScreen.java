package com.thewitherite.client;

import com.thewitherite.config.ForgeValueHelper;
import com.thewitherite.config.WitheriteConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * "The Witherite options" - a large, tabbed configuration screen modelled on
 * the Cracker's Wither Storm Mod config pages. It exposes every option defined
 * in {@link WitheriteConfig} with sliders, toggles and choice buttons, split
 * into Client, Common and Server tabs with pagination for small GUIs.
 */
public class WitheriteConfigScreen extends Screen {
    private static final String[] TABS = {"client", "common", "server"};
    private static final int ROW_HEIGHT = 22;

    private final Screen parent;
    private String tab = "client";
    private int page;

    public WitheriteConfigScreen(Screen parent) {
        super(Component.translatable("screen.witherite.options.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (this.page < 0) {
            this.page = 0;
        }
        int maxPage = Math.max(0, (this.options().size() - 1) / this.rowsPerPage());
        if (this.page > maxPage) {
            this.page = maxPage;
        }
        this.rebuild();
    }

    private int rowsPerPage() {
        return Math.max(4, (this.height - 118) / ROW_HEIGHT);
    }

    private List<WitheriteConfig.Option> options() {
        return WitheriteConfig.optionsFor(this.tab);
    }

    private List<WitheriteConfig.Option> pageOptions() {
        List<WitheriteConfig.Option> all = this.options();
        int start = this.page * this.rowsPerPage();
        int end = Math.min(all.size(), start + this.rowsPerPage());
        if (start >= end) {
            return List.of();
        }
        return all.subList(start, end);
    }

    private void rebuild() {
        this.clearWidgets();
        int cx = this.width / 2;

        // Category tabs.
        int tabWidth = Math.min(112, (this.width - 24) / TABS.length - 4);
        int tabsX = cx - (tabWidth * TABS.length + 4 * (TABS.length - 1)) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final String nextTab = TABS[i];
            Button button = Button.builder(
                            Component.translatable("config.witherite.tab." + nextTab)
                                    .withStyle(style -> style.withColor(nextTab.equals(this.tab) ? 0xFFE7D8FF : 0xFF9C8AB8)),
                            b -> {
                                this.tab = nextTab;
                                this.page = 0;
                                this.rebuild();
                            })
                    .bounds(tabsX + i * (tabWidth + 4), 26, tabWidth, 18)
                    .build();
            // Keep the selected tab clickable as well; this makes the screen
            // resilient when a config reload rebuilds the widget list.
            button.active = true;
            this.addRenderableWidget(button);
        }

        // Option rows.
        List<WitheriteConfig.Option> rows = this.pageOptions();
        int listTop = 52;
        int controlWidth = Math.min(150, Math.max(90, this.width / 3));
        int controlX = cx + 88 - controlWidth + 60;
        if (controlX + controlWidth > this.width - 8) {
            controlX = this.width - 8 - controlWidth;
        }
        for (int i = 0; i < rows.size(); i++) {
            WitheriteConfig.Option option = rows.get(i);
            int y = listTop + i * ROW_HEIGHT;
            this.addRenderableWidget(this.makeControl(option, controlX, y, controlWidth));
        }

        // Pagination and footer.
        int navY = this.height - 28;
        int totalPages = Math.max(1, (this.options().size() + this.rowsPerPage() - 1) / this.rowsPerPage());
        Button prev = Button.builder(Component.literal("<"), b -> {
                    if (this.page > 0) {
                        this.page--;
                        this.rebuild();
                    }
                })
                .bounds(cx - 150, navY, 24, 20).build();
        prev.active = this.page > 0;
        this.addRenderableWidget(prev);

        Button next = Button.builder(Component.literal(">"), b -> {
                    if (this.page + 1 < totalPages) {
                        this.page++;
                        this.rebuild();
                    }
                })
                .bounds(cx + 126, navY, 24, 20).build();
        next.active = this.page + 1 < totalPages;
        this.addRenderableWidget(next);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx - 50, navY, 100, 20).build());
    }

    private AbstractWidget makeControl(WitheriteConfig.Option option, int x, int y, int width) {
        return switch (option.kind()) {
            case BOOLEAN -> Button.builder(toggleLabel(option), b -> {
                        ForgeValueHelper.setBoolean(option, !ForgeValueHelper.getBoolean(option));
                        WitheriteConfig.saveAll();
                        b.setMessage(toggleLabel(option));
                    })
                    .bounds(x, y, width, 18).build();
            case CHOICE -> Button.builder(choiceLabel(option), b -> {
                        ForgeValueHelper.cycleChoice(option);
                        WitheriteConfig.saveAll();
                        b.setMessage(choiceLabel(option));
                    })
                    .bounds(x, y, width, 18).build();
            case INTEGER -> new OptionSlider(option, x, y, width, 18);
            case DOUBLE -> new OptionSlider(option, x, y, width, 18);
        };
    }

    private static Component toggleLabel(WitheriteConfig.Option option) {
        boolean on = ForgeValueHelper.getBoolean(option);
        return Component.translatable(on ? "options.on" : "options.off")
                .withStyle(style -> style.withColor(on ? 0xFF8CFF9E : 0xFF9C8AB8));
    }

    private static Component choiceLabel(WitheriteConfig.Option option) {
        return Component.translatable("config.witherite.value." + ForgeValueHelper.getChoice(option));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Dark violet backdrop consistent with the story hub.
        graphics.fillGradient(0, 0, this.width, this.height, 0xF20A0614, 0xF2180D2A);
        int cx = this.width / 2;

        graphics.drawCenteredString(this.font, this.title, cx, 8, 0xFFE7D8FF);
        String tabKey = "config.witherite.tab." + this.tab + ".desc";
        graphics.drawCenteredString(this.font, Component.translatable(tabKey), cx, 46, 0xFFB48CE0);

        List<WitheriteConfig.Option> rows = this.pageOptions();
        int listTop = 52;
        int labelX = cx - 168;
        int labelWidth = Math.max(120, cx - labelX - 10);
        WitheriteConfig.Option hovered = null;
        for (int i = 0; i < rows.size(); i++) {
            WitheriteConfig.Option option = rows.get(i);
            int y = listTop + i * ROW_HEIGHT;
            if (i % 2 == 0) {
                graphics.fill(cx - 178, y - 2, cx + 178, y + 19, 0x401E1236);
            }
            Component name = Component.translatable(option.nameKey());
            graphics.drawString(this.font, this.font.plainSubstrByWidth(name.getString(), labelWidth),
                    labelX, y + 5, 0xFFE2DAF2, false);
            int rowX = cx - 178;
            if (mouseX >= rowX && mouseX <= cx + 178 && mouseY >= y - 2 && mouseY <= y + 19) {
                hovered = option;
            }
        }

        int totalPages = Math.max(1, (this.options().size() + this.rowsPerPage() - 1) / this.rowsPerPage());
        graphics.drawCenteredString(this.font,
                Component.translatable("config.witherite.page", this.page + 1, totalPages),
                cx, this.height - 22, 0xFF9C8AB8);
        Component footer = Component.translatable("screen.witherite.options.footer");
        if (this.height >= 200) {
            graphics.drawCenteredString(this.font, footer, cx, this.height - 42, 0xFF6E5E8A);
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        if (hovered != null) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable(hovered.nameKey()).withStyle(style -> style.withColor(0xFFE7D8FF)));
            tooltip.add(Component.translatable(hovered.tooltipKey()).withStyle(style -> style.withColor(0xFFB8AEDA)));
            graphics.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public void onClose() {
        WitheriteConfig.saveAll();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Slider widget for integer and decimal options. */
    private static final class OptionSlider extends AbstractSliderButton {
        private final WitheriteConfig.Option option;

        private OptionSlider(WitheriteConfig.Option option, int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty(), ratio(option));
            this.option = option;
            this.updateMessage();
        }

        private static double ratio(WitheriteConfig.Option option) {
            double min = option.min();
            double max = option.max();
            double value = ForgeValueHelper.getNumber(option);
            if (max <= min) {
                return 0.0D;
            }
            return Mth.clamp((value - min) / (max - min), 0.0D, 1.0D);
        }

        @Override
        protected void updateMessage() {
            double value = this.currentValue();
            Component suffix = Component.literal(": " + (this.option.kind() == WitheriteConfig.Kind.DOUBLE
                    ? String.format("%.1f", value) : String.valueOf((int) Math.round(value))));
            this.setMessage(suffix);
        }

        private double currentValue() {
            double raw = this.option.min() + this.value * (this.option.max() - this.option.min());
            if (this.option.kind() == WitheriteConfig.Kind.DOUBLE) {
                return Math.round(raw * 2.0D) / 2.0D;
            }
            return Math.round(raw);
        }

        @Override
        protected void applyValue() {
            if (this.option.kind() == WitheriteConfig.Kind.DOUBLE) {
                ForgeValueHelper.setDouble(this.option, this.currentValue());
            } else {
                ForgeValueHelper.setInt(this.option, (int) Math.round(this.currentValue()));
            }
            WitheriteConfig.saveAll();
        }
    }
}
