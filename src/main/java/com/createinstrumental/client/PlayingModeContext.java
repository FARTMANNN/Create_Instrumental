package com.createinstrumental.client;

import net.neoforged.neoforge.client.settings.IKeyConflictContext;

/**
 * Key context for instrument keys: only active in Playing Mode, and never shown as
 * conflicting with normal game keys, so J/K/L can share keys with other mods.
 */
public enum PlayingModeContext implements IKeyConflictContext {
    INSTANCE;

    @Override
    public boolean isActive() {
        return PlayingMode.isActive();
    }

    @Override
    public boolean conflicts(IKeyConflictContext other) {
        return other == this;
    }
}
