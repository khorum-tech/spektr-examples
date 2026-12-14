# Spektr examples

Sample applications that use [Spektr](https://github.com/khorum-tech/spektr) as a mock server in their integration tests.
Each example consumes the published Spektr artifacts and Docker image, the same way your own project would.

## Layout

```
common/                         # Shared domain models (JAXB + Jackson annotated), no framework
spring/
├── ghost-book/                 # SOAP service (Spring WS) that calls haunted-house-tracker over REST
│   └── test-api/               # Spektr module that mocks haunted-house-tracker's REST API
├── haunted-house-tracker/      # REST service that calls ghost-book over SOAP
│   └── test-api/               # Spektr module that mocks ghost-book's SOAP API
└── docker/                     # Docker Compose setup and the endpoint JARs Spektr loads
```

Micronaut and plain (no framework) examples will sit beside `spring/` as `micronaut/` and `plain/`.

## How the two Spring apps fit together

```
┌─────────────────────┐         SOAP          ┌─────────────────────┐
│   Haunted House     │ ───────────────────▶  │     Ghost Book      │
│      Tracker        │                       │                     │
│    (REST API)       │  ◀─────────────────── │   (SOAP Service)    │
│                     │         REST          │                     │
└─────────────────────┘                       └─────────────────────┘
       Port 8082                                    Port 8081
```

Each app's tests start Spektr with `@WithSpektr` from [spektr-test](https://github.com/khorum-tech/spektr-test),
load a mock of the *other* app, and point the app under test at it:

| App under test | Mock it loads | How |
|---|---|---|
| haunted-house-tracker | `GhostApi` (SOAP) | `@WithSpektr(endpointJarsPath = "../docker/endpoint-jars")` |
| ghost-book | `HauntedHouseTrackerApi` (REST) | `@WithSpektr(modules = [HauntedHouseTrackerApi::class])`, packaged on the fly |

## Running the tests

You need Java 21 and Docker.

```bash
./gradlew :spring:ghost-book:test :spring:haunted-house-tracker:test
```

The tests use the image tag `spektr:local`. Before they run, the `pullSpektrImage` task pulls
`docker.io/khorum/spektr` at the version set by `spektr-image` in `gradle/libs.versions.toml` and tags it `spektr:local`.

To test against a Spektr you built yourself, build it from the Spektr repository and skip the pull:

```bash
# in the spektr repository
./gradlew :app:jibDockerBuild -Djib.to.image=spektr:local

# here
./gradlew :spring:ghost-book:test :spring:haunted-house-tracker:test -PspektrImage=local
```

## Rebuilding the endpoint JARs

`spring/docker/endpoint-jars` holds the mock JARs that haunted-house-tracker's tests and the Compose setup load.
After changing a `test-api` module, rebuild its JAR with the Spektr Gradle plugin:

```bash
./gradlew :spring:haunted-house-tracker:test-api:cacheAndVersionJar
./gradlew :spring:ghost-book:test-api:cacheAndVersionJar
```

Each run bumps the patch version in that module's `version.txt`, copies the shaded JAR into
`spring/docker/endpoint-jars` and removes the older one. Commit the new JAR with your change.

## Running the apps

```bash
./gradlew :spring:haunted-house-tracker:bootRun
./gradlew :spring:ghost-book:bootRun
```

To run haunted-house-tracker against the Spektr mock instead of a real ghost-book, start Spektr with Compose and use the `test` profile:

```bash
docker compose -f spring/docker/docker-compose.yml up -d
./gradlew :spring:haunted-house-tracker:bootRun --args='--spring.profiles.active=test'
```

The `.http/` folder has IntelliJ HTTP Client requests for both apps.

## License

MIT, see [LICENSE](LICENSE).
