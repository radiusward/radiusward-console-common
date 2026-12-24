/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

/**
 * The operator roles of the console and its modules, for {@code @RolesAllowed}. Each role includes the ones below it:
 * the console maps {@code admin} to {@code operator} and {@code viewer}, and {@code operator} to {@code viewer}, so an
 * endpoint names only the lowest role it needs.
 */
public final class Roles {

    /** Reads: sessions, accounting, analytics, the cluster's state. */
    public static final String VIEWER = "viewer";

    /** Acts on sessions: disconnect, change of authorization. */
    public static final String OPERATOR = "operator";

    /** Changes configuration and the console's users. */
    public static final String ADMIN = "admin";

    private Roles() {}
}
