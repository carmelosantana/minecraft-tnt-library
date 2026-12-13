/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.config;

import java.util.Locale;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

/**
 * Policy for a bomb lit with no player at hand — redstone, fire or lava spread, a dispenser — read
 * from {@code protection.environmental-ignition}.
 *
 * <ul>
 *   <li>{@link #OWNER} (default): allowed only when the bomb's placer is recorded and, if they are
 *       online, still holds {@code tntlibrary.use.<bomb>}. The placer then becomes the responsible
 *       player for the detonation's protection checks. A bomb with no recorded placer (placed before
 *       this version) can still be lit with flint &amp; steel by a permitted player.</li>
 *   <li>{@link #ALWAYS}: any environmental trigger lights any bomb (the pre-0.5 behaviour).</li>
 *   <li>{@link #NEVER}: only a player with flint &amp; steel can light a bomb.</li>
 * </ul>
 */
public enum EnvironmentalIgnition {
    OWNER,
    ALWAYS,
    NEVER;

    /**
     * Whether an environmental trigger may light a bomb under this policy.
     *
     * @param ownerRecorded whether the bomb's placer is known
     * @param ownerPermitted the online placer's current permission, or {@code null} when the placer is
     *     offline (they held the permission when they placed it)
     */
    public boolean allows(boolean ownerRecorded, @Nullable Boolean ownerPermitted) {
        return switch (this) {
            case ALWAYS -> true;
            case NEVER -> false;
            case OWNER -> ownerRecorded && (ownerPermitted == null || ownerPermitted);
        };
    }

    /**
     * Reads the policy at {@code key}, case-insensitively, never throwing. Absent or blank yields
     * {@link #OWNER}; an unrecognised value yields {@link #OWNER} with a WARNING naming the key.
     */
    public static EnvironmentalIgnition from(ConfigurationSection root, String key, Logger logger) {
        Object raw = root.get(key, null);
        if (raw == null || raw instanceof ConfigurationSection) {
            return OWNER;
        }
        String normalised = raw.toString().trim().toLowerCase(Locale.ROOT);
        if (normalised.isEmpty()) {
            return OWNER;
        }
        for (EnvironmentalIgnition value : values()) {
            if (value.name().toLowerCase(Locale.ROOT).equals(normalised)) {
                return value;
            }
        }
        logger.warning(key + " is '" + raw + "' but must be one of owner, always, never "
                + "(case-insensitive); falling back to owner.");
        return OWNER;
    }
}
