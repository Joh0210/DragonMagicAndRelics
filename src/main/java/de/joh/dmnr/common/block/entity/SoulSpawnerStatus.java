package de.joh.dmnr.common.block.entity;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * What a Soul Spawner is doing, or why it is not working. Shown in its GUI.
 * @see SoulSpawnerBlockEntity#getStatus()
 * @author Joh0210
 */
public enum SoulSpawnerStatus {
    WORKING,
    NO_MOB,
    NO_WEAPON,
    POWERED,
    STORAGE_FULL;

    private static final SoulSpawnerStatus[] VALUES = values();

    public static @NotNull SoulSpawnerStatus byOrdinal(int ordinal) {
        return ordinal >= 0 && ordinal < VALUES.length ? VALUES[ordinal] : NO_MOB;
    }

    public @NotNull Component getText() {
        return Component.translatable("gui.dmnr.soul_spawner.status." + name().toLowerCase(Locale.ROOT));
    }
}
