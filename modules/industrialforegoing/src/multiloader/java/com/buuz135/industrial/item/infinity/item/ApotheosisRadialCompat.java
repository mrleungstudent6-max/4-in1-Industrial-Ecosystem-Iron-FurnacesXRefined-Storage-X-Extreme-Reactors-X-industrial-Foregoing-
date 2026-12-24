package com.buuz135.industrial.item.infinity.item;

import net.minecraft.world.entity.player.Player;

/** Apotheosis only exists for NeoForge. */
final class ApotheosisRadialCompat {
    private ApotheosisRadialCompat() {}

    static Runnable suppressRadialMining(Player player) { return () -> {}; }
}
