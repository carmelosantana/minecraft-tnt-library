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
 * A {@link ProtectionService} that permits everything. Selected only when the operator opted out of
 * region checks ({@code protection.respect-regions: false} or {@code protection.provider: none}); the
 * default is {@link EventProtection}. Stateless, so one instance can be shared.
 */
public final class AllowAllProtection implements ProtectionService {

    @Override
    public boolean canBreak(@Nullable Player actor, Block block) {
        return true;
    }

    @Override
    public boolean canPlace(@Nullable Player actor, Block block, Material placed) {
        return true;
    }

    @Override
    public boolean canDamage(@Nullable Player actor, Entity victim) {
        return true;
    }
}
