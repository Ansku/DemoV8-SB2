# Vaadin 25 Demo project using Spring Boot 4.0.5

Migrated from Vaadin 8 and Spring Boot 2 with the help of Dragonfly and GitHub Copilot.

GitHub Copilot has been used to modify parts of this project at various stages (also pre-migration).
Agents: GPT-4.1, GPT-5.2, GPT-5.3-Codex, Claude Sonnet 4.6, Claude Opus 4.6, Claude Opus 4.7.

# Developer guide

## Prerequisites

- **JDK 21** (the project targets Java 21).
- **Maven** — no local install required, use the bundled wrapper (`./mvnw`, or `mvnw.cmd` on Windows).
- A **Vaadin Pro subscription** is required for the commercial add-ons (Charts, TestBench). See the [License](#license) section.

The project is a standard Maven project and can be imported into any IDE (IntelliJ IDEA, Eclipse, VS Code) as a Maven project.

## Running the project

From the command line:

```bash
./mvnw spring-boot:run
```

Or from your IDE, run the main class `src/main/java/com/demo/application/Application.java` as a Java application.

Wait for the application to start, then open **http://localhost:8686/** in your browser.

### Sample logins

The database is seeded on startup (see `DemoDataInitializer`) with these accounts:

| Username | Password | Role  |
| -------- | -------- | ----- |
| `Admin`  | `admin`  | ADMIN |
| `Super`  | `super`  | ADMIN |
| `Guest`  | `guest`  | USER  |
| `User1`  | `user1`  | USER  |

(additional `User2`, `User3`, … accounts follow the same `userN` password pattern.)

### About the port

This project uses a custom port (`8686`) instead of the default `8080` to avoid conflicts with
another project used during development. It is defined as `server.port=${PORT:8686}` in
`src/main/resources/application.properties`, so you can override it with the `PORT` environment
variable or by editing that file.

## Building the project

A development (unoptimized) build:

```bash
./mvnw clean package
```

A **production** build (optimized frontend bundle, minified, no dev-mode tooling) uses the `production` profile:

```bash
./mvnw clean package -Pproduction
```

The resulting executable jar is produced under `target/` and can be run with:

```bash
java -jar target/*.jar
```

## Running the tests

Run the full test suite (unit + Vaadin UI unit tests):

```bash
./mvnw test
```

To run a single test class:

```bash
./mvnw test -Dtest=ProductViewTest
```

> **Note:** UI tests use the Vaadin test utilities and TestBench, which require a valid Vaadin Pro
> subscription license on the machine running them.

# License

The code in this repository is distributed under Apache 2 license, but
Vaadin Commercial License and Service Terms apply for some dependencies.

Vaadin Pro subscription is required for using Charts and TestBench products.

See [https://vaadin.com/pricing](https://vaadin.com/pricing) for currently available options.