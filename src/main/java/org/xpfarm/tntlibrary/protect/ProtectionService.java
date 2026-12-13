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

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

/**
 * The seam every bomb asks before the plugin itself changes the world or hurts an entity.
 *
 * <p>The vanilla-explosion half of a blast is protected natively: a bomb detonates through a real
 * {@link org.bukkit.entity.TNTPrimed} whose source is the responsible player, so region plugins strip
 * protected blocks from {@code EntityExplodeEvent#blockList()} themselves. This interface guards the
 * <em>other</em> half — the changes the plugin makes directly: the Water Bomb's crater fill, the White
 * Out's pull, freeze-kill and white scar, and the G-Bomb's launch.
 *
 * <p>Every question names the <b>actor</b>: the player responsible for the bomb (whoever lit it, or
 * the recorded placer for an environmental ignition). {@code actor} is {@code null} when no player can
 * be attributed; a region-aware implementation then fails closed. See {@link EventProtection} (the
 * default, which asks every installed protection plugin through synthetic cancellable events) and
 * {@link AllowAllProtection} (used when {@code protection.respect-regions: false} or {@code
 * protection.provider: none}).
 *
 * <p>Main-thread only.
 */
public interface ProtectionService {

    /**
     * Whether {@code actor} may have the plugin break or overwrite {@code block}.
     *
     * @param actor the responsible player, or {@code null} if none can be attributed
     * @param block the block in question; never {@code null}
     */
    boolean canBreak(@Nullable Player actor, Block block);

    /**
     * Whether {@code actor} may have the plugin place {@code placed} at {@code block} (a Water Bomb
     * source, a White Out scar block).
     *
     * @param actor the responsible player, or {@code null} if none can be attributed
     * @param block the cell that would change; never {@code null}
     * @param placed what would be placed there; never {@code null}
     */
    boolean canPlace(@Nullable Player actor, Block block, Material placed);

    /**
     * Whether {@code actor} may have the plugin pull, launch, freeze or kill {@code victim}.
     *
     * @param actor the responsible player, or {@code null} if none can be attributed
     * @param victim the entity that would be affected; never {@code null}
     */
    boolean canDamage(@Nullable Player actor, Entity victim);
}
