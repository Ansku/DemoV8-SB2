# Vaadin 25 Demo project using Spring Boot 4.0.5

Migrated from Vaadin 8 and Spring Boot 2 with the help of Dragonfly and GitHub Copilot.

GitHub Copilot has been used to modify parts of this project at various stages (also pre-migration).
Agents: GPT-4.1, GPT-5.2, GPT-5.3-Codex, Claude Sonnet 4.6, Claude Opus 4.6, Claude Opus 4.7.

# Running the project

Run `scr/main/java/com/demo/application/Application.java` as a Java application.
Wait for the application to start

Open `http://localhost:8686/` to view the application.

Note: this project uses a custom port instead of the default `8080`.
This avoids conflicts with another project that has been used during the development.
For a 'real' use case the port should be parametrized instead of hardcoded.
You can change the port within the properties file in
`src/main/resources/application.properties`.

# Developing the project

The project can be imported into the IDE of your choice as a Maven project.

# License

The code in this repository is distributed under Apache 2 license, but
Vaadin Commercial License and Service Terms apply for some dependencies.

Vaadin Pro subscription is required for using Charts and TestBench products.

See [https://vaadin.com/pricing](https://vaadin.com/pricing) for currently available options.