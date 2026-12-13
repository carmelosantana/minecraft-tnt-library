/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.protect;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.xpfarm.tntlibrary.config.ProtectionProvider;

/** The configured provider is no longer ignored: region checks are on unless explicitly opted out. */
final class ProtectionServicesTest {

    private final ProtectionService eventBacked = new EventProtection(
            new BukkitProbeEvents(), e -> { });

    @Test
    void everyRegionProviderSelectsTheEventBackedService() {
        for (ProtectionProvider provider : new ProtectionProvider[] {
                ProtectionProvider.AUTO, ProtectionProvider.WORLDGUARD, ProtectionProvider.GRIEFPREVENTION}) {
            assertSame(eventBacked, ProtectionServices.select(true, provider, () -> eventBacked));
        }
    }

    @Test
    void respectRegionsFalseAllowsEverything() {
        assertInstanceOf(AllowAllProtection.class,
                ProtectionServices.select(false, ProtectionProvider.AUTO, () -> eventBacked));
    }

    @Test
    void providerNoneAllowsEverything() {
        assertInstanceOf(AllowAllProtection.class,
                ProtectionServices.select(true, ProtectionProvider.NONE, () -> eventBacked));
    }
}
