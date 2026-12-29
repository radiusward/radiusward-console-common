/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** What the README lists is what there is. */
class ReadmeTest {

    private static String section(String title) throws IOException {
        String readme = Files.readString(Path.of("README.md"));
        int start = readme.indexOf("\n### " + title + "\n");
        assertTrue(start >= 0, "no section " + title);
        int end = readme.indexOf("\n### ", start + 1);
        return readme.substring(start, end);
    }

    @Test
    void everyIconIsListed() throws IOException {
        Set<String> listed = new TreeSet<>();
        Matcher m = Pattern.compile("`([a-z]+)`").matcher(section("Icons"));
        while (m.find()) {
            listed.add(m.group(1));
        }
        assertEquals(new TreeSet<>(NavIcons.names()), listed);
    }

    @Test
    void everyMethodAndGroupOfAModuleIsDescribed() throws IOException {
        String module = section("A module");
        for (Method method : ConsoleModule.class.getMethods()) {
            assertTrue(module.contains("| `" + method.getName() + "()` |"), method.getName());
        }
        assertTrue(module.contains("`" + String.join("`, `", ConsoleModule.GROUPS) + "`"), "the groups, in their order");
    }
}
