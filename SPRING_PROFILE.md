# Spring profiles

Spring loads the common settings from `application.yaml` and then overlays
the selected profile file:

```text
application.yaml
application-{profile}.yaml
```

The available profile IDs are:

| Profile ID | File | Intended use |
| --- | --- | --- |
| `dev` | `application-dev.yaml` | Local development; default profile |
| `alpha` | `application-alpha.yaml` | Alpha environment |
| `beta` | `application-beta.yaml` | Beta environment |
| `stg` | `application-stg.yaml` | Staging environment |
| `prod` | `application-prod.yaml` | Production environment |

If no profile is supplied, the application uses `dev` because
`application.yaml` sets `spring.profiles.default: dev`.

## Select a profile

For local development with Maven:

```bash
mvn spring-boot:run
```

To select another profile with Maven:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=alpha
```

For a packaged JAR:

```bash
java -jar app.jar --spring.profiles.active=stg
```

Using the environment variable is recommended for deployments:

```bash
export SPRING_PROFILES_ACTIVE=prod
java -jar app.jar
```

In IntelliJ IDEA, open **Run/Debug Configurations**, then set **Active
profiles** to the required ID, such as `dev` or `alpha`.

Do not add `spring.profiles.active` to `application.yaml` when deploying. Set
the profile externally so the same artifact can be used in every environment.

## Environment variables

All profiles use environment variables for credentials and JWT settings:

```bash
export DATASOURCE_URL="jdbc:mariadb://db-host:3306/timesheet"
export DATASOURCE_USERNAME="timesheet_user"
export DATASOURCE_PASSWORD="change-me"
export SIGNER_KEY="change-me-to-a-long-random-key"
export VALID_DURATION=3600
export REFRESH_DURATION=604800
```

`dev` uses a local database URL by default and enables Hibernate schema
updates and SQL logging. `alpha` and `beta` default to validation mode and
allow `JPA_DDL_AUTO` to be overridden. `stg` and `prod` require
`DATASOURCE_URL` and default to `validate`:

```bash
export JPA_DDL_AUTO=validate
```

The optional `.env` file is imported for local development. Do not commit
secrets in `.env` or in any profile YAML file.
