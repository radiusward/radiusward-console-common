# Contributing to radiusward-console-common

Thanks for helping. This page says how the library is built, which rules a change follows and how to send it. What the
library offers and how to use it is in the [README](README.md).

## Where a change belongs

This library holds only what the [console](https://github.com/radiusward/radiusward-console) and its modules share.

| Change | Repository |
|---|---|
| The page layout, styles, navigation, icons, roles | here |
| A page of the console, its texts and its behaviour | [radiusward-console](https://github.com/radiusward/radiusward-console) |
| The analytics pages | [radiusward-analytics](https://github.com/radiusward/radiusward-analytics) |
| RADIUS, TACACS+ or the management API | [radiusward-server](https://github.com/radiusward/radiusward-server) |

For a bug, open an issue with what you did, what you expected and what happened; for a page, add the browser and the
width of its window. Before a larger change, open an issue first, so nobody works in vain.

**Security problems:** please do not open a public issue. Report them privately, as the server's
[security policy](https://github.com/radiusward/radiusward-server/blob/main/SECURITY.md) describes, and name this
repository in the report.

## Set up

You need JDK 25. Maven comes with the repository (`./mvnw`), and the tests need no Docker and no database.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)   # macOS; elsewhere, where your JDK 25 is
./mvnw install                                     # tests it and installs it for the console and analytics
./mvnw -Pcoverage clean verify                     # as CI does; the report: target/jacoco-report/index.html
```

## Try it in the console

The console uses the version in your local Maven repository. Check them out side by side and, after each change here:

```bash
./mvnw install                                     # here
cd ../radiusward-console
./mvnw verify                                      # its tests, with your change
./mvnw -Playout test                               # its pages in a browser, at several widths
```

Run the layout tests after every change to `layout.html` or `console.css`. They need a PostgreSQL database; the
console's README says how to name one.

## Rules

- **Only what is shared.** Code that nothing uses goes away. The styles are the exception: `console.css`
  also holds those only one page needs, because the layout loads one stylesheet. Remove a style with the last page
  that uses it.
- **What the apps use stays compatible.** `ConsoleModule`, the icon names, the CSS classes and what the layout expects
  are used from other repositories. Give a new method of `ConsoleModule` a default. When something has to break, open
  the pull requests for the apps with it.
- **No inline styles and no inline scripts.** The console's Content-Security-Policy makes the browser ignore them. Use
  or add a class; scripts belong in the console's `app.js`.
- **Colours are variables,** each with a light and a dark value; look at a change in both. Text needs a contrast of at
  least 4.5:1.
- **Every page works at 1024 px and with a wider font.** Browsers on Linux draw text wider than those on macOS.
- **Refuse a mistake at start.** A module that is declared wrongly stops the application, with a message that names the
  module and says what is wrong.
- **New dependencies:** discuss them in an issue first. Every application that uses the library gets them too.
- **Use what Quarkus has,** above all for security, before writing it.
- **Every Java file and stylesheet** starts with the licence header, as the others do.

## Tests and documentation

- A change comes with its tests. A test for a bug fails without the fix.
- CI fails when the tests cover less than `coverage.lines` or `coverage.branches` in `pom.xml`. Raise these when the
  tests cover more, never lower them.
- The README is part of the change. `ReadmeTest` fails when an icon, a method of `ConsoleModule` or a navigation group
  is missing from it.

## Send it

1. Work on a branch, and keep a pull request to one subject.
2. Run `./mvnw -Pcoverage clean verify`.
3. Write the commit's subject as an instruction ("Add an icon for reports") and say in the body why.
4. Open a pull request against `main`. CI and CodeQL must pass; SonarQube Cloud looks at it too, except when it comes
   from a fork.

**A change across this library and the console:** give both branches the same name. The console's CI then builds with
the library's branch. Merge the library's pull request first.

**Dependabot** proposes updates weekly. A new Quarkus version comes in a pull request of its own: merge it together with
the console's, this library's first.

By contributing you agree that your contribution is licensed under the [Apache License 2.0](LICENSE).
