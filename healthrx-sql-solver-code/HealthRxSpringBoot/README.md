# HealthRx SQL Solver (Spring Boot)

A Spring Boot app that, **on startup**:
1. Calls the **generateWebhook** API to obtain a `webhook` and a JWT `accessToken`.
2. Selects the correct SQL based on the **last two digits** of your `regNo` (odd ⇒ Question 1, even ⇒ Question 2).
3. Reads the final SQL from `src/main/resources/queries/q1.sql` or `q2.sql`.
4. Stores it to `target/solution.txt` and **submits** it to the `webhook` with the JWT in the `Authorization` header.

> No controller hits are required; the flow runs automatically at startup via `ApplicationRunner`.

---

## Build & Run

### Prereqs
- Java 17+
- Maven 3.9+ (or use the Maven wrapper if you add it)

### Configure
Edit `src/main/resources/application.properties`:
```properties
solver.name=John Doe
solver.regNo=REG12347
solver.email=john@example.com
```

Put your actual answers into:
- `src/main/resources/queries/q1.sql`
- `src/main/resources/queries/q2.sql`

### Build JAR
```bash
mvn clean package
```
The fat jar will be generated at:
```
target/healthrx-sql-solver-1.0.0.jar
```

### Run
```bash
java -jar target/healthrx-sql-solver-1.0.0.jar
```

The app will:
- POST to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- Decide which SQL to use (odd/even last two digits of `regNo`)
- Save the SQL to `target/solution.txt`
- POST `{"finalQuery":"..."}` to the returned `webhook` with header `Authorization: <accessToken>`

If the `webhook` is blank, it will fallback to:
`https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`

---

## Repo Checklist (what to submit)
- **Code** (this entire project)
- **Final JAR output** (`target/healthrx-sql-solver-1.0.0.jar` after you build)
- **RAW GitHub link to the JAR** (e.g. `https://raw.githubusercontent.com/<you>/healthrx-sql-solver/main/target/healthrx-sql-solver-1.0.0.jar`)

> Tip: GitHub blocks LFS-like big binaries sometimes; if raw link fails, attach the JAR to a GitHub Release and share that URL instead.

---

## Notes
- Uses `RestTemplate`.
- JWT is sent verbatim in the `Authorization` header as required.
- No REST controllers are exposed; all logic runs on startup.
