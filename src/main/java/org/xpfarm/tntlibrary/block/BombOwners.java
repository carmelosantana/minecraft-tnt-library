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

import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.xpfarm.tntlibrary.core.Keys;

/**
 * Remembers who placed each bomb block, so an indirect ignition (redstone, fire, lava, a dispenser)
 * can be attributed to a responsible player for the permission and protection checks.
 *
 * <p>A placed bomb is a plain {@code note_block} with no tile entity, so the placer is stored in the
 * <em>chunk's</em> persistent data container under one key per block position, {@code
 * tnt_library:owner/<x>/<y>/<z>} (world coordinates), holding the placer's UUID string. It survives
 * restarts with the chunk. The entry is written at placement, and dropped when the bomb is broken by
 * a player or lit.
 *
 * <p>Main-thread only. The key derivation is pure and unit-tested; the PDC access needs a server.
 */
public final class BombOwners {

    private BombOwners() {}

    /** The chunk-PDC key for the bomb at world block coordinates {@code (x, y, z)}. */
    static NamespacedKey key(int x, int y, int z) {
        return new NamespacedKey(Keys.NAMESPACE, "owner/" + x + "/" + y + "/" + z);
    }

    /** Records {@code owner} as the placer of the bomb at {@code block}. */
    public static void record(Block block, UUID owner) {
        block.getChunk().getPersistentDataContainer()
                .set(key(block.getX(), block.getY(), block.getZ()), PersistentDataType.STRING,
                        owner.toString());
    }

    /** The recorded placer of the bomb at {@code block}, if any (a malformed entry reads as absent). */
    public static Optional<UUID> owner(Block block) {
        PersistentDataContainer pdc = block.getChunk().getPersistentDataContainer();
        String raw = pdc.get(key(block.getX(), block.getY(), block.getZ()), PersistentDataType.STRING);
        return parse(raw);
    }

    /** Forgets the placer of the bomb at {@code block}; a no-op when none is recorded. */
    public static void clear(Block block) {
        block.getChunk().getPersistentDataContainer()
                .remove(key(block.getX(), block.getY(), block.getZ()));
    }

    /** Parses a stored UUID string; empty for {@code null} or anything malformed. */
    static Optional<UUID> parse(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
