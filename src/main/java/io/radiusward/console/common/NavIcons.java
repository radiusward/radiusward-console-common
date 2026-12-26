/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import io.quarkus.qute.RawString;
import java.util.Map;
import java.util.Set;

/**
 * The navigation's icons, 16 px line icons drawn in {@code currentColor}, so they follow the entry's colour and the
 * theme. A module names one with {@link ConsoleModule#icon()}; the console refuses to start on a name not here.
 */
public final class NavIcons {

    private static final String S = " stroke=\"currentColor\" stroke-width=\"1.8\" fill=\"none\"";
    private static final String R = " stroke-linecap=\"round\"";
    private static final String J = " stroke-linejoin=\"round\"";

    private static final Map<String, String> PATHS = Map.ofEntries(
            Map.entry("overview", "<path fill=\"currentColor\" d=\"M3 13h8V3H3zm0 8h8v-6H3zm10 0h8V11h-8zm0-18v6h8V3z\"/>"),
            Map.entry("sessions", "<path d=\"M4 6h16M4 12h16M4 18h10\"" + S + R + "/>"),
            Map.entry("logins", "<path d=\"M10 17l5-5-5-5M15 12H3M14 3h5a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-5\"" + S + R + J + "/>"),
            Map.entry("traces", "<circle cx=\"5\" cy=\"5\" r=\"2.2\"" + S + "/><circle cx=\"19\" cy=\"19\" r=\"2.2\"" + S
                    + "/><path d=\"M7.5 5H15a3.5 3.5 0 0 1 0 7H9a3.5 3.5 0 0 0 0 7h7.5\"" + S + R + "/>"),
            Map.entry("accounting", "<path d=\"M5 3h14v18l-3-2-2 2-2-2-2 2-2-2-3 2z\"" + S + J + "/>"),
            Map.entry("analytics", "<path d=\"M4 20V10m6 10V4m6 16v-7m4 7H2\"" + S + R + "/>"),
            Map.entry("portal", "<rect x=\"5\" y=\"2\" width=\"14\" height=\"20\" rx=\"2.5\"" + S + "/><path d=\"M9 18h6\"" + S + R + "/>"),
            Map.entry("voucher", "<path d=\"M3 8a2 2 0 0 0 0 4 2 2 0 0 0 0 4v2h18v-2a2 2 0 0 1 0-4 2 2 0 0 1 0-4V6H3z\"" + S + J + "/>"),
            Map.entry("guest", "<circle cx=\"12\" cy=\"7\" r=\"3.5\"" + S + "/><path d=\"M5 21v-1a7 7 0 0 1 14 0v1M3 3l3 3M21 3l-3 3\"" + S + R + "/>"),
            Map.entry("vserver", "<rect x=\"3\" y=\"3\" width=\"8\" height=\"8\" rx=\"1.5\"" + S + "/><rect x=\"13\" y=\"3\" width=\"8\" height=\"8\" rx=\"1.5\"" + S
                    + "/><rect x=\"3\" y=\"13\" width=\"8\" height=\"8\" rx=\"1.5\"" + S + "/><rect x=\"13\" y=\"13\" width=\"8\" height=\"8\" rx=\"1.5\"" + S + "/>"),
            Map.entry("people", "<circle cx=\"12\" cy=\"8\" r=\"4\"" + S + "/><path d=\"M4 21a8 8 0 0 1 16 0\"" + S + R + "/>"),
            Map.entry("nas", "<rect x=\"3\" y=\"4\" width=\"18\" height=\"6\" rx=\"1.5\"" + S + "/><rect x=\"3\" y=\"14\" width=\"18\" height=\"6\" rx=\"1.5\"" + S + "/>"),
            Map.entry("cert", "<rect x=\"3\" y=\"4\" width=\"18\" height=\"13\" rx=\"2\"" + S + "/><circle cx=\"16\" cy=\"17\" r=\"3\" stroke=\"currentColor\""
                    + " stroke-width=\"1.8\" fill=\"var(--surface)\"/><path d=\"M7 9h7M7 12h4\" stroke=\"currentColor\" stroke-width=\"1.8\"" + R + "/>"),
            Map.entry("realm", "<circle cx=\"12\" cy=\"12\" r=\"9\"" + S + "/><path d=\"M3 12h18M12 3c3 3.5 3 14.5 0 18M12 3c-3 3.5-3 14.5 0 18\"" + S + "/>"),
            Map.entry("tacacs", "<path d=\"M4 17l6-5-6-5m8 12h8\"" + S + R + J + "/>"),
            Map.entry("team", "<circle cx=\"9\" cy=\"8\" r=\"3.5\"" + S + "/><path d=\"M2.5 20a6.5 6.5 0 0 1 13 0M16 4.5a3.5 3.5 0 0 1 0 7M18 14.5a6.5 6.5 0 0 1 3.5 5.5\""
                    + S + R + "/>"),
            Map.entry("audit", "<path d=\"M12 3 4 6v6c0 4.5 3.4 8.3 8 9 4.6-.7 8-4.5 8-9V6z\"" + S + J + "/><path d=\"m9 12 2 2 4-4\"" + S + R + "/>"),
            Map.entry("settings", "<circle cx=\"12\" cy=\"12\" r=\"3\"" + S + "/><path d=\"M12 2v3m0 14v3M2 12h3m14 0h3M4.9 4.9 7 7m10 10 2.1 2.1M4.9 19.1 7 17M17 7l2.1-2.1\""
                    + " stroke=\"currentColor\" stroke-width=\"1.8\"" + R + "/>"),
            Map.entry("module", "<rect x=\"4\" y=\"4\" width=\"16\" height=\"16\" rx=\"3\"" + S + "/>"));

    private NavIcons() {}

    /** The icon names a module may use. */
    public static Set<String> names() {
        return PATHS.keySet();
    }

    /** The icon as inline SVG, hidden from screen readers (the entry's label says what it is). */
    public static RawString svg(String name) {
        String paths = PATHS.getOrDefault(name, PATHS.get("module"));
        return new RawString("<svg class=\"icon\" width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" aria-hidden=\"true\">" + paths + "</svg>");
    }
}
