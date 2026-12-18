package com.thewitherite.util;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns a command into its "opposite" for the Reverse Command Block.
 *
 * <p>The block is deliberately not a full command parser: it recognises the
 * common building blocks of command-block contraptions and swaps them around.
 * If a command has no obvious opposite the block refuses to run it instead of
 * executing something random.</p>
 */
public final class CommandReverser {
    private static final Pattern TYPE_ARGUMENT =
            Pattern.compile("(?:^|[,\\[])\\s*type\\s*=\\s*(?!\\s*!)([a-z0-9_.:-]+)");
    private static final String COORD_TOKEN = "(?:[~^](?:-?\\d+(?:\\.\\d+)?)?|-?\\d+(?:\\.\\d+)?)";
    private static final Pattern COORDINATE = Pattern.compile("^" + COORD_TOKEN + "$");
    private static final Pattern SELECTOR_COORDINATE =
            Pattern.compile("(?:^|[,\\[])\\s*([xyz])\\s*=\\s*(" + COORD_TOKEN + ")");

    private CommandReverser() {
    }

    public static Optional<String> reverse(String rawCommand) {
        if (rawCommand == null) {
            return Optional.empty();
        }
        String command = rawCommand.trim();
        while (command.startsWith("/")) {
            command = command.substring(1).trim();
        }
        if (command.isEmpty()) {
            return Optional.empty();
        }

        String lower = command.toLowerCase(Locale.ROOT);
        String[] parts = command.split("\\s+");

        // Time of day -----------------------------------------------------
        if (lower.matches("time\\s+set\\s+day")) {
            return Optional.of("time set night");
        }
        if (lower.matches("time\\s+set\\s+night")) {
            return Optional.of("time set day");
        }
        if (lower.matches("time\\s+set\\s+noon")) {
            return Optional.of("time set midnight");
        }
        if (lower.matches("time\\s+set\\s+midnight")) {
            return Optional.of("time set noon");
        }
        if (lower.matches("time\\s+set\\s+sunrise")) {
            return Optional.of("time set sunset");
        }
        if (lower.matches("time\\s+set\\s+sunset")) {
            return Optional.of("time set sunrise");
        }

        // Weather ---------------------------------------------------------
        if (lower.matches("weather\\s+clear")) {
            return Optional.of("weather thunder");
        }
        if (lower.matches("weather\\s+(rain|thunder)")) {
            return Optional.of("weather clear");
        }

        // Summon <-> kill -------------------------------------------------
        if (lower.startsWith("summon ")) {
            if (parts.length >= 2) {
                String entity = parts[1];
                // Keep the target position when the summon command has one, so
                // "summon cow 110 -40 100" kills the cow at that spot rather
                // than whichever cow happens to be closest to the block.
                String position = hasSummonCoordinates(parts)
                        ? ",x=" + parts[2] + ",y=" + parts[3] + ",z=" + parts[4] : "";
                return Optional.of("kill @e[type=" + entity + position
                        + ",limit=1,sort=nearest]");
            }
            return Optional.empty();
        }
        if (lower.startsWith("kill ")) {
            String selector = command.substring("kill ".length()).trim();
            String type = firstTypeArgument(selector);
            if (type != null) {
                String coords = selectorCoordinates(selector);
                return Optional.of("summon " + type + " " + (coords == null ? "~ ~ ~" : coords));
            }
            // A player name has no sensible "summon" counterpart. A generic
            // undead is the least surprising result of reversing a plain kill.
            if (!selector.startsWith("@")) {
                return Optional.of("summon minecraft:wither_skeleton ~ ~ ~");
            }
            return Optional.empty();
        }

        // Give <-> clear --------------------------------------------------
        if (lower.startsWith("give ")) {
            if (parts.length >= 3) {
                String count = parts.length >= 4 ? parts[3] : "1";
                return Optional.of("clear " + parts[1] + " " + parts[2] + " " + count);
            }
            return Optional.empty();
        }
        if (lower.startsWith("clear ")) {
            if (parts.length >= 3) {
                String count = parts.length >= 4 ? parts[3] : "1";
                return Optional.of("give " + parts[1] + " " + parts[2] + " " + count);
            }
            return Optional.empty();
        }

        // Effects ---------------------------------------------------------
        if (lower.startsWith("effect give ")) {
            if (parts.length >= 4) {
                return Optional.of("effect clear " + parts[2] + " " + parts[3]);
            }
            return Optional.empty();
        }
        if (lower.startsWith("effect clear ")) {
            if (parts.length >= 4) {
                return Optional.of("effect give " + parts[2] + " " + parts[3] + " 30 0");
            }
            return Optional.empty();
        }

        // Blocks ----------------------------------------------------------
        // setblock <pos> <block> [mode] -> parts[5] is the mode.
        if (lower.startsWith("setblock ")) {
            if (parts.length >= 5) {
                String mode = parts.length >= 6 ? " " + parts[5] : "";
                return Optional.of("setblock " + parts[1] + " " + parts[2] + " " + parts[3]
                        + " minecraft:air" + mode);
            }
            return Optional.empty();
        }
        // fill <from> <to> <block> [mode] -> indices 1-3 from, 4-6 to, 7 block, 8+ mode.
        if (lower.startsWith("fill ")) {
            if (parts.length >= 8) {
                String mode = parts.length >= 9
                        ? " " + String.join(" ", java.util.Arrays.copyOfRange(parts, 8, parts.length))
                        : "";
                return Optional.of("fill " + parts[1] + " " + parts[2] + " " + parts[3] + " "
                        + parts[4] + " " + parts[5] + " " + parts[6] + " minecraft:air" + mode);
            }
            return Optional.empty();
        }

        // Game mode -------------------------------------------------------
        if (lower.startsWith("gamemode ")) {
            String target = parts.length >= 3 ? " " + parts[2] : "";
            String mode = parts[1].toLowerCase(Locale.ROOT);
            String opposite = switch (mode) {
                case "creative" -> "survival";
                case "survival" -> "creative";
                case "adventure" -> "survival";
                case "spectator" -> "survival";
                default -> null;
            };
            if (opposite != null) {
                return Optional.of("gamemode " + opposite + target);
            }
            return Optional.empty();
        }

        // Difficulty ------------------------------------------------------
        if (lower.startsWith("difficulty ")) {
            String opposite = switch (parts.length >= 2 ? parts[1].toLowerCase(Locale.ROOT) : "") {
                case "peaceful" -> "hard";
                case "easy" -> "normal";
                case "normal" -> "easy";
                case "hard" -> "peaceful";
                default -> null;
            };
            if (opposite != null) {
                return Optional.of("difficulty " + opposite);
            }
            return Optional.empty();
        }

        // Boolean gamerules ----------------------------------------------
        if (lower.startsWith("gamerule ") && parts.length >= 3) {
            String value = parts[2].toLowerCase(Locale.ROOT);
            if (value.equals("true")) {
                return Optional.of("gamerule " + parts[1] + " false");
            }
            if (value.equals("false")) {
                return Optional.of("gamerule " + parts[1] + " true");
            }
        }

        // Say: reverse the text itself -----------------------------------
        if (lower.startsWith("say ")) {
            String text = command.substring("say ".length());
            return Optional.of("say " + new StringBuilder(text).reverse());
        }

        // Generic word swaps ---------------------------------------------
        String swapped = swapWords(command);
        if (!swapped.equals(command)) {
            return Optional.of(swapped);
        }
        return Optional.empty();
    }

    private static String firstTypeArgument(String selector) {
        Matcher matcher = TYPE_ARGUMENT.matcher(selector.toLowerCase(Locale.ROOT));
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /** True when a summon command carries a full x y z position. */
    private static boolean hasSummonCoordinates(String[] parts) {
        if (parts.length < 5) {
            return false;
        }
        for (int i = 2; i <= 4; i++) {
            if (!COORDINATE.matcher(parts[i]).matches() || parts[i].startsWith("^")) {
                return false;
            }
        }
        return true;
    }

    /** Reuses the x= y= z= arguments of a kill selector, or returns null. */
    private static String selectorCoordinates(String selector) {
        Matcher matcher = SELECTOR_COORDINATE.matcher(selector.toLowerCase(Locale.ROOT));
        String x = null;
        String y = null;
        String z = null;
        while (matcher.find()) {
            String value = matcher.group(2);
            if (value.startsWith("^")) {
                return null;
            }
            switch (matcher.group(1)) {
                case "x" -> x = value;
                case "y" -> y = value;
                case "z" -> z = value;
                default -> {
                }
            }
        }
        if (x == null || y == null || z == null) {
            return null;
        }
        return x + " " + y + " " + z;
    }

    private static String swapWords(String command) {
        String result = command;
        result = markWord(result, "add");
        result = markWord(result, "remove");
        result = markWord(result, "true");
        result = markWord(result, "false");
        result = markWord(result, "on");
        result = markWord(result, "off");
        result = markWord(result, "start");
        result = markWord(result, "stop");
        result = markWord(result, "day");
        result = markWord(result, "night");

        result = result.replace("__W_ADD__", "remove");
        result = result.replace("__W_REMOVE__", "add");
        result = result.replace("__W_TRUE__", "false");
        result = result.replace("__W_FALSE__", "true");
        result = result.replace("__W_ON__", "off");
        result = result.replace("__W_OFF__", "on");
        result = result.replace("__W_START__", "stop");
        result = result.replace("__W_STOP__", "start");
        result = result.replace("__W_DAY__", "night");
        result = result.replace("__W_NIGHT__", "day");
        return result;
    }

    private static String markWord(String text, String word) {
        return text.replaceAll("(?i)(?<![a-z0-9_])" + Pattern.quote(word) + "(?![a-z0-9_])",
                "__W_" + word.toUpperCase(Locale.ROOT) + "__");
    }
}
