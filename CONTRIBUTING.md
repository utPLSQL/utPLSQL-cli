# Contributing

Changes are welcome from all members of the community.
This is the single place for contribution rules: setup, workflow, standards and releasing.

## Getting started

*Don't forget to configure your `JAVA_HOME` environment variable. The project needs a JDK 17 or newer. CI builds with JDK 17, 21 and 25.*

For each change you want to make:
- Create a branch from `develop`. Name it `feature/feature_name` or `bugfix/fixed_issue_name`.
- Keep the change focused on the requested behavior. Don't fix unrelated things in passing.
- Cover the change with tests (see [Tests](#tests)).
- **Verify that the code compiles and that all existing and new tests pass.** The quickest way to have a pull request rejected is to submit code that doesn't compile or pass tests.
- Submit a pull request into `develop`.

## utPLSQL-java-api

The CLI is a thin layer over [utPLSQL-java-api](https://github.com/utPLSQL/utPLSQL-java-api), which runs the tests, creates the reporters, reads their output and handles compatibility with the installed utPLSQL version. Both follow the minor version of the database framework: CLI 3.2.x is meant for utPLSQL 3.2.x.

- A new feature of the framework usually reaches the CLI in two steps: first `utPLSQL-java-api` exposes it, then the CLI adds an option that passes it on. Don't reimplement in the CLI what belongs in the API.
- The `utplsql-java-api.version` property in `pom.xml` may point to a `-SNAPSHOT` while the matching API change isn't released yet. Snapshots come from the Sonatype Central snapshots repository declared in `pom.xml`.
- To build against another API version, override the property: `mvn verify -Dutplsql-java-api.version=3.2.6-SNAPSHOT`. To try an unpublished local API change, install it into your local Maven repository first (`./mvnw install -DskipTests` in utPLSQL-java-api).
- Every push to `develop` of utPLSQL-java-api publishes a snapshot and triggers the [Test with utplsql-java-api snapshot](.github/workflows/api-snapshot-check.yml) workflow here. It can also be started manually with a snapshot version.

## Local database with utPLSQL and utPLSQL-demo-project

Integration tests need an Oracle database with the [utPLSQL v3](https://github.com/utPLSQL/utPLSQL) framework and the [utPLSQL-demo-project](https://github.com/utPLSQL/utPLSQL-demo-project) installed. The demo project's schema serves as the test user.

`.github/workflows/build.yml` shows how CI sets this up:
- A `gvenzl/oracle-free:23-slim-faststart` container named `oracle`, with SYS password `oracle` and port `1521` published.
- `.github/scripts/install_utplsql.sh` installs utPLSQL into the `ut3` schema. It reads `UTPLSQL_VERSION` (a release tag such as `v3.2.01`, or `develop`) and `UTPLSQL_FILE` (`utPLSQL`).
- `.github/scripts/install_demo_project.sh` creates the `DB_USER` schema and installs the demo project's sources and tests into it.

Both scripts run in bash, copy files into the container named `oracle` with `docker cp`, and run sqlplus inside it with `docker exec`. They read the connect string from `DB_URL` (for example `//localhost:1521/FREEPDB1`). `install_demo_project.sh` leaves the cloned `utPLSQL-demo-project/` and `demo_project.sh.tmp` in `.github/scripts/`; delete them before running it again, and don't commit them.

By default, tests connect as `APP/pass` to `//localhost:1521/FREEPDB1`. To use another database, set `DB_URL`, `DB_USER` and `DB_PASS`, either as environment variables or as system properties (see `TestHelper` and `EnvironmentVariableUtil` of utPLSQL-java-api).

## Building and testing

The project has no Maven Wrapper; use an installed Maven, as CI does.

Without a database, run the unit tests only:
```bash
mvn test
```

With the local database set up, run the complete build including integration tests, as CI does:
```bash
mvn verify appassembler:assemble
```

Run a single unit test class or method:
```bash
mvn test -Dtest=PicocliRunCommandTest
mvn test -Dtest=PicocliRunCommandTest#methodName
```

Run a single integration test class, without running the unit tests:
```bash
mvn verify -Dtest=NoUnitTests -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=RunCommandIT
```
Don't use `-DskipTests` for this: it skips the integration tests as well.

Build the runnable CLI without running tests:
```bash
mvn package appassembler:assemble -DskipTests
```
This creates `target/appassembler/bin/utplsql` and `utplsql.bat`, with the dependencies in `target/appassembler/lib`.

## Tests

- Every new functionality needs tests that cover the happy path as well as edge cases and error paths. Follow the testing pyramid or the testing diamond.
- Lack of sufficient tests is a valid reason to reject a pull request.
- Plain `*Test` classes run in surefire and don't need a database. Most of them parse command-line arguments through picocli with the helpers in `TestHelper` and check the resulting `RunCommandConfig`, `TestRunner` or help output.
- Classes whose names end in `IT` are integration tests. They run in failsafe during `verify` and need the database. They take the connection from `TestHelper`.
- `WalletConnectionIT` creates an Oracle Wallet, `tnsnames.ora` and `ojdbc.properties` on the fly from `DB_URL`, `DB_USER` and `DB_PASS`, so `DB_URL` must have the `//host[:port]/service` form. `TNS_ADMIN` and `ORACLE_HOME` are read once per JVM, so the scenarios that depend on them run the CLI in a separate JVM.

## Coding standards

- Match the naming, formatting and error handling of the code around your change.
- Don't comment what the code does. The code should make that clear. Comment the reason for the code, or background that isn't obvious from it or easy to find with an internet search, and only where it adds real value.
- Treat the command line as a published interface: option names, their defaults, exit codes and console output are used in build scripts and CI pipelines. Don't rename or remove options or change their behavior unless the task calls for it, and call it out in the pull request when you do.
- Keep the `run` options block and the other usage sections of `README.md` in step with the picocli descriptions in the code.
- Never log or print a connect string or command-line arguments without masking them through `ConnectionConfig.maskCredentials` / `getMaskedConnectString`.
- Leave version-specific behavior to the compatibility layer of utPLSQL-java-api. Where the CLI must react to the framework version, check `OptionalFeatures` (as `RunAction.checkForCompatibility` does), not version numbers.

### Adding an option to the `run` command

An option passes through several classes; commit `9a79fe8` (`--no-support-info`) is an example:
1. `RunPicocliCommand`: the `@Option` field, passed to the builder in `getRunCommandConfig()`.
2. `config/RunCommandConfig`: the field, constructor parameter, `@ConstructorProperties` entry, getter and builder method.
3. `RunAction.newTestRunner()`: the mapping onto the `TestRunner` of utPLSQL-java-api.
4. Tests: parsing in `PicocliRunCommandTest`, the mapping in `RunCommandConfigParamsArePassedToTestRunnerTest`.
5. `README.md`: the `run` options block.

## Engineering principles

Every change (Java, SQL and shell scripts, GitHub workflows, tooling) follows these principles of Extreme Programming (XP):

- **KISS – Keep It Simple, Stupid**: choose the simplest solution that works and is easy to read. No clever constructs where a plain one will do.
- **DRY – Don't Repeat Yourself**: every piece of knowledge has one authoritative place. Reuse existing classes and helpers, including those of utPLSQL-java-api, instead of copying logic. In GitHub workflows, define a value once and reference it.
- **YAGNI – You Aren't Gonna Need It**: implement only what the task needs now. No speculative parameters, options, abstractions or "future" code paths.

Apply the **SOLID** principles where they fit, and don't force them onto simple code:

- **Single Responsibility**: a class or method has one cohesive purpose and one reason to change. Keep methods short and focused. For example, `RunPicocliCommand` only maps options to `RunCommandConfig`, and `RunAction` does the work.
- **Open/Closed**: extend behavior without modifying working code. For example, register a reporter implementation with the `ReporterFactory` (as `ReporterFactoryProvider` does for `LocalAssetsCoverageHTMLReporter`) instead of adding reporter-specific branches.
- **Liskov Substitution**: a subtype must be usable wherever its base type is expected, without changing the contract of the base type's methods.
- **Interface Segregation**: keep interfaces small and focused. Make a method public only if something needs it.
- **Dependency Inversion**: depend on interfaces and abstract types, not on concrete implementations. Don't reach into another module's internals.

## Refactoring

Before each refactoring step:
- **Check test coverage first.** Make sure existing tests cover the logic being refactored, including its edge cases and error paths. If they don't, add the missing tests and see them pass against the current code before changing it.
- **Find tests that the change would break.** Look for tests that call the methods or classes being moved, merged or removed. Where you can, rewrite those tests to call a higher-level method that keeps its contract. The tests then check behavior rather than internal structure, and still pass after the refactoring.

## Security

- Connect strings carry passwords. For security-sensitive changes, consider how credentials are parsed, logged and passed on, as well as input validation and file paths. Follow the existing patterns in the relevant code.
- If you find a possible security vulnerability, don't disclose it in a public issue or pull request. Report it privately, as described in [SECURITY.md](SECURITY.md).

## Commit messages

A commit message describes how things are after the change, not how they were before it. Mention the earlier state only where the change can't be explained without it, as in a bug fix commit.

## Architecture

Everything is under `src/main/java/org/utplsql/cli`.

- **Entry point**: `Cli.main` parses the arguments with picocli on `UtplsqlPicocliCommand`, which declares the subcommands `run` (`RunPicocliCommand`), `info` (`VersionInfoCommand`), `reporters` (`ReportersCommand`) and `help`. Subcommands implement `ICommand.run()`, handle their own exceptions and return the process exit code. Quote trimming is on (`setTrimQuotes(true)`).
- **`run`**: `RunPicocliCommand` holds the picocli options, including the `-f`/`-o`/`-s` reporter groups and the `-source_path`/`-test_path` file-mapping groups, and builds an immutable `config/RunCommandConfig`. `RunAction` configures logging (`LoggerConfiguration`) and locale (`LocaleInitializer`, from `LC_ALL` or `LANG`), opens a data source with one connection per reporter plus two, checks compatibility with the framework through `CompatibilityProxy`, and creates the reporters. It then runs the `TestRunner` (`RunTestRunnerTask`) and one output-gathering task per reporter in parallel on an executor, bounded by `--timeout`. Failed tests map to `--failure-exit-code`. `RunAction.run()` retries when the creation of the runner statement gets stuck (`--ora-stuck-timeout`).
- **Reporters**: `ReporterManager` turns the reporter options into `ReporterOptions` (default `UT_DOCUMENTATION_REPORTER`; at most one reporter may write to screen) and writes each reporter's output to a file, the screen or both. `ReporterFactoryProvider` replaces the HTML coverage reporter with `reporters/LocalAssetsCoverageHTMLReporter`, which copies the report's assets next to the output file.
- **File mappings**: `-source_path` and `-test_path` are resolved relative to the working directory with `FileWalker` and passed to the `TestRunner` as `FileMapperOptions`.
- **Connections**: `ConnectionConfig` (in the root package) parses the connect string (`user/password@connect`, `/@TNSName` for a wallet, quoted user names and passwords, `as sysdba`) and masks credentials. `config/ConnectionConfig` is only the base class of `RunCommandConfig` holding the raw string. `DataSourceProvider` requires the Oracle JDBC driver and falls back to `$ORACLE_HOME/network/admin` for `tnsnames.ora` when neither `oracle.net.tns_admin` nor `TNS_ADMIN` is set. `datasource/TestedDataSourceProvider` creates the data source and turns `NLS_LANG` into `ALTER SESSION` statements.
- **Version**: `src/main/resources/utplsql-cli.version` is filtered by Maven (`${project.version}.${travisBuildNumber}`, the build number being `local` unless set) and read by `CliVersionInfo`.

## Publishing a new release

To publish a new release, run the [Release workflow](https://github.com/utPLSQL/utPLSQL-cli/actions/workflows/release.yml). Provide the release version and, optionally, the next snapshot version (default: the patch version incremented).

The workflow builds `utPLSQL-cli.zip` and its SHA-256 checksum, attests their build provenance, tags the release, bumps `pom.xml` to the next `-SNAPSHOT`, creates the GitHub release with both files and announces it through `utPLSQL/.github/actions/announce-release`. The announcement uses the `API_TOKEN_GITHUB` secret, which should come from the organization. A stale repository-level secret with the same name overrides it and makes the announcement step fail with `401 Bad credentials`.

The workflow doesn't change the `utplsql-java-api.version` property. Check it before releasing: a `-SNAPSHOT` there goes into the release as it is.
