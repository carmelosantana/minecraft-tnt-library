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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

/** The environmental-ignition policy: who may light a bomb when no player is at hand. */
final class EnvironmentalIgnitionTest {

    private static final Logger LOG = Logger.getLogger(EnvironmentalIgnitionTest.class.getName());

    @Test
    void ownerPolicyNeedsARecordedPlacerWhoStillHasPermission() {
        assertFalse(EnvironmentalIgnition.OWNER.allows(false, null), "unknown placer");
        assertTrue(EnvironmentalIgnition.OWNER.allows(true, null), "offline placer had permission");
        assertTrue(EnvironmentalIgnition.OWNER.allows(true, true));
        assertFalse(EnvironmentalIgnition.OWNER.allows(true, false), "placer lost permission");
    }

    @Test
    void alwaysAndNever() {
        assertTrue(EnvironmentalIgnition.ALWAYS.allows(false, null));
        assertFalse(EnvironmentalIgnition.NEVER.allows(true, true));
    }

    @Test
    void parsesCaseInsensitivelyAndDefaultsToOwner() {
        YamlConfiguration yaml = new YamlConfiguration();
        assertEquals(EnvironmentalIgnition.OWNER, EnvironmentalIgnition.from(yaml, "k", LOG));
        yaml.set("k", "ALWAYS");
        assertEquals(EnvironmentalIgnition.ALWAYS, EnvironmentalIgnition.from(yaml, "k", LOG));
        yaml.set("k", "never");
        assertEquals(EnvironmentalIgnition.NEVER, EnvironmentalIgnition.from(yaml, "k", LOG));
        yaml.set("k", "banana");
        assertEquals(EnvironmentalIgnition.OWNER, EnvironmentalIgnition.from(yaml, "k", LOG));
    }

    @Test
    void shippedConfigDefaultsToOwner() throws Exception {
        YamlConfiguration shipped = new YamlConfiguration();
        try (var in = getClass().getResourceAsStream("/config.yml")) {
            shipped.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        }
        assertEquals(EnvironmentalIgnition.OWNER, EnvironmentalIgnition.from(
                shipped, "protection.environmental-ignition", LOG));
        assertEquals("owner", shipped.getString("protection.environmental-ignition"));
    }
}
