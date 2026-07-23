# Vaadin 8 Demo project using Spring Boot 2.7.18

Vaadin 8 Extended Maintenance provides possibility to use Spring Boot 3 with
Vaadin 8, but this project uses Java 8 so Spring Boot 2 is required.

GitHub Copilot has been used to modify parts of this project at various stages.
Agents: GPT-4.1, GPT-5.2, GPT-5.3-Codex, Claude Sonnet 4.6, Claude Opus 4.6.

# Building the project

The project uses Maven. A Maven wrapper is included, so you don't need a local
Maven installation. Java 8 is required.

```bash
./mvnw clean package
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

This compiles the sources, runs the tests and produces an executable jar in the
`target/` directory.

To build without running the tests:

```bash
./mvnw clean package -DskipTests
```

# Testing the project

Run the test suite with:

```bash
./mvnw test
```

# Running the project

## From the command line

```bash
./mvnw spring-boot:run
```

Or run the packaged jar after building:

```bash
java -jar target/demov8-sb2-1.0-SNAPSHOT.jar
```

## From the IDE

Run `src/main/java/com/demo/application/Application.java` as a Java application.

## Opening the application

Wait for the application to start, then open `http://localhost:8686/` to view it.

Note: this project uses a custom port instead of the default `8080`.
This avoids conflicts with another project that has been used during the development.
For a 'real' use case the port should be parametrized instead of hardcoded.
The port can be overridden with the `PORT` environment variable, or changed in
the properties file `src/main/resources/application.properties`
(`server.port=${PORT:8686}`).

# Developing the project

The project can be imported into the IDE of your choice as a Maven project.

# License

The code in this repository is distributed under Apache 2 license, but
Vaadin Commercial License and Service Terms apply for several dependencies.

The last free Vaadin 8 version was 8.14.3. Newer versions require a paid
Vaadin 8 Extended Maintenance subscription.

Vaadin Pro subscription is required for using Charts and TestBench products.

See [https://vaadin.com/pricing](https://vaadin.com/pricing) for currently available options.