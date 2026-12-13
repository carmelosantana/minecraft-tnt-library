/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** A repeating task that exists only while there is work (the F-Bomb director's tick). */
final class OnDemandTickerTest {

    private final AtomicInteger started = new AtomicInteger();
    private final AtomicInteger cancelled = new AtomicInteger();
    private final OnDemandTicker ticker = new OnDemandTicker(() -> {
        started.incrementAndGet();
        return cancelled::incrementAndGet;
    });

    @Test
    void idleByDefaultSoNothingIsScheduledUntilWorkArrives() {
        assertFalse(ticker.running());
        assertEquals(0, started.get());
    }

    @Test
    void startsOnceAndStopsWhenIdle() {
        ticker.ensureRunning();
        ticker.ensureRunning();
        assertTrue(ticker.running());
        assertEquals(1, started.get(), "a second show does not schedule a second task");

        ticker.stopIfIdle(false);
        assertTrue(ticker.running(), "still busy: keep ticking");

        ticker.stopIfIdle(true);
        assertFalse(ticker.running());
        assertEquals(1, cancelled.get());

        ticker.ensureRunning();
        assertEquals(2, started.get(), "restarts for the next show");
    }

    @Test
    void stopIsSafeWhenNotRunning() {
        ticker.stop();
        ticker.stopIfIdle(true);
        assertEquals(0, cancelled.get());
    }
}
