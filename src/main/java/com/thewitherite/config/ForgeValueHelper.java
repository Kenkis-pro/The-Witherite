package com.thewitherite.config;

import java.util.List;

/**
 * Type-safe bridge between the wizard-like option metadata in
 * {@link WitheriteConfig} and the widgets of the options screen.
 */
public final class ForgeValueHelper {
    private ForgeValueHelper() {
    }

    public static boolean getBoolean(WitheriteConfig.Option option) {
        Object value = option.value().get();
        return value instanceof Boolean bool && bool;
    }

    public static void setBoolean(WitheriteConfig.Option option, boolean value) {
        setRaw(option, value);
    }

    public static double getNumber(WitheriteConfig.Option option) {
        Object value = option.value().get();
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return option.min();
    }

    public static void setInt(WitheriteConfig.Option option, int value) {
        setRaw(option, (int) Math.max(option.min(), Math.min(option.max(), value)));
    }

    public static void setDouble(WitheriteConfig.Option option, double value) {
        setRaw(option, Math.max(option.min(), Math.min(option.max(), value)));
    }

    public static String getChoice(WitheriteConfig.Option option) {
        Object value = option.value().get();
        return value instanceof String string ? string : option.choices().get(0);
    }

    public static void cycleChoice(WitheriteConfig.Option option) {
        List<String> choices = option.choices();
        if (choices.isEmpty()) {
            return;
        }
        int index = choices.indexOf(getChoice(option));
        int next = (index + 1) % choices.size();
        setRaw(option, choices.get(next));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setRaw(WitheriteConfig.Option option, Object value) {
        try {
            ((net.minecraftforge.common.ForgeConfigSpec.ConfigValue) option.value()).set(value);
        } catch (RuntimeException ignored) {
        }
    }
}
