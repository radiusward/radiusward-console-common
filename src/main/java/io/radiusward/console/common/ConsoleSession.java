/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Who is logged in, for the layout's header: templates reach it as {@code inject:consoleSession}. */
@ApplicationScoped
@Named("consoleSession")
public class ConsoleSession {

    private final SecurityIdentity identity;

    @Inject
    ConsoleSession(SecurityIdentity identity) {
        this.identity = identity;
    }

    public boolean loggedIn() {
        return !identity.isAnonymous();
    }

    /** The operator's name, empty when nobody is logged in. */
    public String name() {
        return identity.isAnonymous() ? "" : identity.getPrincipal().getName();
    }

    /** The highest of the operator's roles, for a badge next to the name. */
    public String role() {
        for (String role : new String[] {Roles.ADMIN, Roles.OPERATOR, Roles.VIEWER}) {
            if (identity.hasRole(role)) {
                return role;
            }
        }
        return "";
    }
}
