/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;

/** Only this plugin's recipes are gated, and each maps to its bomb id. */
final class CraftPermissionListenerTest {

    @Test
    void ourRecipeKeysMapToTheirBomb() {
        assertEquals(Optional.of("waterbomb"),
                CraftPermissionListener.bombIdOf(new NamespacedKey("tnt_library", "waterbomb")));
        assertEquals(Optional.of("twins_white"),
                CraftPermissionListener.bombIdOf(new NamespacedKey("tnt_library", "twins_white")));
    }

    @Test
    void otherRecipesAreIgnored() {
        assertEquals(Optional.empty(), CraftPermissionListener.bombIdOf(NamespacedKey.minecraft("tnt")));
        assertEquals(Optional.empty(),
                CraftPermissionListener.bombIdOf(new NamespacedKey("timber_blast", "waterbomb")));
        assertEquals(Optional.empty(), CraftPermissionListener.bombIdOf(null));
    }
}
