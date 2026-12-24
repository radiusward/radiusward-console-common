/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common.model;

import java.util.Set;

/** An operator of the console: the name they log in with and their roles ({@link io.radiusward.console.common.Roles}). */
public record ConsoleUser(String name, Set<String> roles) {

    public ConsoleUser {
        roles = Set.copyOf(roles);
    }

    public boolean has(String role) {
        return roles.contains(role);
    }
}
