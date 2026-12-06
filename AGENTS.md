# Agent instructions

This file holds only the rules specific to AI coding agents. Everything else, including setup, commands, architecture, coding standards, engineering principles, refactoring, tests, security, commit messages and releasing, is in [CONTRIBUTING.md](CONTRIBUTING.md). Read it first and follow it.

## Before making changes

- Inspect the relevant class and its tests before editing.
- Check whether the change touches a command-line option, its default, an exit code or console output. Users' scripts depend on them, so change them only if the task calls for it, and say so.
- If the change needs something utPLSQL-java-api doesn't provide, say so instead of working around it in the CLI. Look up API behavior in its sources or javadoc for the version in `pom.xml`, not from memory.
- Ignore `target/`. It is build output.

## Verification

- Use the commands documented in `CONTRIBUTING.md`. Don't guess at project commands.
- Run the narrowest relevant check first, then the wider ones.
- Integration tests need the database described in `CONTRIBUTING.md`. If it isn't available, run the unit tests and say that the integration tests were not run.
- Report which checks you ran and their results. If a check could not be run, say which one and why.
- Never claim a check passed unless you ran it. That includes the CI matrix and the SonarCloud scan.
- Don't present an unmeasured performance improvement as established.

## Commits and project files

- Don't commit secrets or local configuration.
- Don't commit what the install scripts leave in `.github/scripts/` (`utPLSQL-demo-project/`, `demo_project.sh.tmp`).
- Don't change `utplsql-java-api.version` in `pom.xml` unless the task calls for it.

## Local environment and safety

- Don't remove or recreate a local database container without explicit authorization. Doing so deletes its contents.
- Run the tests and install scripts only against a database meant for them. Check what `DB_URL` and the container named `oracle` point to before running them: the scripts create users and install objects as SYS.
- Don't expose credentials in output. Connect strings contain passwords; mask them as the code does.
- If you find a possible security vulnerability, don't put it in a public issue or pull request. Tell the user, and point them to `SECURITY.md`.
