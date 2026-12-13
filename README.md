# PulseLink — Blood Donor Finder and Management System

PulseLink is a full-stack Java web application that helps people in Mysuru find
available blood donors. It grew out of our team's console program
`BloodDonorFinder.java` (Java Experiential Learning, NIE Mysore, team of six)
and an earlier `PulseLink.html` design prototype.

| Layer | Technology |
|---|---|
| Frontend | Vaadin Flow 24.8 (UI written in Java) + custom CSS theme |
| Backend | Spring Boot 3.5 (Java 21), REST API |
| Security | Spring Security: BCrypt passwords, ADMIN / DONOR roles |
| Database | MongoDB 7 via Spring Data MongoDB (database `pulselink`) |
| Build / run | Maven, Docker, Docker Compose |

## Run it (Docker Desktop on macOS or Windows)

```bash
git clone https://github.com/Amrutha8Hasini/PulseLink.git
cd PulseLink
docker compose up --build
```

The first build downloads Maven dependencies and Node.js for the Vaadin
frontend bundle, so it takes a few minutes. Then open **http://localhost:8080**.

| Command | What it does |
|---|---|
| `docker compose up --build` | Build and start the app and MongoDB |
| `docker compose down` | Stop (donor data is kept in the `mongo-data` volume) |
| `docker compose down -v` | Stop and delete all data (demo data is re-inserted on next start) |
| `docker compose logs -f app` | Follow the application log |

### Demo accounts (local testing only)

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `PulseLink@Admin1` |
| Donor (any demo donor) | first name in lower case, e.g. `aarav`, `sneha`, `meghana` | `Donor@12345` |

These defaults live in `compose.yaml`. To change them, copy `.env.example` to
`.env` and edit it — `.env` is ignored by git. The 20 demo donors (IDs
101–120) and their phone numbers are fictional and are only inserted into an
empty database.

### Run without Docker (optional)

Needs Java 21, Maven 3.9 and a MongoDB on `localhost:27017`
(for example `docker compose up mongodb`).

```bash
export PULSELINK_ADMIN_PASSWORD=PulseLink@Admin1
export PULSELINK_DEMO_DONOR_PASSWORD=Donor@12345
mvn spring-boot:run
```

## Pages

| Page | URL | Who |
|---|---|---|
| Home | `/` | everyone |
| Find Donors | `/find` | everyone |
| Register Donor | `/register` | everyone (admins can register donors without a login) |
| My Availability | `/availability` | logged-in donors |
| Manage Donors | `/manage` | administrators |
| Login | `/login` | everyone |
| About | `/about` | everyone |

## How the six members' code was carried over

| Member | Original (console) | Now |
|---|---|---|
| 1 | `class Donor`, constructor, `display()` | `model/Donor.java` — same fields, constructor and `display()`, stored as a MongoDB document |
| 2 | `bloodGroups[]`, `findDonor`, `readText`, `readInteger`, `readBloodGroup`, `readAge`, `readPhone` | `service/DonorValidator.java` (same rules and messages) and `DonorService.findDonor` |
| 3 | `registerDonor()` | `DonorService.registerDonor()`; form in `views/RegisterDonorView.java` |
| 4 | `searchByBloodGroupAndLocation()`, `searchByBloodGroup()` | same method names in `DonorService`, MongoDB queries in `DonorRepository`; page `views/FindDonorsView.java` |
| 5 | `updateAvailability()`, `displayAllDonors()`, `updateDonorDetails()`, `deleteDonor()` | same method names in `DonorService`; pages `ManageDonorsView` and `AvailabilityView` |
| 6 | `sortDonors()`, `main()` menu | `DonorService.sortDonors()` (same case-insensitive comparator); menu → `views/MainLayout.java` navigation |

What changed in the conversion:

* `Scanner` input → Vaadin forms; each `read…()` method now validates a value
  instead of asking again.
* `System.out.println` → cards, tables, notifications and messages.
* `static ArrayList<Donor> donors` → MongoDB collection `donors`.
* Console menu → website navigation and buttons.

## Validation rules (frontend and backend)

* Donor ID: positive and unique (it is MongoDB's `_id`).
* Name and location: not empty.
* Age: 18 – 65.
* Blood group: A+, A-, B+, B-, AB+, AB-, O+, O-.
* Phone: exactly 10 digits and unique (unique index on `phone`).

The registration form checks each field as it is filled in (using the same
`DonorValidator`), and `DonorService` checks everything again before saving.

## REST API

Base URL `http://localhost:8080`. Authentication: HTTP Basic. Errors are JSON
(`status`, `error`, `message`, `fieldErrors`).

| Method | Endpoint | Access | Success |
|---|---|---|---|
| POST | `/api/donors` | public (needs `"consentToContact": true`) | 201 |
| GET | `/api/donors?q=&bloodGroup=&available=` | admin: all, sorted by name; donor: own record | 200 |
| GET | `/api/donors/{id}` | admin or owner | 200 |
| GET | `/api/donors/search?bloodGroup=&location=` | public; available donors only, no phone numbers | 200 |
| PUT | `/api/donors/{id}` | admin or owner | 200 |
| PATCH | `/api/donors/{id}/availability` body `{"available": false}` | admin or owner | 200 |
| DELETE | `/api/donors/{id}` | admin | 204 |

Error codes: 400 invalid input, 401 not logged in, 403 not allowed, 404 donor
not found, 409 duplicate donor ID / phone / username.

> In URLs, `+` must be written as `%2B` (e.g. `bloodGroup=O%2B`).

### curl examples

```bash
# Public search: blood group + location (searchByBloodGroupAndLocation)
curl "http://localhost:8080/api/donors/search?bloodGroup=O%2B&location=gokulam"

# Public search: blood group only (searchByBloodGroup)
curl "http://localhost:8080/api/donors/search?bloodGroup=A%2B"

# Register a donor (optionally with a login)
curl -X POST http://localhost:8080/api/donors -H "Content-Type: application/json" \
  -d '{"id":9001,"name":"Test Donor","age":30,"bloodGroup":"B-","location":"Hebbal","phone":"9999990001","consentToContact":true,"username":"testdonor","password":"Test@1234"}'

# All donors (admin)
curl -u admin:PulseLink@Admin1 http://localhost:8080/api/donors

# Update details / availability / delete
curl -u admin:PulseLink@Admin1 -X PUT http://localhost:8080/api/donors/9001 -H "Content-Type: application/json" \
  -d '{"name":"Test Donor","age":31,"bloodGroup":"B-","location":"Hebbal","phone":"9999990001"}'
curl -u testdonor:Test@1234 -X PATCH http://localhost:8080/api/donors/9001/availability \
  -H "Content-Type: application/json" -d '{"available":false}'
curl -u admin:PulseLink@Admin1 -X DELETE http://localhost:8080/api/donors/9001
```

Automated check of every endpoint, status code and permission rule (macOS,
Linux or Git Bash on Windows, while the app is running):

```bash
./scripts/api-test.sh
```

A Postman collection is in [`docs/PulseLink.postman_collection.json`](docs/PulseLink.postman_collection.json).

## Security and privacy

* Passwords are stored as BCrypt hashes; no real credentials are in the repository.
* Manage Donors and `DELETE /api/donors/{id}` are admin-only. Donors can only
  read or change their own record (ownership check in `DonorController` and
  `AvailabilityView`).
* The website uses Vaadin's built-in CSRF protection. The REST API is
  stateless (HTTP Basic on every call, no session cookie), so browser cookies
  cannot be used to forge API calls.
* Public search never returns phone numbers or ages. People reach a donor by
  sending a **contact request**; only that donor sees it, on My Availability.
* Donors give consent when they register, and can hide themselves from
  search at any time by switching to Unavailable.
* Deleting a donor also deletes their login and contact requests.

## Project structure

```
src/main/java/com/pulselink/
  PulseLinkApplication.java     Spring Boot entry point + Vaadin app shell
  model/        Donor, UserAccount, Role, ContactRequest
  repository/   Spring Data MongoDB repositories
  service/      DonorService, DonorValidator, AccountService, ContactRequestService
  api/          DonorController (REST), DTOs, ApiExceptionHandler
  security/     SecurityConfig (website), ApiSecurityConfig (REST), CurrentUser
  config/       DataSeeder (admin account + demo donors)
  views/        MainLayout and the seven Vaadin pages
src/main/frontend/themes/pulselink/   CSS theme (PulseLink colour palette)
src/test/java/                        JUnit tests for validation and service logic
scripts/api-test.sh                   REST API smoke test
docs/                                 Postman collection for the REST API
```

## Tests

```bash
mvn test                 # unit tests (no database needed)
./scripts/api-test.sh    # end-to-end API checks against a running app
```

No Maven installed? Run the unit tests in Docker instead:

```bash
docker run --rm -v "$PWD":/src -w /src maven:3.9-eclipse-temurin-21 mvn -B test
```

Latest results (Docker Desktop on macOS, 13 Dec 2026):

| Check | Result |
|---|---|
| Unit tests (`DonorValidatorTest`, `DonorServiceTest`) | 17 run, 0 failures |
| API test script (30 checks: search, validation, duplicates, login, permissions, privacy) | 30 passed, 0 failed |
| Browser check of every page (desktop and 390 px mobile) | All pages load and are styled; admin and donor logins work |

If a page ever looks unstyled after a rebuild, hard-refresh the browser
(Cmd+Shift+R on macOS, Ctrl+Shift+R on Windows) to drop the cached copy.

## Disclaimer

PulseLink is an educational project. Registration does not establish medical
eligibility to donate blood; eligibility is always assessed by a licensed blood
bank. All demonstration names and phone numbers are fictional.
