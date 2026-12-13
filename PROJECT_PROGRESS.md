# PulseLink — Progress Log

_Last updated: 2026-12-13, session 1_

## Current status (read this first)

| Area | State |
|---|---|
| Source code (backend, REST API, security, Vaadin views, CSS theme) | **Written, complete first version** |
| Docker files, README, API test script, Postman collection, unit tests | **Written** |
| Java syntax check (all 36 `.java` files parsed with `java-parser`) | **Passed** |
| `mvn compile` / `mvn test` | **NOT RUN** — build sandbox cannot reach Maven Central |
| `docker compose up --build` | **NOT RUN** — build sandbox cannot reach Docker Hub |
| Browser / API end-to-end tests | **NOT RUN** (depends on the two above) |

Everything below "Not run" is untested. Treat the code as an unbuilt first
version until the verification steps at the bottom have been run.

## Git

* Repo: https://github.com/Amrutha8Hasini/JAVA2_EL (was empty: no commits on any branch)
* Local clone on the team Mac: `/Users/ashrith/Developer/GitHub/Amrutha8Hasini/JAVA2_EL`
* Branch: `pulselink-fullstack` (created from an empty history)
* Nothing has been pushed. Push only after the team approves.

## Completed

1. Analysed `BloodDonorFinder (1).java` (6 members, 9 menu options) and
   `PulseLink.html` (palette, Inter + Plus Jakarta Sans fonts, cards, badges,
   18 fictional Mysuru demo donors).
2. `PROJECT_REQUIREMENTS.md` (summary + full original brief).
3. Backend
   * `model/Donor` (Member 1: same fields, constructor, `display()`),
     `UserAccount`, `Role`, `ContactRequest`.
   * `repository/DonorRepository` (derived queries for both searches,
     unique phone index), `UserAccountRepository`, `ContactRequestRepository`.
   * `service/DonorValidator` (Member 2: `readText`, `readInteger`,
     `readBloodGroup`, `readAge`, `readPhone`, `readDonorId`, `bloodGroups[]`).
   * `service/DonorService` (Members 2–6: `findDonor`, `registerDonor`,
     `searchByBloodGroupAndLocation`, `searchByBloodGroup`,
     `updateAvailability`, `displayAllDonors`, `updateDonorDetails`,
     `deleteDonor`, `sortDonors`).
   * `service/AccountService` (UserDetailsService, donor self-registration with
     login), `ContactRequestService` (consent-based contact).
   * `security/SecurityConfig` (VaadinWebSecurity, login view, Vaadin CSRF),
     `ApiSecurityConfig` (stateless HTTP Basic chain for `/api/**`),
     `PasswordConfig` (BCrypt), `CurrentUser`.
   * `api/DonorController` (7 endpoints), DTOs, `ApiExceptionHandler`
     (400/403/404/409 JSON).
   * `config/DataSeeder` (admin from env vars; 20 fictional donors 101–120 with
     demo logins, only into an empty DB).
4. Frontend (Vaadin Flow): `MainLayout` (top nav, mobile menu, footer),
   `HomeView`, `FindDonorsView`, `RegisterDonorView`, `ManageDonorsView`,
   `AvailabilityView`, `LoginView`, `AboutView`, helper `Ui`.
   Theme: `src/main/frontend/themes/pulselink/styles.css` + `theme.json`.
5. `Dockerfile` (multi-stage, maven:3.9-eclipse-temurin-21 → eclipse-temurin:21-jre),
   `compose.yaml` (app + mongo:7.0 + `mongo-data` volume + healthcheck),
   `.dockerignore`, `.gitignore`, `.env.example`.
6. Tests: `DonorValidatorTest`, `DonorServiceTest` (Mockito, no DB needed).
   `scripts/api-test.sh` (≈30 end-to-end checks incl. permissions and privacy).
   `docs/PulseLink.postman_collection.json`.
7. `README.md`.
8. Original reference files copied unmodified into `reference/`
   (sha256 `fab60b37…` for the .java, `b2181817…` for the .html).

## Technical decisions

| Decision | Reason |
|---|---|
| Spring Boot **3.5.3**, Vaadin **24.8.0**, Java 21, MongoDB **7.0** | Stable, mutually compatible (Vaadin 24.8 targets Spring Boot 3.5). Versions chosen without network access — if Maven reports a version as missing, bump to the latest 3.5.x / 24.8.x. |
| Donor ID is MongoDB `_id` (int) | Uniqueness guaranteed by the database, mirrors the original `id` |
| `insert()` for registration | MongoDB refuses an existing `_id` even under a race |
| Location search uses Spring Data `IgnoreCase` (exact match, case-insensitive) | Same semantics as the original `equalsIgnoreCase` |
| Locations stored as the area name ("Gokulam"), not "Gokulam, Mysuru" | So the exact-match search is usable |
| Sorting done in Java with the original comparator | Mongo sorts case-sensitively; the original used `name.toLowerCase()` |
| Separate stateless API filter chain with HTTP Basic, CSRF off for `/api/**` only | No cookies accepted on the API, so CSRF is not applicable; the UI keeps Vaadin's CSRF |
| Public search hides phone + age; contact requests instead | Privacy / consent requirement |
| Demo credentials as defaults in `compose.yaml` | `docker compose up --build` works with no extra setup; clearly fictional; overridable via `.env` |
| Admin password: if env var empty, a random one is generated and logged once | Never ships a hard-coded password in the jar |
| `PulseLink(5).html` in the brief is the file `PulseLink.html` | That is the only HTML file provided |

## Commands executed (session 1)

* `java -version` → OpenJDK 21.0.13 (cloud sandbox); Maven 3.9.11 present.
* `curl https://repo.maven.apache.org/...` → **403 blocked by sandbox network policy**.
* `docker pull mongo:7.0` → **403 blocked** (Docker Hub not allowed).
* `node check.js $(find src -name '*.java')` with npm `java-parser@2` → `checked 36 bad 0`.

## Known errors / risks

* Not compiled. Possible API mismatches with Vaadin 24.8 were reviewed by hand
  (e.g. `Anchor.setRouterIgnore`, `Select.setPrefixComponent`,
  `VaadinIcon.DROP`, `ENVELOPE_OPEN_O`); the first `mvn compile` will confirm.
* `AntPathRequestMatcher` is deprecated in Spring Security 6.5 (warning only).

## Next steps (exact)

1. On a machine with internet (e.g. the team Mac):
   `cd JAVA2_EL && git checkout pulselink-fullstack && mvn -q test`
   Fix any compile errors, re-run until green.
2. `docker compose up --build`, open http://localhost:8080, log in as
   `admin / PulseLink@Admin1` and `aarav / Donor@12345`.
3. `./scripts/api-test.sh` → expect `Failed: 0`.
4. Persistence: `docker compose down && docker compose up` → changes still there.
5. Check pages at desktop width and at 390 px (mobile menu, cards, table scroll).
6. Record results here, commit, then ask the team before `git push -u origin pulselink-fullstack`.
