/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.test.junit.QuarkusTest;
import io.radiusward.console.common.api.RadiuswardApi;
import io.radiusward.console.common.model.ConsoleUser;
import jakarta.inject.Inject;
import java.util.Set;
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

    @Test
    void theApiClientCallsTheServerWithItsToken() {
        assertEquals(200, api.health().getStatus());
        assertEquals("{\"user\":\"alice\",\"sent\":1}", api.disconnect("alice"));
    }

    @Test
    void aPageIncludesTheLayout() {
        String html = page.render();
        assertTrue(html.contains("<title>Test page · radiusward Admin Console</title>"), html);
        assertTrue(html.contains("Body of the test page"), html);
    }

    @Test
    void aUserHasOnlyItsRoles() {
        ConsoleUser user = new ConsoleUser("alice", Set.of(Roles.VIEWER));
        assertTrue(user.has(Roles.VIEWER));
        assertTrue(!user.has(Roles.ADMIN));
    }
}
