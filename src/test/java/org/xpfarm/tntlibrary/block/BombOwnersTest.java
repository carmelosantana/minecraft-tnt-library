/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** The placer record's chunk-PDC key and value parsing. */
final class BombOwnersTest {

    @Test
    void keyIsPerBlockAndValidForNegativeCoordinates() {
        assertEquals("tnt_library:owner/-12/64/300", BombOwners.key(-12, 64, 300).toString());
        assertEquals("tnt_library:owner/0/-64/-1", BombOwners.key(0, -64, -1).toString());
        assertNotEquals(BombOwners.key(1, 2, 3), BombOwners.key(3, 2, 1));
    }

    @Test
    void parsesAStoredUuidAndRejectsJunk() {
        UUID id = UUID.randomUUID();
        assertEquals(Optional.of(id), BombOwners.parse(id.toString()));
        assertEquals(Optional.empty(), BombOwners.parse(null));
        assertEquals(Optional.empty(), BombOwners.parse("not-a-uuid"));
    }
}
