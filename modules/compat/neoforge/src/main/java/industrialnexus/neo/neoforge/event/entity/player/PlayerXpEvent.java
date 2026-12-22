/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.event.entity.player;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import industrialnexus.neo.bus.api.ICancellableEvent;
import industrialnexus.neo.neoforge.common.NeoForge;

/**
 * Base class of events involving player experience.
 * <p>
 * 
 * @see PlayerXpEvent.PickupXp
 * @see PlayerXpEvent.XpChange
 * @see PlayerXpEvent.LevelChange
 */
public abstract class PlayerXpEvent extends PlayerEvent {
    public PlayerXpEvent(Player player) {
        super(player);
    }

    /**
     * This event is fired after the player collides with an experience orb, but before the player has been given the experience.
     * <p>
     * It can be cancelled, and no further processing will be done.
     * <p>
     * This event is fired on the {@link NeoForge#EVENT_BUS}.
     */
    public static class PickupXp extends PlayerXpEvent implements ICancellableEvent {
        private final ExperienceOrb orb;

        public PickupXp(Player player, ExperienceOrb orb) {
            super(player);
            this.orb = orb;
        }

        public ExperienceOrb getOrb() {
            return orb;
        }
    }

    /**
     * This event is fired when the player's experience changes through the {@link Player#giveExperiencePoints(int)} method.
     * <p>
     * It can be cancelled, and no further processing will be done.
     * <p>
     * This event is fired on the {@link NeoForge#EVENT_BUS}.
     */
    public static class XpChange extends PlayerXpEvent implements ICancellableEvent {
        private int amount;

        public XpChange(Player player, int amount) {
            super(player);
            this.amount = amount;
        }

        public int getAmount() {
            return this.amount;
        }

        public void setAmount(int amount) {
            this.amount = amount;
        }
    }

    /**
     * This event is fired when the player's experience level changes through the {@link Player#giveExperienceLevels(int)} method.
     * <p>
     * It can be cancelled, and no further processing will be done.
     * <p>
     * This event is fired on the {@link NeoForge#EVENT_BUS}.
     */
    public static class LevelChange extends PlayerXpEvent implements ICancellableEvent {
        private int levels;

        public LevelChange(Player player, int levels) {
            super(player);
            this.levels = levels;
        }

        public int getLevels() {
            return this.levels;
        }

        public void setLevels(int levels) {
            this.levels = levels;
        }
    }
}
