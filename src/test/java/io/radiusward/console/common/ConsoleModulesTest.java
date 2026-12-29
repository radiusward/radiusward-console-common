/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ConsoleModulesTest {

    @Inject
    ConsoleModules modules;

    @Inject
    @Location("page")
    Template page;

    @Test
    void switchedOffModulesAreLeftOutInOrder() {
        assertEquals(List.of("reports", "operators"), modules.enabled().stream().map(ConsoleModule::id).toList());
        assertTrue(modules.isDisabledPath("/billing"));
        assertTrue(modules.isDisabledPath("/billing/invoices"));
        assertFalse(modules.isDisabledPath("/billingx"));
        assertFalse(modules.isDisabledPath("/reports"));
    }

    @Test
    @TestSecurity(user = "vera", roles = Roles.VIEWER)
    void aViewerSeesOnlyTheModulesForViewers() {
        assertEquals(List.of("reports"), modules.visible().stream().map(ConsoleModule::id).toList());
        String html = page.render();
        assertTrue(html.contains("<a href=\"/reports\"><svg class=\"icon\""), html);
        assertTrue(html.contains("<span>Reports</span></a>"), html);
        assertFalse(html.contains(">Admin</div>"), "a viewer has no Admin group: " + html);
        assertFalse(html.contains("/operators"), html);
        assertFalse(html.contains("/billing"), html);
        assertTrue(html.contains("href=\"/account\""), html);
        assertTrue(html.contains("vera <span class=\"badge accent\">viewer</span>"), html);
        assertTrue(html.contains("action=\"/logout\""), html);
    }

    @Test
    void nobodyLoggedInHasNoLogOutButton() {
        assertFalse(page.render().contains("/logout"));
    }

    @Test
    @TestSecurity(user = "ada", roles = {Roles.ADMIN, Roles.VIEWER})
    void anAdminSeesTheAdminModulesToo() {
        assertEquals(List.of("reports", "operators"), modules.visible().stream().map(ConsoleModule::id).toList());
    }

    @Test
    void aSettingForAModuleThatDoesNotExistIsFound() {
        assertEquals(
                Set.of("anlytics"),
                ConsoleModules.unknownIds(
                        Set.of("analytics"),
                        List.of("console.modules.analytics.enabled", "console.modules.anlytics.enabled",
                                "console.title", "console.modules..enabled")));
    }

    @Test
    @TestSecurity(user = "ada", roles = {Roles.ADMIN, Roles.VIEWER})
    void theNavigationIsGroupedMonitorFirstTheKnownGroupsInOrderThenOthers() {
        assertEquals(List.of("Monitor", "Admin", "Reporting"), modules.groups().stream().map(ConsoleModules.Group::name).toList(),
                "Monitor always (it holds Overview), empty known groups left out, a module's own group after the known ones");
        String html = page.render();
        int monitor = html.indexOf(">Monitor</div>");
        int overview = html.indexOf("<span>Overview</span>");
        int admin = html.indexOf(">Admin</div>");
        int team = html.indexOf("<span>Operators</span>");
        int reporting = html.indexOf(">Reporting</div>");
        assertTrue(monitor >= 0 && monitor < overview && overview < admin && admin < team && team < reporting, html);
        assertTrue(html.contains("<svg class=\"icon\" width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" aria-hidden=\"true\">"),
                "icons are decoration; the label names the entry");
    }

    @Test
    void everyIconIsDrawnAndAnUnknownNameFallsBackToThePlainOne() {
        for (String name : NavIcons.names()) {
            assertTrue(NavIcons.svg(name).getValue().contains("<path") || NavIcons.svg(name).getValue().contains("<rect")
                    || NavIcons.svg(name).getValue().contains("<circle"), name);
        }
        assertEquals(NavIcons.svg("module").getValue(), NavIcons.svg("no-such-icon").getValue());
    }

    /** What the console says when it refuses to start with these modules. */
    private static String refusal(ConsoleModule... modules) {
        return assertThrows(IllegalStateException.class,
                () -> new ConsoleModules(List.of(modules), ConfigProvider.getConfig(), null, (ModuleSwitches) null)).getMessage();
    }

    @Test
    void aModuleThatIsNotDeclaredProperlyStopsTheStart() {
        for (String id : List.of("", "Maps", "my maps", "-maps", "maps-", "my--maps")) {
            assertTrue(refusal(module(id, "/maps", true)).startsWith("console module id '" + id + "' must be lower-case letters"), id);
        }
        for (String path : List.of("", "/", "maps", "/maps/")) {
            assertEquals("console module maps: path '" + path + "' must start with / and not end with it",
                    refusal(module("maps", path, true)));
        }
        assertTrue(refusal(shown("globe", "Monitor")).startsWith("console module maps: no icon named 'globe'; there are accounting, "));
        assertEquals("console module maps: a navigation group is needed", refusal(shown("module", null)));
        assertEquals("console module maps: a navigation group is needed", refusal(shown("module", " ")));
    }

    @Test
    void anIdOfAnyLengthIsChecked() {
        String id = "a" + "-b".repeat(100_000) + "-"; // a pattern that goes back over its input runs out of stack here
        assertTrue(refusal(module(id, "/maps", true)).contains("must be lower-case letters"));
    }

    @Test
    void twoModulesInOnePlaceStopTheStart() {
        String sameId = refusal(module("maps", "/maps", true), module("maps", "/plans", true));
        assertTrue(sameId.startsWith("two console modules named maps: "), sameId);
        assertEquals("console modules maps and plans both serve /maps",
                refusal(module("maps", "/maps", true), module("plans", "/maps", true)));
    }

    @Test
    void aSettingForAModuleThatDoesNotExistStopsTheStart() {
        assertEquals("console.modules: no module named billing; the console has maps, plans", // billing: the test configuration
                refusal(module("plans", "/plans", true), module("maps", "/maps", true)));
        assertEquals("console.modules: no module named billing; the console has none", refusal());
    }

    @Test
    void theSettingsBeanSwitchesAModuleOff() {
        assertTrue(modules.isDisabledPath("/archive"), "off in TestModules.Saved");
    }

    @Test
    void settingsDecideForSwitchableModulesOnlyAndOnlyAtStart() {
        ConsoleModule maps = module("maps", "/maps", true);
        ConsoleModule core = module("core", "/core", false);
        ConsoleModule billing = module("billing", "/billing", true); // the test configuration switches it off
        java.util.Map<String, Boolean> saved = new java.util.HashMap<>(java.util.Map.of("maps", false, "core", false));
        ModuleSwitches switches = id -> java.util.Optional.ofNullable(saved.get(id));
        ConsoleModules m = new ConsoleModules(List.of(maps, core, billing), ConfigProvider.getConfig(), null, switches);
        assertEquals(List.of("core"), m.enabled().stream().map(ConsoleModule::id).toList(), "maps off; a core module stays on");
        assertTrue(m.isDisabledPath("/maps/x"));
        saved.put("maps", true);
        assertTrue(m.isDisabledPath("/maps"), "decided at start: a later change waits for a restart");
        assertTrue(m.isDisabledPath("/billing"), "no saved switch: the configuration decides");
        ConsoleModules noSwitches = new ConsoleModules(List.of(maps, billing), ConfigProvider.getConfig(), null,
                (ModuleSwitches) null);
        assertEquals(List.of("maps"), noSwitches.enabled().stream().map(ConsoleModule::id).toList(), "no settings: on by default");
    }

    private static ConsoleModule module(String id, String path, boolean switchable) {
        return new ConsoleModule() {
            public String id() { return id; }
            public String label() { return id; }
            public String path() { return path; }
            public String role() { return Roles.VIEWER; }
            public boolean switchable() { return switchable; }
        };
    }

    /** Module maps with this icon and navigation group. */
    private static ConsoleModule shown(String icon, String group) {
        return new ConsoleModule() {
            public String id() { return "maps"; }
            public String label() { return "Maps"; }
            public String path() { return "/maps"; }
            public String role() { return Roles.VIEWER; }
            public String icon() { return icon; }
            public String group() { return group; }
        };
    }
}
