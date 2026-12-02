# AGENTS.md — ddm-form-data-storage

> Global code style, Javadoc rules, environment config policy, Git conventions,
> and prohibited operations are defined in the Global CLAUDE.md.
> This file covers only what is specific to this multi-module library.

## Build & Test

```shell
mvn verify                                   # full build, all modules
mvn package -DskipTests                      # build without tests
mvn verify -pl ddm-form-data-storage-ceph
mvn verify -pl ddm-form-data-storage-application-context
mvn test -Dtest=CephFormDataStorageServiceTest
```

Root `pom.xml` is a `pom` aggregator with no sources of its own — only
`<dependencyManagement>` (all dependency versions) and SonarQube config. Each module
declares its own dependencies without versions.

## Modules

| Module | Base package | Responsibility |
|---|---|---|
| `ddm-form-data-storage-ceph` | `storage.ceph` | Form data and file storage in Ceph S3 |
| `ddm-form-data-storage-application-context` | `storage.context` | Application context (vars/steps) via external context service |

Modules do not depend on each other; each is consumed independently.

## Ceph Module

```
CephStorageServiceFactory
    └── CephFormDataStorageService
            └── CephFormDataRepository  (extends BaseCephRepository)
                    └── ddm-ceph-client (CephService)
```

- `factory/CephStorageServiceFactory` — entry point, builds `CephFormDataStorageService`.
- `repository/BaseCephRepository` — template method (`execute(...)`); the **only** place
  that translates Ceph infrastructure errors into `FormDataRepository*Exception`.
- `service/FormDataKeyProvider` (+ `impl/FormDataKeyProviderImpl`) — builds storage keys:
  `process/%s/task/%s`, `process-definition/%s/start-form/%s`, plus the
  `lowcode_..._system_signature_ceph_key` family for system signatures.
- `dto/FormDataDto` — the payload; carries `accessToken` serialized as `x-access-token`.

## Application Context Module

```
ApplicationContextServiceFactory
    └── ApplicationContextService
            ├── vars()  → MongoVarsContextRepository
            └── steps() → MongoStepsContextRepository
                    └── ExternalContextService (Feign)
                            + IdmService.getClientAccessToken() as bearer token
```

- `factory/ApplicationContextServiceFactory` — entry point, wires one repository per
  `ApplicationContextType` (`VARS`, `STEPS`).
- `service/ApplicationContextService` — facade exposing `.vars()` / `.steps()`.
- `repository/impl/Mongo{Vars,Steps}ContextRepository` — despite the name, these do
  **not** talk to MongoDB directly. They call `ExternalContextService` (Feign client from
  `application-external-context-client`); "Mongo" refers to that service's backing store.

## Security

No Spring Security in this library — callers handle authentication. Feign calls carry a
bearer token from `IdmService.getClientAccessToken()`.

## Testing

- Unit tests: `src/test/java/*Test.java`, JUnit 5 + Mockito, no Spring context. Both modules.
- Integration tests: `src/it/java/*IT.java`, application-context module only
  (`MongoApplicationContextServiceIT` / `BaseMongoIT`), `@SpringBootTest` + WireMock
  standing in for the external context service.
- Ceph `repository/` package is excluded from SonarQube coverage (`sonar.coverage.exclusions`
  in root `pom.xml`); application-context repositories are **not** excluded and need real tests.

```java
@ExtendWith(MockitoExtension.class)
class SomeServiceTest {

  @Mock
  private SomeDependency dependency;

  private SomeService service;

  @BeforeEach
  void setUp() {
    service = new SomeService(dependency);
  }

  @Test
  void shouldReturnFormDataWhenKeyExists() {
    // given
    var key = "process/proc-1/task/task-1";
    when(dependency.get(key)).thenReturn(Optional.of(new FormDataDto()));
    // when / then
    assertThat(service.getFormData(key)).isPresent();
  }
}
```

## Code Style

| Lombok | When to use |
|---|---|
| `@Data` | Config POJOs, simple model classes |
| `@Builder` + `@NoArgsConstructor` + `@AllArgsConstructor` | DTOs |
| `@RequiredArgsConstructor` | Classes with `final` fields (repositories, services) |
| `@Slf4j` | Any class that logs |
| `@SneakyThrows` | Tests only — never in production code |

- Custom exceptions extend `RuntimeException` with `(String message, Throwable cause)`.
- `@NonNull`/`@Nullable`: Ceph module uses `org.springframework.lang`, application-context
  module uses `org.jspecify.annotations` — follow whichever module you're in.
- Never throw checked exceptions from the public API.
- Config POJOs (`@Data`) have **no default values** — fields stay `null` so Spring fails
  fast on missing bindings.
- Use `var` for local variable type inference.
- All public and package-private classes/methods need `/** */` Javadoc
  (`{@link}`, `{@code}`, `@param`, `@return`, `@throws`); `//` only for short inline notes.
- Test methods: `shouldXxxWhenYyy`. Constants: `UPPER_SNAKE_CASE`.
