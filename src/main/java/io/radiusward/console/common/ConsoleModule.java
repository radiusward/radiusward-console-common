/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

/**
 * A module of the console: a set of pages with an entry in the navigation. A module is a CDI bean in a jar the console
 * is built with; {@code console.modules.<id>.enabled=false} switches it off at run time: its entry disappears and its
 * pages answer 404.
 */
public interface ConsoleModule {

    /** Lower-case letters, digits and hyphens; names the module in {@code console.modules.<id>.enabled}. */
    String id();

    /** The navigation entry. */
    String label();

    /** Where its pages are, e.g. {@code /analytics}; every page of the module is this path or below it. */
    String path();

    /** The lowest role ({@link Roles}) that sees the module; its pages still check their own roles. */
    String role();

    /** The navigation groups, in the order they are shown; a module in another group comes after them. */
    java.util.List<String> GROUPS = java.util.List.of("Monitor", "Guest Wi‑Fi", "Network", "Admin");

    /** The navigation group the entry is listed under, one of {@link #GROUPS} (or a module's own, listed after them). */
    default String group() {
        return "Monitor";
    }

    /** The entry's icon, a name from {@link NavIcons#names()}. */
    default String icon() {
        return "module";
    }

    /**
     * Whether an admin may switch it off (Settings → Modules). Core pages (the team, the audit log, the settings
     * themselves) answer {@code false}: switched off, they could lock admins out or hide what was done.
     */
    default boolean switchable() {
        return true;
    }

    /** Position in the navigation, lowest first; modules with the same order go by label. */
    default int order() {
        return 100;
    }
}
