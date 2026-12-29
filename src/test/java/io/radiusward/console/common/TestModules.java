/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/** Modules of the tests: one for viewers, one for admins, one switched off in application.properties. */
final class TestModules {

    private TestModules() {}

    @ApplicationScoped
    static class Reports implements ConsoleModule {
        public String id() { return "reports"; }
        public String label() { return "Reports"; }
        public String path() { return "/reports"; }
        public String role() { return Roles.VIEWER; }
        public String group() { return "Reporting"; }
        public String icon() { return "analytics"; }
        public int order() { return 20; }
    }

    @ApplicationScoped
    static class Operators implements ConsoleModule {
        public String id() { return "operators"; }
        public String label() { return "Operators"; }
        public String path() { return "/operators"; }
        public String role() { return Roles.ADMIN; }
        public String group() { return "Admin"; }
        public String icon() { return "team"; }
    }

    @ApplicationScoped
    static class Billing implements ConsoleModule {
        public String id() { return "billing"; }
        public String label() { return "Billing"; }
        public String path() { return "/billing"; }
        public String role() { return Roles.VIEWER; }
        public int order() { return 10; }
    }

    /** Switched off in the settings, not in the configuration. */
    @ApplicationScoped
    static class Archive implements ConsoleModule {
        public String id() { return "archive"; }
        public String label() { return "Archive"; }
        public String path() { return "/archive"; }
        public String role() { return Roles.VIEWER; }
    }

    @ApplicationScoped
    static class Saved implements ModuleSwitches {
        public Optional<Boolean> enabled(String id) {
            return id.equals("archive") ? Optional.of(false) : Optional.empty();
        }
    }
}
