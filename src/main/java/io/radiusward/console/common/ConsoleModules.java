/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import io.quarkus.arc.All;
import io.quarkus.runtime.Startup;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.eclipse.microprofile.config.Config;

/**
 * The modules the console was built with, and which of them are switched on. Checked at start-up: two modules with
 * the same id or path, or a {@code console.modules.<id>.enabled} naming no module, stop the console from starting.
 * Templates reach it as {@code inject:consoleModules}.
 */
@Startup
@ApplicationScoped
@Named("consoleModules")
public class ConsoleModules {

    static final String PREFIX = "console.modules.";
    static final String SUFFIX = ".enabled";
    private static final Pattern ID = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    private final List<ConsoleModule> enabled = new ArrayList<>();
    private final List<ConsoleModule> disabled = new ArrayList<>();
    private final SecurityIdentity identity;

    ConsoleModules(@All List<ConsoleModule> modules, Config config, SecurityIdentity identity) {
        this(modules, config, identity, (ModuleSwitches) null);
    }

    /** With {@code switches} (the console's Settings) asked first for each switchable module, once, at start. */
    @Inject
    ConsoleModules(@All List<ConsoleModule> modules, Config config, SecurityIdentity identity,
            jakarta.enterprise.inject.Instance<ModuleSwitches> switches) {
        this(modules, config, identity, switches != null && switches.isResolvable() ? switches.get() : null);
    }

    ConsoleModules(List<ConsoleModule> modules, Config config, SecurityIdentity identity, ModuleSwitches switches) {
        this.identity = identity;
        Map<String, ConsoleModule> byId = new HashMap<>();
        Map<String, ConsoleModule> byPath = new HashMap<>();
        for (ConsoleModule m : modules) {
            if (!ID.matcher(m.id()).matches()) {
                throw new IllegalStateException("console module id '" + m.id() + "' must be lower-case letters, "
                        + "digits and hyphens (" + m.getClass().getName() + ")");
            }
            if (!m.path().startsWith("/") || m.path().length() < 2 || m.path().endsWith("/")) {
                throw new IllegalStateException("console module " + m.id() + ": path '" + m.path()
                        + "' must start with / and not end with it");
            }
            if (!NavIcons.names().contains(m.icon())) {
                throw new IllegalStateException("console module " + m.id() + ": no icon named '" + m.icon() + "'; there are "
                        + String.join(", ", new TreeSet<>(NavIcons.names())));
            }
            if (m.group() == null || m.group().isBlank()) {
                throw new IllegalStateException("console module " + m.id() + ": a navigation group is needed");
            }
            ConsoleModule other = byId.put(m.id(), m);
            if (other != null) {
                throw new IllegalStateException("two console modules named " + m.id() + ": "
                        + other.getClass().getName() + " and " + m.getClass().getName());
            }
            other = byPath.put(m.path(), m);
            if (other != null) {
                throw new IllegalStateException("console modules " + other.id() + " and " + m.id()
                        + " both serve " + m.path());
            }
        }
        Set<String> unknown = unknownIds(byId.keySet(), config.getPropertyNames());
        if (!unknown.isEmpty()) {
            throw new IllegalStateException("console.modules: no module named " + String.join(", ", unknown)
                    + "; the console has " + (byId.isEmpty() ? "none" : String.join(", ", new TreeSet<>(byId.keySet()))));
        }
        List<ConsoleModule> sorted = new ArrayList<>(modules);
        sorted.sort(Comparator.comparingInt(ConsoleModule::order).thenComparing(ConsoleModule::label));
        for (ConsoleModule m : sorted) {
            boolean on = (m.switchable() && switches != null ? switches.enabled(m.id()) : java.util.Optional.<Boolean>empty())
                    .orElseGet(() -> config.getOptionalValue(PREFIX + m.id() + SUFFIX, Boolean.class).orElse(true));
            (on ? enabled : disabled).add(m);
        }
    }

    /** The switched-on modules the current user may see, in navigation order. */
    public List<ConsoleModule> visible() {
        return enabled.stream().filter(m -> identity.hasRole(m.role())).toList();
    }

    /** A navigation group and the entries the current user sees in it. */
    public record Group(String name, List<ConsoleModule> modules) {}

    /**
     * The visible modules by navigation group: the groups of {@link ConsoleModule#GROUPS} first, in that order, then any
     * other group by name; an empty group is left out, except Monitor, which always holds the console's Overview.
     */
    public List<Group> groups() {
        Map<String, List<ConsoleModule>> by = new java.util.LinkedHashMap<>();
        for (String g : ConsoleModule.GROUPS) {
            by.put(g, new ArrayList<>());
        }
        Map<String, List<ConsoleModule>> others = new java.util.TreeMap<>();
        for (ConsoleModule m : visible()) {
            (by.containsKey(m.group()) ? by : others).computeIfAbsent(m.group(), k -> new ArrayList<>()).add(m);
        }
        by.putAll(others);
        List<Group> out = new ArrayList<>();
        by.forEach((name, list) -> {
            if (!list.isEmpty() || name.equals(ConsoleModule.GROUPS.getFirst())) {
                out.add(new Group(name, List.copyOf(list)));
            }
        });
        return out;
    }

    /** A navigation icon as inline SVG, for templates: {@code inject:consoleModules.icon(module.icon)}. */
    public io.quarkus.qute.RawString icon(String name) {
        return NavIcons.svg(name);
    }

    /** Every switched-on module, in navigation order. */
    public List<ConsoleModule> enabled() {
        return List.copyOf(enabled);
    }

    /** Whether {@code path} belongs to a module that is switched off. */
    public boolean isDisabledPath(String path) {
        for (ConsoleModule m : disabled) {
            if (path.equals(m.path()) || path.startsWith(m.path() + "/")) {
                return true;
            }
        }
        return false;
    }

    /** The ids in {@code console.modules.<id>.enabled} properties that name no module. */
    static Set<String> unknownIds(Set<String> known, Iterable<String> propertyNames) {
        Set<String> unknown = new TreeSet<>();
        for (String name : propertyNames) {
            if (name.startsWith(PREFIX) && name.endsWith(SUFFIX) && name.length() > PREFIX.length() + SUFFIX.length()) {
                String id = name.substring(PREFIX.length(), name.length() - SUFFIX.length());
                if (!known.contains(id)) {
                    unknown.add(id);
                }
            }
        }
        return unknown;
    }
}
