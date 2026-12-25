package com.fetextfx.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Iron's Spellbooks の画面で、Fantasy Ending のスペルかどうかを判定する。 */
public final class SpellNames {
    public static final String PREFIX = "spell.fantasy_ending.";

    private SpellNames() {
    }

    public static boolean isFantasyEnding(Component name) {
        return name.getContents() instanceof TranslatableContents contents && contents.getKey().startsWith(PREFIX);
    }
}
