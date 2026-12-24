/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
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

    @Test
    void aModuleWithAnIconThatDoesNotExistStopsTheStart() {
        ConsoleModule bad = new ConsoleModule() {
            public String id() { return "maps"; }
            public String label() { return "Maps"; }
            public String path() { return "/maps"; }
            public String role() { return Roles.VIEWER; }
            public String icon() { return "globe"; }
        };
        IllegalStateException e = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> new ConsoleModules(List.of(bad), org.eclipse.microprofile.config.ConfigProvider.getConfig(), null));
        assertTrue(e.getMessage().contains("no icon named 'globe'"), e.getMessage());
    }

    @Test
    void settingsDecideForSwitchableModulesOnlyAndOnlyAtStart() {
        ConsoleModule maps = module("maps", "/maps", true);
        ConsoleModule core = module("core", "/core", false);
        ConsoleModule billing = module("billing", "/billing", true); // the test configuration switches it off
        java.util.Map<String, Boolean> saved = new java.util.HashMap<>(java.util.Map.of("maps", false, "core", false));
        ModuleSwitches switches = id -> java.util.Optional.ofNullable(saved.get(id));
        ConsoleModules m = new ConsoleModules(List.of(maps, core, billing), org.eclipse.microprofile.config.ConfigProvider.getConfig(), null, switches);
        assertEquals(List.of("core"), m.enabled().stream().map(ConsoleModule::id).toList(), "maps off; a core module stays on");
        assertTrue(m.isDisabledPath("/maps/x"));
        saved.put("maps", true);
        assertTrue(m.isDisabledPath("/maps"), "decided at start: a later change waits for a restart");
        assertTrue(m.isDisabledPath("/billing"), "no saved switch: the configuration decides");
        ConsoleModules noSwitches = new ConsoleModules(List.of(maps, billing), org.eclipse.microprofile.config.ConfigProvider.getConfig(), null,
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
}
