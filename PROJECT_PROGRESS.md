# PulseLink — Progress Log

_Last updated: 2026-12-13, session 3_

## Current status (read this first)

| Area | State |
|---|---|
| Source code (backend, REST API, security, Vaadin views, CSS theme) | **Written, complete first version** |
| Docker files, README, API test script, Postman collection, unit tests | **Written** |
| `mvn test` (17 JUnit tests) | **Passed** — `Tests run: 17, Failures: 0, Errors: 0`, BUILD SUCCESS (run on the team Mac in `maven:3.9-eclipse-temurin-21`) |
| `docker compose up --build` | **Works** on Docker Desktop for macOS (Apple silicon); Vaadin runs in production mode |
| `scripts/api-test.sh` (30 checks) | **Passed** — `Passed: 30 Failed: 0` at commit 350cc60 |
| Browser check (Playwright + Chrome) | **Passed** — all pages styled, admin and donor logins work, mobile layout at 390 px |
| Project report | Final PDFs made (kept outside the repo, in `~/Downloads/Amrutha/outputs/report/`) |

## Git

* Repo: https://github.com/Amrutha8Hasini/PulseLink (renamed from JAVA2_EL on 2026-12-13)
* Branch: `main`
* Latest commits: `350cc60` (API 401 fix), `f29e36b` (first full version)
* Never force-push. Ask the team before pushing.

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

## Session 2–3 changes

* **API wrong password returned 302 instead of 401.** Cause: the default HTTP Basic
  entry point calls `sendError(401)`, Tomcat forwards to `/error`, which is covered by
  the website chain and redirected to `/login`. Fix: one JSON entry point for the API
  chain (missing and wrong credentials) and `/error` permitted (commit 350cc60).
* **"Unstyled website" report.** Investigated: Vaadin uses the pre-compiled production
  bundle and serves `VAADIN/themes/pulselink/styles.css` (200, all 193 rules applied in
  a fresh Chrome). The unstyled page was a stale browser cache — hard refresh
  (Cmd+Shift+R) fixes it. No code change needed.
* Repository renamed to **PulseLink**; README, footer link and these docs updated.

## Known errors / risks

* `AntPathRequestMatcher` is deprecated in Spring Security 6.5 (warning only).

## Next steps (exact)

1. After pulling: `docker compose up --build`, then open http://localhost:8080
   (hard refresh with Cmd+Shift+R if the page looks unstyled).
2. Re-run `./scripts/api-test.sh` after any change → expect `Failed: 0`.
3. Not yet checked: persistence across `docker compose down && docker compose up`
   and the website forms clicked through by hand (register, edit, delete dialogs).
