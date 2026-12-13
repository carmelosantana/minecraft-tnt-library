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

import java.util.Objects;
import java.util.function.Supplier;
import org.xpfarm.tntlibrary.config.ProtectionProvider;

/** Chooses the {@link ProtectionService} for a config snapshot. Pure; unit-tested. */
public final class ProtectionServices {

    private ProtectionServices() {}

    /**
     * {@link AllowAllProtection} when {@code respectRegions} is {@code false} or the provider is
     * {@link ProtectionProvider#NONE}; otherwise the event-backed service from {@code eventBacked}.
     * {@code auto}, {@code worldguard} and {@code griefprevention} all select the event-backed
     * service: it honours whichever protection plugin is installed, with no compile dependency.
     */
    public static ProtectionService select(boolean respectRegions, ProtectionProvider provider,
            Supplier<? extends ProtectionService> eventBacked) {
        Objects.requireNonNull(eventBacked, "eventBacked");
        if (!respectRegions || provider == ProtectionProvider.NONE) {
            return new AllowAllProtection();
        }
        return eventBacked.get();
    }
}
