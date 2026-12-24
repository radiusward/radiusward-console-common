/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import java.util.Optional;

/**
 * Where the console keeps which modules are on, if not only in the configuration: the console's Settings (saved
 * there, unless the configuration fixes it). Asked once, at start; without such a bean
 * {@code console.modules.<id>.enabled} decides.
 */
public interface ModuleSwitches {

    /** Whether module {@code id} is on; empty: no opinion, the configuration (default on) decides. */
    Optional<Boolean> enabled(String id);
}
