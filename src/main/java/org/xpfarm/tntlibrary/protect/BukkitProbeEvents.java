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
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * The live {@link EventProtection.ProbeEvents}: real Bukkit events, built exactly as a player's own
 * break, place or explosion damage would be, so a protection plugin judges them the same way. A probe
 * break event never drops items or XP. Needs a running server; verified at the runtime gate.
 */
public final class BukkitProbeEvents implements EventProtection.ProbeEvents {

    /** Nominal damage carried by a damage probe; protection plugins judge the actor/victim pair. */
    private static final double PROBE_DAMAGE = 1.0;

    @Override
    public Cancellable breakEvent(Player actor, Block block) {
        BlockBreakEvent event = new BlockBreakEvent(block, actor);
        event.setDropItems(false);
        event.setExpToDrop(0);
        return event;
    }

    @Override
    public Cancellable placeEvent(Player actor, Block block, Material placed) {
        Material item = placed == Material.WATER ? Material.WATER_BUCKET
                : placed.isItem() ? placed : Material.STONE;
        Block against = block.getRelative(org.bukkit.block.BlockFace.DOWN);
        return new BlockPlaceEvent(block, block.getState(), against, ItemStack.of(item), actor, true,
                EquipmentSlot.HAND);
    }

    @Override
    public Cancellable damageEvent(Player actor, Entity victim) {
        DamageSource source = DamageSource.builder(DamageType.PLAYER_EXPLOSION)
                .withCausingEntity(actor)
                .withDirectEntity(actor)
                .build();
        return new EntityDamageByEntityEvent(actor, victim,
                EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, source, PROBE_DAMAGE);
    }
}
