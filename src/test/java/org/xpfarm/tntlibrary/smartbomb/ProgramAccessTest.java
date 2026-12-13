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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.Test;

/** Smart Bomb programming is gated on open and on save, cheapest check first. */
final class ProgramAccessTest {

    private static final BooleanSupplier YES = () -> true;
    private static final BooleanSupplier NO = () -> false;

    @Test
    void allowedOnlyWhenEveryCheckPasses() {
        assertEquals(ProgramAccess.OK, ProgramAccess.check(true, false, YES, YES));
        assertEquals(ProgramAccess.GONE, ProgramAccess.check(false, false, YES, YES));
        assertEquals(ProgramAccess.ARMED, ProgramAccess.check(true, true, YES, YES));
        assertEquals(ProgramAccess.NO_PERMISSION, ProgramAccess.check(true, false, NO, YES));
        assertEquals(ProgramAccess.PROTECTED, ProgramAccess.check(true, false, YES, NO));
    }

    @Test
    void theProtectionProbeOnlyFiresWhenNeeded() {
        BooleanSupplier mustNotRun = () -> {
            throw new AssertionError("protection probe fired needlessly");
        };
        assertEquals(ProgramAccess.NO_PERMISSION, ProgramAccess.check(true, false, NO, mustNotRun));
        assertEquals(ProgramAccess.ARMED, ProgramAccess.check(true, true, YES, mustNotRun));
        assertEquals(ProgramAccess.GONE, ProgramAccess.check(false, false, YES, mustNotRun));
    }

    @Test
    void everyRefusalExplainsItself() {
        for (ProgramAccess access : ProgramAccess.values()) {
            assertEquals(access == ProgramAccess.OK, access.message().isEmpty(), access.name());
        }
        assertTrue(ProgramAccess.NO_PERMISSION.message().contains("permission"));
    }
}
