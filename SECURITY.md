# Security policy

## Supported versions

Nothing is released yet: fixes go to `main`, and the console and analytics are built with it.

## Reporting a vulnerability

Please do not open a public issue. Report it privately with GitHub's
[Report a vulnerability](https://github.com/radiusward/radiusward-console-common/security/advisories/new) form on this
repository (Security → Advisories). Helpful to include: the affected commit, the application the library runs in, the
steps to reproduce, and what an attacker gains.

- You get an answer within 7 days, and an assessment with a plan for a fix within 30 days.
- The fix is on `main` before the advisory is published; we agree the disclosure date with you and credit you unless
  you prefer otherwise.

## In scope

Ways to use this library's code against the application it runs in, such as:

- text that reaches a page through the layout or the navigation without being escaped,
- a form of the layout that can be sent from another site although the application provides a token,
- a module shown to someone without its role, or treated as switched on although it is switched off,
- the servers' API token sent anywhere but to the configured server, or written to a log or a page.

## Report elsewhere

- The console's login, sessions, pages and audit log:
  [radiusward-console](https://github.com/radiusward/radiusward-console).
- The RADIUS and TACACS+ servers and their management API:
  [radiusward-server](https://github.com/radiusward/radiusward-server/security/policy).

If you are not sure, or a repository has no private form, report it here.

## What the application must do

The library does not protect an application by itself:

- **Every endpoint checks its own role** with `@RolesAllowed`. The navigation only hides the entries of other roles.
- **A switched-off module's pages are refused by the application;** the library says which paths these are
  (`ConsoleModules.isDisabledPath`).
- **Forms need a `FormTokenSource`** backed by a real check, such as Quarkus' CSRF protection. Without one they carry no
  token.
- **The servers' API token** belongs in the environment or a secret store, not in a file under version control. It
  travels over plain HTTP: keep the servers' management port on a trusted network.
