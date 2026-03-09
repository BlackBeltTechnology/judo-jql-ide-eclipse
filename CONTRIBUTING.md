# Contributing to judo-jql-ide-eclipse

## Development Environment

### Required Tools

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 21 | [Azul Zulu](https://www.azul.com/downloads/?version=java-21-lts&package=jdk) recommended |
| Maven | 3.5.4+ | Or use the included wrapper `./mvnw` |
| Git | any recent | GitFlow branching (see [CI Flow](.github/CIFLOW.md)) |

Verify your setup:

```bash
java -version
# Expected: openjdk version "21.x.x" ...

mvn -version
# Expected: Apache Maven 3.x.x ...
```

## Build Commands

```bash
# Run all tests
./mvnw clean test

# Full build (compile + test + package P2 site)
./mvnw clean install

# Run a single test
./mvnw test -pl test -Dtest=NorthwindEsmModelTest
```

## Submitting Issues

Before opening a new issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-jql-ide-eclipse/issues) for existing reports.

When filing a bug, include:

- Output of `java -version` and `mvn -version`
- Relevant `pom.xml` or `.flattened-pom.xml` content
- A minimal reproduction case that demonstrates the failure

A minimal reproduction lets maintainers confirm the bug quickly and ensures we fix the right problem.

File new issues via the [issue form](https://github.com/BlackBeltTechnology/judo-jql-ide-eclipse/issues/new/choose).

## Submitting Pull Requests

This project follows [GitHub's forking model](https://guides.github.com/activities/forking/). Fork the repository and submit pull requests from your fork.

For details on the CI pipeline, branch naming, and version numbering, see the [CI Flow documentation](.github/CIFLOW.md).
