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
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

/**
 * The default, dependency-free {@link ProtectionService}: it asks every installed protection plugin
 * (WorldGuard, GriefPrevention, Lands, Towny, ...) by firing a synthetic, cancellable event as the
 * responsible player and treating cancellation as "denied".
 *
 * <ul>
 *   <li>{@link #canBreak} fires a {@code BlockBreakEvent} as the actor.</li>
 *   <li>{@link #canPlace} fires a {@code BlockPlaceEvent} as the actor.</li>
 *   <li>{@link #canDamage} fires an {@code EntityDamageByEntityEvent} with the actor as damager.</li>
 * </ul>
 *
 * <p>The events are only ever <em>called</em>, never acted on: no block changes and no damage is
 * dealt by the probe itself. While a probe is in flight {@link #isProbing()} is {@code true}, so this
 * plugin's own block listeners can ignore the synthetic event (they must not, say, disarm a Smart Bomb
 * because a probe "broke" it).
 *
 * <p><b>Fail closed.</b> With no attributable player ({@code actor == null}) every check answers
 * {@code false}: a region-sensitive effect that nobody can be held responsible for does not happen.
 * A listener that throws while handling a probe also counts as a denial. An actor affecting
 * themselves ({@code victim == actor}) is always allowed without an event.
 *
 * <p>Main-thread only (the probe counter is a plain static).
 */
public final class EventProtection implements ProtectionService {

    /** Builds the three synthetic events; split out so the decision logic is testable headlessly. */
    public interface ProbeEvents {

        /** A cancellable block-break event for {@code actor} breaking {@code block}. */
        Cancellable breakEvent(Player actor, Block block);

        /** A cancellable block-place event for {@code actor} placing {@code placed} at {@code block}. */
        Cancellable placeEvent(Player actor, Block block, Material placed);

        /** A cancellable entity-damage event with {@code actor} as damager and {@code victim} as target. */
        Cancellable damageEvent(Player actor, Entity victim);
    }

    /** Nesting depth of in-flight probes; {@code > 0} while a synthetic event is being called. */
    private static int probing;

    private final ProbeEvents events;
    private final Consumer<Event> caller;

    /**
     * @param events builds the synthetic events; never {@code null}
     * @param caller dispatches an event to every listener, normally {@code PluginManager::callEvent};
     *     never {@code null}
     */
    public EventProtection(ProbeEvents events, Consumer<Event> caller) {
        this.events = Objects.requireNonNull(events, "events");
        this.caller = Objects.requireNonNull(caller, "caller");
    }

    /**
     * Whether a synthetic protection probe is being dispatched right now. This plugin's own {@code
     * BlockBreakEvent}/{@code BlockPlaceEvent} handlers return early when this is {@code true}.
     */
    public static boolean isProbing() {
        return probing > 0;
    }

    @Override
    public boolean canBreak(@Nullable Player actor, Block block) {
        if (actor == null) {
            return false;
        }
        return probe(() -> events.breakEvent(actor, block));
    }

    @Override
    public boolean canPlace(@Nullable Player actor, Block block, Material placed) {
        if (actor == null) {
            return false;
        }
        return probe(() -> events.placeEvent(actor, block, placed));
    }

    @Override
    public boolean canDamage(@Nullable Player actor, Entity victim) {
        if (actor == null) {
            return false;
        }
        if (actor.equals(victim)) {
            return true; // a player's own bomb affecting themselves is never a region question
        }
        return probe(() -> events.damageEvent(actor, victim));
    }

    private boolean probe(java.util.function.Supplier<Cancellable> build) {
        probing++;
        try {
            Cancellable event = build.get();
            caller.accept((Event) event);
            return !event.isCancelled();
        } catch (RuntimeException e) {
            return false; // a listener blew up on the probe: fail closed
        } finally {
            probing--;
        }
    }
}
