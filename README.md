# student-rest-poc

A small **Student CRUD REST API** (Spring Boot + **JdbcTemplate**, Java 21) used as a *governed*
application to demonstrate the Code Governance PR gate.

Every pull request is validated by the central, private **`code-governance-validator`** via the
workflow in `.github/workflows/code-governance.yml`. The validator checks engineering conventions
and **blocks the merge** when a mandatory rule fails:

| Policy | Rule |
|--------|------|
| `JAVA-001` | Java compiler target must be **21 or 25** |
| `DB-001`   | No runtime ORM/JPA (Hibernate, `spring-boot-starter-data-jpa`) — use **JDBC** |

This app deliberately *follows* the conventions (JDBC, Java 21), so it passes. Open a PR that
violates one (e.g. add `spring-boot-starter-data-jpa`, or set Java 17) to watch the check go red
and the merge get blocked.

## Run locally
```bash
mvn spring-boot:run
# then:
curl localhost:8080/api/students
```

## API
- `GET    /api/students`
- `GET    /api/students/{id}`
- `POST   /api/students`      (body: `{"name":"...","email":"..."}`)
- `PUT    /api/students/{id}`
- `DELETE /api/students/{id}`
