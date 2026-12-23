package com.thewitherite.item;

import net.minecraftforge.common.ToolAction;
import nonamecrackers2.witherstormmod.common.init.WitherStormModToolActions;

/**
 * Shared Forge tool-action support for the Command Witherite tools. CWSM checks
 * {@link WitherStormModToolActions#COMMAND_BLOCK_DAMAGE} when a player attacks
 * a Command Block entity.
 */
public final class CommandToolAbility {
    private CommandToolAbility() {
    }

    public static boolean canPerform(ToolAction action) {
        return action == WitherStormModToolActions.COMMAND_BLOCK_DAMAGE;
    }
}
