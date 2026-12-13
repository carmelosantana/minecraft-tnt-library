/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.listener;

import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.Recipe;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.jetbrains.annotations.Nullable;
import org.xpfarm.tntlibrary.command.Permissions;
import org.xpfarm.tntlibrary.core.Keys;

/**
 * Enforces {@code tntlibrary.use.<bomb>} on crafting. Bomb recipes are registered for everyone (a
 * recipe cannot be per-player), so this listener gates them by recipe key:
 *
 * <ul>
 *   <li>{@link PrepareItemCraftEvent}: a player without the node sees no result in the grid.</li>
 *   <li>{@link CraftItemEvent}: the craft itself is cancelled too (a client can race the preview).</li>
 *   <li>{@link CrafterCraftEvent}: an auto-crafter has no player to check, so it may only make a bomb
 *       whose node is granted to everyone by default ({@code default: true}).</li>
 * </ul>
 *
 * <p>Cheap exit first: any recipe outside the {@code tnt_library} namespace returns immediately.
 */
public final class CraftPermissionListener implements Listener {

    /** The bomb id a recipe crafts, when it is one of ours ({@code tnt_library:<id>}). Pure. */
    static Optional<String> bombIdOf(@Nullable NamespacedKey key) {
        if (key == null || !Keys.NAMESPACE.equals(key.getNamespace())) {
            return Optional.empty();
        }
        return Optional.of(key.getKey());
    }

    private static Optional<String> bombIdOf(@Nullable Recipe recipe) {
        return recipe instanceof Keyed keyed ? bombIdOf(keyed.getKey()) : Optional.empty();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPrepare(PrepareItemCraftEvent event) {
        Optional<String> bombId = bombIdOf(event.getRecipe());
        if (bombId.isEmpty()) {
            return;
        }
        HumanEntity viewer = event.getView().getPlayer();
        if (!viewer.hasPermission(Permissions.use(bombId.get()))) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        Optional<String> bombId = bombIdOf(event.getRecipe());
        if (bombId.isEmpty()) {
            return;
        }
        HumanEntity crafter = event.getWhoClicked();
        if (!crafter.hasPermission(Permissions.use(bombId.get()))) {
            event.setCancelled(true);
            crafter.sendActionBar(Component.text("You don't have permission to craft that bomb.",
                    NamedTextColor.RED));
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCrafter(CrafterCraftEvent event) {
        Optional<String> bombId = bombIdOf(event.getRecipe());
        if (bombId.isEmpty()) {
            return;
        }
        Permission node = Bukkit.getPluginManager().getPermission(Permissions.use(bombId.get()));
        if (node == null || node.getDefault() != PermissionDefault.TRUE) {
            event.setCancelled(true);
        }
    }
}
