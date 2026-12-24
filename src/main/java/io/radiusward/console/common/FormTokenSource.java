/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

/**
 * Where {@link FormToken} gets its field from. The console provides one backed by Quarkus' CSRF protection; without
 * one (a module's own tests), forms carry no token.
 */
public interface FormTokenSource {

    /** The form field's name. */
    String parameterName();

    /** The token for this request. */
    String token();
}
