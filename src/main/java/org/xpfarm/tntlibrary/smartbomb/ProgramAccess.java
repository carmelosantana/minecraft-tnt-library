/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.smartbomb;

import java.util.function.BooleanSupplier;

/**
 * Whether a player may program a placed Smart Bomb, checked when the programmer opens and again when
 * it saves (the Bedrock form answers on a Netty thread long after it opened). Checks run cheapest
 * first; the protection probe — a synthetic event — only fires when everything else passes. Pure.
 */
public enum ProgramAccess {
    /** Programming is allowed. */
    OK,
    /** The block is no longer a Smart Bomb (broken or replaced). */
    GONE,
    /** The bomb is armed; a live bomb is never reprogrammed. */
    ARMED,
    /** The player lacks {@code tntlibrary.use.smartbomb}. */
    NO_PERMISSION,
    /** A protection plugin refused the player modifying this block. */
    PROTECTED;

    /**
     * @param isSmartBomb whether the block is still a Smart Bomb
     * @param armed whether it has a live watcher
     * @param permitted the player's {@code tntlibrary.use.smartbomb} check
     * @param protectionAllows the protection probe; called last, and only when needed
     */
    public static ProgramAccess check(boolean isSmartBomb, boolean armed, BooleanSupplier permitted,
            BooleanSupplier protectionAllows) {
        if (!isSmartBomb) {
            return GONE;
        }
        if (armed) {
            return ARMED;
        }
        if (!permitted.getAsBoolean()) {
            return NO_PERMISSION;
        }
        if (!protectionAllows.getAsBoolean()) {
            return PROTECTED;
        }
        return OK;
    }

    /** The action-bar text explaining a refusal; empty for {@link #OK}. */
    public String message() {
        return switch (this) {
            case OK -> "";
            case GONE -> "That Smart Bomb is gone.";
            case ARMED -> "Already armed.";
            case NO_PERMISSION -> "You don't have permission to program that bomb.";
            case PROTECTED -> "You can't program a bomb here.";
        };
    }
}
