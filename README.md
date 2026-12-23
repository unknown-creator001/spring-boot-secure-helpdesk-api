# Secure Helpdesk API

A REST API with OAuth2 bearer tokens, role-based access control and ownership checks. A local Keycloak realm supplies signed JWTs.

## Starter branch

Implement the TODOs before consulting the reference. Tests intentionally fail until complete.

## Learning workflow

Use **starter** to implement the commented TODOs independently. **main** is the full reference. Read LEARNING.md and practice each milestone before looking at the solution. The supplied tests compile in starter but intentionally fail until implementation.

Requirements: Java 17+, Maven 3.9 recommended, Git, terminal/IDE. Docker with Compose v2 is also required.

    git clone https://github.com/unknown-creator001/spring-boot-secure-helpdesk-api.git
    cd spring-boot-secure-helpdesk-api
    git switch starter
    git switch -c my-learning

    docker compose up -d
    mvn spring-boot:run

Read API.md for local token acquisition and curl commands. Run mvn verify without Keycloak for mocked JWT integration tests.

Use mvn verify to run the automated tests and create a build. GitHub Actions verifies main and compiles starter. Commit each completed milestone on your learning branch.

## Boundaries

An in-memory repository isolates the security lessons; replace it with a durable database as an exercise. The local realm uses development-only passwords and a direct-grant flow for curl practice, not a recommended production login flow.

Educational use only, synthetic data only. Never deploy tutorial credentials or unauthenticated services to public networks.
