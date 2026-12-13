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

import java.util.Objects;
import java.util.function.Supplier;

/**
 * A repeating task that only exists while there is work: {@link #ensureRunning()} starts it when the
 * first active object appears, {@link #stopIfIdle(boolean)} cancels it as soon as the last one goes,
 * so an idle server pays nothing — no scheduler slot, no per-tick allocation. Main-thread only. Pure
 * (the scheduler is injected), so the start/stop contract is unit-tested.
 */
public final class OnDemandTicker {

    /** A cancellable handle to the scheduled task, e.g. {@code BukkitTask::cancel}. */
    @FunctionalInterface
    public interface Handle {
        void cancel();
    }

    private final Supplier<Handle> starter;
    private Handle handle;

    /** @param starter schedules the repeating task and returns its handle; never {@code null} */
    public OnDemandTicker(Supplier<Handle> starter) {
        this.starter = Objects.requireNonNull(starter, "starter");
    }

    /** Starts the task if it is not already running. */
    public void ensureRunning() {
        if (handle == null) {
            handle = starter.get();
        }
    }

    /** Cancels the task when {@code idle} (nothing left to tick); otherwise leaves it running. */
    public void stopIfIdle(boolean idle) {
        if (idle) {
            stop();
        }
    }

    /** Cancels the task unconditionally, if running. */
    public void stop() {
        if (handle != null) {
            Handle running = handle;
            handle = null;
            running.cancel();
        }
    }

    /** Whether the task is currently scheduled. */
    public boolean running() {
        return handle != null;
    }
}
