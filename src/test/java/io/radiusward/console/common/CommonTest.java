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
import io.radiusward.console.common.api.RadiuswardApi;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CommonTest {

    @Inject
    @RestClient
    RadiuswardApi api;

    @Inject
    @Location("page")
    Template page;

    @Inject
    ConsoleSession session;

    @Inject
    FormToken formToken;

    @Test
    void theApiClientCallsTheServerWithItsToken() {
        assertEquals("{\"virtualServers\":[\"default\",\"guests\"]}", api.virtualServers());
        assertEquals("{\"name\":\"guests\"}", api.virtualServer("guests"));
        WebApplicationException none = assertThrows(WebApplicationException.class, () -> api.virtualServer("nope"));
        assertEquals(404, none.getResponse().getStatus());
    }

    @Test
    void aPageIncludesTheLayout() {
        String html = page.render();
        assertTrue(html.contains("<title>Test page · radiusward Admin Console</title>"), html);
        assertTrue(html.contains("Body of the test page"), html);
    }

    @Test
    void nobodyLoggedInHasNoNameAndNoRole() {
        assertFalse(session.loggedIn());
        assertEquals("", session.name());
        assertEquals("", session.role());
    }

    @Test
    @TestSecurity(user = "ada", roles = {Roles.VIEWER, Roles.OPERATOR, Roles.ADMIN})
    void theHighestRoleIsShown() {
        assertTrue(session.loggedIn());
        assertEquals("ada", session.name());
        assertEquals(Roles.ADMIN, session.role());
    }

    @Test
    @TestSecurity(user = "olga", roles = {Roles.VIEWER, Roles.OPERATOR})
    void anOperatorIsNotShownAsAViewer() {
        assertEquals(Roles.OPERATOR, session.role());
    }

    @Test
    @TestSecurity(user = "eve", roles = "accountant")
    void aRoleTheConsoleDoesNotKnowIsNotShown() {
        assertEquals("eve", session.name());
        assertEquals("", session.role());
    }

    @Test
    @TestSecurity(user = "vera", roles = Roles.VIEWER)
    void withoutCsrfProtectionTheFormsCarryNoToken() {
        assertEquals("", formToken.token());
        assertEquals("", formToken.parameterName());
        String html = page.render();
        assertTrue(html.contains("action=\"/logout\"><button"), "no hidden field: " + html);
    }
}
