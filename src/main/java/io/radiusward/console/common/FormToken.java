/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * The hidden field that protects the layout's forms against cross-site requests: templates reach it as
 * {@code inject:formToken}. The field comes from a {@link FormTokenSource}; the console's is Quarkus' CSRF token, and
 * an app without one (a module's own tests) gets an empty field, left out of the form.
 */
@ApplicationScoped
@Named("formToken")
public class FormToken {

    private final FormTokenSource source;

    @Inject
    FormToken(FormTokenSource source) {
        this.source = source;
    }

    /** The form field's name; empty without CSRF protection. */
    public String parameterName() {
        return source.parameterName();
    }

    /** The token for this request; empty without CSRF protection. */
    public String token() {
        return source.token();
    }

    /** No CSRF protection: no field. */
    @Produces
    @DefaultBean
    @ApplicationScoped
    static FormTokenSource none() {
        return new FormTokenSource() {
            public String parameterName() {
                return "";
            }

            public String token() {
                return "";
            }
        };
    }
}
