# radiusward-console-common

The small library shared by the [radiusward](https://github.com/radiusward/radiusward-server) console, analytics and
portal, so they do not copy code:

- `RadiuswardApi`: a REST client for the HTTP API on a radiusward server's management port (`/health`, `/ready`,
  `/state`, `POST /coa/disconnect`, `POST /coa/update`). Configure `quarkus.rest-client.radiusward.url` and
  `radiusward.api.token` (the server's `coa.api.token`).
- `Roles`: `viewer`, `operator`, `admin`, for `@RolesAllowed`. Each includes the ones below it.
- `ConsoleModule`: a module of the console (id, navigation label, path, lowest role, navigation group, icon, order). A
  jar adds a module by providing one as a CDI bean. `ConsoleModules` collects them, checks them at start-up (no two
  with the same id or path, an icon that exists, no `console.modules.<id>.enabled` for a module that does not exist)
  and gives the navigation the switched-on ones the current user may see, by group: Monitor (always, it holds
  Overview), Guest Wi‑Fi, Network, Admin, then any other group by name; a group with nothing to show is left out.
- `NavIcons`: the navigation's 16 px line icons in `currentColor` (`overview`, `sessions`, `logins`, `accounting`,
  `analytics`, `portal`, `voucher`, `guest`, `vserver`, `people`, `nas`, `cert`, `realm`, `tacacs`, `team`, `audit`,
  `settings`, and the plain `module`).
- `ConsoleUser`: an operator and their roles.
- `templates/layout.html`: the console's page layout (head, navigation built from the modules, the htmx bundle). A page uses it with
  `{#include layout}`.

The jar carries `META-INF/beans.xml`, so a Quarkus application that depends on it indexes its beans, REST client and
templates.

## Build

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)   # JDK 25
./mvnw install
```

CI (`.github/workflows/ci.yml`) builds and tests it on every push to `main` and every pull request.

Quarkus 4.0. Released versions follow semantic versioning: the console, analytics and portal name the version they
were built against.

## License

Apache License 2.0, see [LICENSE](LICENSE).
