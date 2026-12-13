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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.junit.jupiter.api.Test;

/** The event-backed protection seam: cancellation denies, no actor fails closed, probes are flagged. */
final class EventProtectionTest {

    /** A minimal cancellable event standing in for the real Bukkit ones. */
    private static final class ProbeEvent extends Event implements Cancellable {
        private static final HandlerList HANDLERS = new HandlerList();
        final String kind;
        private boolean cancelled;

        ProbeEvent(String kind) {
            this.kind = kind;
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        @Override
        public void setCancelled(boolean cancel) {
            this.cancelled = cancel;
        }

        @Override
        public HandlerList getHandlers() {
            return HANDLERS;
        }

        public static HandlerList getHandlerList() {
            return HANDLERS;
        }
    }

    private static final EventProtection.ProbeEvents EVENTS = new EventProtection.ProbeEvents() {
        @Override
        public Cancellable breakEvent(Player actor, Block block) {
            return new ProbeEvent("break");
        }

        @Override
        public Cancellable placeEvent(Player actor, Block block, Material placed) {
            return new ProbeEvent("place:" + placed);
        }

        @Override
        public Cancellable damageEvent(Player actor, Entity victim) {
            return new ProbeEvent("damage");
        }
    };

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, args) -> switch (method.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> type.getSimpleName() + "-stub";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private final Player actor = stub(Player.class);
    private final Block block = stub(Block.class);
    private final Entity victim = stub(Entity.class);

    @Test
    void anUncancelledProbeAllows() {
        List<String> fired = new ArrayList<>();
        EventProtection protection = new EventProtection(EVENTS, e -> fired.add(((ProbeEvent) e).kind));

        assertTrue(protection.canBreak(actor, block));
        assertTrue(protection.canPlace(actor, block, Material.WATER));
        assertTrue(protection.canDamage(actor, victim));
        assertEquals(List.of("break", "place:WATER", "damage"), fired);
    }

    @Test
    void aProtectionPluginCancellingTheProbeDenies() {
        EventProtection protection =
                new EventProtection(EVENTS, e -> ((Cancellable) e).setCancelled(true));

        assertFalse(protection.canBreak(actor, block));
        assertFalse(protection.canPlace(actor, block, Material.WHITE_CONCRETE));
        assertFalse(protection.canDamage(actor, victim));
    }

    @Test
    void noAttributablePlayerFailsClosedWithoutFiringAnything() {
        List<Event> fired = new ArrayList<>();
        EventProtection protection = new EventProtection(EVENTS, fired::add);

        assertFalse(protection.canBreak(null, block));
        assertFalse(protection.canPlace(null, block, Material.WATER));
        assertFalse(protection.canDamage(null, victim));
        assertTrue(fired.isEmpty());
    }

    @Test
    void theActorAffectingThemselvesNeedsNoProbe() {
        List<Event> fired = new ArrayList<>();
        EventProtection protection = new EventProtection(EVENTS, fired::add);

        assertTrue(protection.canDamage(actor, actor));
        assertTrue(fired.isEmpty());
    }

    @Test
    void ourOwnListenersCanTellAProbeFromARealEvent() {
        List<Boolean> seen = new ArrayList<>();
        EventProtection protection = new EventProtection(EVENTS, e -> seen.add(EventProtection.isProbing()));

        assertFalse(EventProtection.isProbing());
        protection.canBreak(actor, block);
        assertEquals(List.of(true), seen);
        assertFalse(EventProtection.isProbing(), "flag cleared after the probe");
    }

    @Test
    void aListenerThrowingOnTheProbeDeniesAndClearsTheFlag() {
        EventProtection protection = new EventProtection(EVENTS, e -> {
            throw new IllegalStateException("boom");
        });

        assertFalse(protection.canPlace(actor, block, Material.WATER));
        assertFalse(EventProtection.isProbing());
    }
}
