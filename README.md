# radiusward-console-common

[![CI](https://github.com/radiusward/radiusward-console-common/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/radiusward/radiusward-console-common/actions/workflows/ci.yml)
[![CodeQL](https://github.com/radiusward/radiusward-console-common/actions/workflows/github-code-scanning/codeql/badge.svg)](https://github.com/radiusward/radiusward-console-common/security/code-scanning)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=radiusward_radiusward-console-common&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=radiusward_radiusward-console-common)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=radiusward_radiusward-console-common&metric=coverage)](https://sonarcloud.io/component_measures?id=radiusward_radiusward-console-common&metric=coverage)
[![Maintainability](https://sonarcloud.io/api/project_badges/measure?project=radiusward_radiusward-console-common&metric=sqale_rating)](https://sonarcloud.io/project/overview?id=radiusward_radiusward-console-common)
[![Java](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fradiusward%2Fradiusward-console-common%2Fmain%2Fpom.xml&query=%2F%2F%2A%5Blocal-name%28%29%3D%27maven.compiler.release%27%5D&label=Java&color=blue)](pom.xml)
[![Quarkus](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fradiusward%2Fradiusward-console-common%2Fmain%2Fpom.xml&query=%2F%2F%2A%5Blocal-name%28%29%3D%27quarkus.platform.version%27%5D&label=Quarkus&color=blue)](pom.xml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

What the [radiusward](https://github.com/radiusward/radiusward-server) Admin Console and its modules share: the page
layout and its styles, the navigation, the roles, and a client for the servers' virtual servers. It is a library for
Quarkus applications, not an application: [radiusward-console](https://github.com/radiusward/radiusward-console) and
[radiusward-analytics](https://github.com/radiusward/radiusward-analytics) are built with it.

## What is in it

| Part | What it is for |
|---|---|
| `ConsoleModule` | A set of pages with an entry in the navigation; a jar adds one as a CDI bean |
| `ConsoleModules` | Collects the modules, checks them at start and gives the navigation those the current user may see |
| `ModuleSwitches` | Optional: a bean that says which modules are on, asked before the configuration. The console's reads its Settings |
| `Roles` | `viewer`, `operator` and `admin`, for `@RolesAllowed` |
| `NavIcons` | The navigation's icons |
| `ConsoleSession` | Who is logged in, for the page's header |
| `FormToken`, `FormTokenSource` | The hidden field that protects forms against cross-site requests |
| `RadiuswardApi` | A REST client for a radiusward server's virtual servers |
| `templates/layout.html` | The page around every page: head, navigation, header |
| `/static/console.css` | The styles, served from the jar |

The jar carries `META-INF/beans.xml`, so a Quarkus application that depends on it finds its beans, REST client and
templates without further configuration.

## Use it

```xml
<dependency>
    <groupId>io.radiusward.console</groupId>
    <artifactId>radiusward-console-common</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Nothing is released yet: install it into the local Maven repository first (see [Build](#build)).

### A page

```html
{#include layout}
{#title}Reports{/title}
<h1>Reports</h1>
{/include}
```

`{#title}` is the page's name in the browser's tab, `{#head}` adds to the page's head, and everything else is the page
itself.

The layout expects these from the application; the console has them all:

| Path | What |
|---|---|
| `/` | The Overview, the first entry of the navigation |
| `/account` | The page of whoever is logged in |
| `POST /logout` | Ends the session |
| `/static/bundle/app.js` | The script, with htmx 4: the layout boosts every link and form |
| `/favicon.svg` | The icon in the browser's tab |

### A module

A module is a bean and the pages under its path:

```java
@ApplicationScoped
public class ReportsModule implements ConsoleModule {
    public String id() { return "reports"; }
    public String label() { return "Reports"; }
    public String path() { return "/reports"; }
    public String role() { return Roles.VIEWER; }
    public String icon() { return "analytics"; }
}
```

| Method | What | Default |
|---|---|---|
| `id()` | Names it in the settings: lower-case letters and digits, with single hyphens between | |
| `label()` | The navigation entry | |
| `path()` | Every page of the module is this path or below it | |
| `role()` | The lowest role that sees the entry. The pages still check their own roles, with `@RolesAllowed` | |
| `group()` | The navigation group: `Monitor`, `Guest Wi‑Fi`, `Network`, `Admin`, or a name of its own | `Monitor` |
| `icon()` | One of the [icons](#icons) | `module` |
| `order()` | The position within its group, lowest first, then by label | `100` |
| `switchable()` | Whether an admin may switch it off in the settings; core pages say `false` | `true` |

The navigation shows the four groups in the order above, then any others by name. A group with nothing to show is left
out, except Monitor, which always holds the Overview.

`console.modules.<id>.enabled=false` switches a module off: its entry disappears, and the console answers 404 for its
pages. For a switchable module, a `ModuleSwitches` bean with an opinion is asked first. Both are read once, at start.

The application does not start, and says why, when

- an id or a path is not written as above, or two modules have the same one,
- an icon does not exist or the navigation group is empty,
- `console.modules.<id>.enabled` names a module that does not exist.

### Roles

| Role | May |
|---|---|
| `viewer` | read: sessions, accounting, analytics, the servers' state |
| `operator` | also act on sessions: disconnect, change of authorization |
| `admin` | also change the configuration and the console's users |

An endpoint names only the lowest role it needs. For that the application must map each role to those below it, as the
console does:

```properties
quarkus.http.auth.roles-mapping.admin=admin,operator,viewer
quarkus.http.auth.roles-mapping.operator=operator,viewer
```

### Icons

16 px line icons in the colour of the text around them: `overview`, `sessions`, `logins`, `traces`, `accounting`,
`analytics`, `portal`, `voucher`, `guest`, `vserver`, `people`, `nas`, `cert`, `realm`, `tacacs`, `team`, `audit`,
`settings`, and the plain `module`.

### Forms

A form that changes something carries the token:

```html
<input type="hidden" name="{inject:formToken.parameterName}" value="{inject:formToken.token}">
```

The token comes from the application's `FormTokenSource`; the console's is backed by Quarkus' CSRF protection, which
checks it. Without such a bean, as in a module's own tests, both are empty and the layout leaves the field out.

### The servers' virtual servers

`RadiuswardApi` (inject it with `@RestClient`) reads them from a radiusward server's management port, as JSON:
`virtualServers()` all of them, `virtualServer(name)` one, with a 404 when there is none of that name.

| Property | What |
|---|---|
| `quarkus.rest-client.radiusward.url` | The management port, such as `http://localhost:9190` |
| `radiusward.config.token` | The server's `config.api.token` |

### Styles

`console.css` holds the styles of every page in the layout, also those only one page needs: the layout loads one
stylesheet, and htmx keeps it when it moves between pages. The console's login pages are outside the layout and bring
their own.

- Colours are variables, such as `var(--accent)`, `var(--ok)`, `var(--warn)` and `var(--bad)`, each with a light and a
  dark value. The system decides which; `data-theme="light"` or `"dark"` on `<html>` fixes one.
- No inline styles: the console's Content-Security-Policy makes the browser ignore `style="…"`. Use or add a class.

A change here reaches every page, so run the console's layout tests with it (its README says how).

## Build

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)   # JDK 25 (this line: macOS)
./mvnw install                                     # tests it and installs it for the console and analytics
./mvnw -Pcoverage clean verify                     # what the tests cover: target/jacoco-report/index.html
```

It is built with Quarkus 4.0. The tests need no Docker and no database.

CI (`.github/workflows/ci.yml`) runs on every push to `main` and every pull request. It fails when the tests cover less
than `coverage.lines` or `coverage.branches` in `pom.xml`: raise these when the tests cover more, never lower them.
CodeQL looks for security problems, and
SonarQube Cloud ([dashboard](https://sonarcloud.io/project/overview?id=radiusward_radiusward-console-common))
analyses the code with the tests' coverage, except in pull requests from forks and from Dependabot.
Dependabot proposes updates weekly; Quarkus comes by itself, since the console has to move to the new version too.

For a change across this library and the console, use the same branch name in both repositories: the console's CI then
builds with the library's branch. Merge the library's pull request first.

## License

Apache License 2.0, see [LICENSE](LICENSE).
