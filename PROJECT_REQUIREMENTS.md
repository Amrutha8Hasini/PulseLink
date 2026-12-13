# PulseLink — Project Requirements (summary + full original brief)

This file is the single source of truth for what PulseLink must be. The full
original brief from the team is reproduced verbatim at the bottom
(section "Original brief").

## Summary

| Item | Value |
|---|---|
| Project | PulseLink — Blood Donor Finder and Management System |
| Course | Java Experiential Learning (3rd semester CSE, NIE Mysore), team of 6 |
| GitHub repo | https://github.com/Amrutha8Hasini/PulseLink (renamed from JAVA2_EL on 2026-12-13; do **not** touch JAVA_EL) |
| Working branch | `main` (never force-push; ask before pushing) |
| Local clone on the team's Mac | `~/Developer/GitHub/Amrutha8Hasini/PulseLink` |
| Reference files (kept unmodified in `reference/`) | `BloodDonorFinder (1).java` (console program, six members), `PulseLink.html` (design reference) |

### Technology stack

Java 21 · Vaadin Flow (Java UI, no React/Angular/Vue) · Spring Boot · MongoDB ·
Spring Data MongoDB · REST API · Spring Security · Maven · CSS ·
Docker + Docker Compose · Git/GitHub.

### Architecture

```
Vaadin views (com.pulselink.views)        REST controllers (com.pulselink.api)
                 \                         /
                  DonorService / AccountService / ContactRequestService
                                  |
                  Spring Data MongoDB repositories
                                  |
                       MongoDB database `pulselink`
```

Both the Vaadin UI and the REST API call the same service layer.

### Pages

Home · Find Donors · Register Donor · Manage Donors (admin) · My Availability
(donor) · Login · About.

### Six members' contributions that must be preserved

| Member | Original code | Where it lives now |
|---|---|---|
| 1 | `class Donor`, constructor, `display()` | `model/Donor.java` |
| 2 | `findDonor`, `readText`, `readInteger`, `readBloodGroup`, `readAge`, `readPhone`, `bloodGroups[]` | `service/DonorValidator.java`, `DonorService.findDonor` |
| 3 | `registerDonor` (positive + unique ID) | `DonorService.registerDonor` |
| 4 | `searchByBloodGroupAndLocation`, `searchByBloodGroup` | `DonorService` |
| 5 | `displayAllDonors`, `updateDonorDetails`, `updateAvailability`, `deleteDonor` | `DonorService` |
| 6 | `sortDonors`, `main` menu navigation | `DonorService.sortDonors`, `views/MainLayout.java` |

### Validation rules (frontend **and** backend)

- Donor ID: positive integer, unique.
- Name, location: not empty.
- Age: 18–65 inclusive.
- Blood group: one of A+, A-, B+, B-, AB+, AB-, O+, O-.
- Phone: exactly 10 digits, unique.

### Search rules

- Exact blood group match; location match is case-insensitive equality (as in
  the original `equalsIgnoreCase`); only available donors are returned.
- Search by blood group only ignores location.

### REST API

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/donors | public (consent required) |
| GET | /api/donors | admin: all; donor: own record |
| GET | /api/donors/{id} | admin or owner |
| GET | /api/donors/search?bloodGroup=&location= | public, phone numbers never returned |
| PUT | /api/donors/{id} | admin or owner |
| PATCH | /api/donors/{id}/availability | admin or owner |
| DELETE | /api/donors/{id} | admin |

### Security and privacy

Admin and donor roles, BCrypt password hashing, role checks on pages and API,
donor ownership checks, CSRF protection on the Vaadin UI (stateless API uses
HTTP Basic, no cookies), phone numbers never shown in public search,
consent captured at registration, demo credentials only via environment
variables / `.env`.

### Deployment

`docker compose up --build` → app on http://localhost:8080 plus MongoDB with a
named persistent volume. Must work on Docker Desktop for macOS (Apple silicon
and Intel) and Windows.

### Continuity

`PROJECT_PROGRESS.md` must always say what is done, what is not, what was run
and the exact next step.

---

## Original brief

_Kept word for word. It still uses the old repository name JAVA2_EL, which is now PulseLink._

### PulseLink — Complete Java Full-Stack Application

### 1. Project Background

I am a third-semester Computer Science student at NIE Mysore. Our team of six members has developed a Blood Donor Finder and Management System called **PulseLink** for our Java Experiential Learning course.

We previously created a console-based Java program and a separate HTML website. Our faculty now requires a properly integrated full-stack application consisting of:

- Frontend
- Backend
- Database
- API

Since this is a Java course, both the frontend application logic and backend must be implemented primarily using Java.

**GitHub repository:**
https://github.com/Amrutha8Hasini/JAVA2_EL

Use JAVA2_EL exclusively for this project. Do not modify my previous JAVA_EL repository.

**Attached reference files:**

- `BloodDonorFinder (1).java` — Original Java program containing all six members' contributions, functionality and validation logic.
- `PulseLink(5).html` — Original website containing the visual design, colour palette, typography, layout and features.

Read and analyse both files completely before beginning development.

I want you to create the actual working application, not simply provide instructions, sample code or a development roadmap.

### 2. Technology Stack

Use the following technologies:

- Java 21 LTS — Programming language
- Vaadin Flow — Java-based frontend
- Spring Boot — Java-based backend
- MongoDB — Database
- Spring Data MongoDB — Database integration
- REST API — Backend API
- Spring Security — Authentication and authorization
- Maven — Build and dependency management
- CSS — Website styling
- Docker and Docker Compose — Application deployment
- Git and GitHub — Version control

Choose compatible, stable dependency versions.

Use Vaadin Java components to build the frontend. Do not use React, Angular, Vue or a separately developed JavaScript frontend. Automatically generated browser code and build dependencies required by Vaadin are acceptable.

Keep the main application logic in Java.

### 3. Website Design and Appearance

Use the attached HTML file as the primary design reference.

I particularly like its colour palette, typography, elegant cards, buttons, spacing and overall aesthetic. Preserve this visual identity while creating a new, properly integrated website.

Use the original colour palette:

- Dusty wine — #A36F79
- Deep wine — #7A4C56
- Muted rose — #C49AA0
- Soft stone — #E8DDDA
- Warm grey — #F2EFEC
- Charcoal — #34383D
- White and neutral backgrounds
- Green and red availability indicators

The new application should look like a professional, public-facing blood donor website, not a data analytics dashboard.

Design requirements:

- Clean top navigation bar.
- Professional landing page.
- Elegant typography and consistent spacing.
- Modern cards, buttons and forms.
- Rounded corners and subtle shadows.
- Responsive desktop and mobile layouts.
- Clear availability indicators.
- Appropriate icons and visual hierarchy.
- Success, error and empty-state messages.
- Confirmation dialogs for destructive operations.

Avoid unnecessary charts, KPI cards, dashboard sidebars, excessive animations and generic Vaadin default styling.

Recreate the visual identity using Vaadin components and CSS instead of simply embedding the original HTML website.

### 4. Required Website Pages

### A. Home Page

Create a professional landing page containing:

- PulseLink branding.
- Navigation bar.
- Clear heading and description.
- Find a Donor button.
- Register as a Donor button.
- Brief explanation of how PulseLink works.
- Professional footer.

The homepage should immediately communicate the purpose of the website.

### B. Find Donors

Implement both search methods from our original Java program:

- `searchByBloodGroupAndLocation()`
- `searchByBloodGroup()`

Provide a blood group dropdown, location input, search button and clear filters option.

The first method should find available donors matching both blood group and location.

The second method should find available donors matching the blood group irrespective of location.

Requirements:

- Exact blood group matching.
- Case-insensitive location matching.
- Display only available donors.
- Display results using attractive cards or a clean table.
- Show an appropriate message when no donors are found.
- Allow users to expand their search irrespective of location.

Display donor name, blood group, location, availability and an appropriate consent-based contact option.

Search results must come from MongoDB, not hardcoded data.

### C. Register Donor

Create a functional registration form containing:

- Donor ID
- Full name
- Age
- Blood group
- Location
- Phone number
- Availability status

Support all eight standard blood groups.

Preserve the original Java validation rules:

- Positive and unique donor ID.
- Non-empty name and location.
- Age between 18 and 65, according to the original academic implementation.
- Valid blood group.
- Exactly 10-digit phone number.
- Unique phone number.

Implement validation on both frontend and backend.

Save successfully registered donors permanently in MongoDB and make them searchable when available.

Include appropriate account registration and donor consent controls. Clarify that registration does not establish medical eligibility for blood donation.

### D. Manage Donors

Create an administrative interface containing:

- Display all donors.
- Search and filter donors.
- Sort donors alphabetically by name.
- Edit donor details.
- Update availability.
- Delete donor records.

Use a professional table with appropriate action buttons.

Provide confirmation before deletion and validation before updating records.

Restrict this page and its operations to authorized administrators.

### E. My Availability

Allow authenticated donors to view their information and change their availability.

Provide an Available/Unavailable toggle and confirmation message.

Availability changes must be saved in MongoDB and immediately reflected in donor search results.

Donors must only be able to modify their own records unless they are authorized administrators.

### F. Login

Implement functional authentication for administrators and registered donors.

Provide appropriate login, logout, validation and error messages.

### G. About

Create a simple About PulseLink page explaining:

- Purpose of the project.
- Problem being addressed.
- Proposed solution.
- How PulseLink works.

Include appropriate privacy and educational project disclaimers.

### 5. Preserve All Six Members' Java Contributions

Carefully analyse the attached Java program and preserve all original functionality.

**Member 1 — Donor Class**
- Donor attributes, constructor and information representation.

**Member 2 — Data Handling and Validation**
- Donor lookup, data handling and input validation.

**Member 3 — Donor Registration**
- Registration logic and unique donor ID validation.

**Member 4 — Donor Search**
- Search by blood group and location.
- Search by blood group only.
- Availability filtering and search result handling.

**Member 5 — Donor Management**
- Display donors.
- Update donor details.
- Update availability.
- Delete donors.

**Member 6 — Sorting and Navigation**
- Alphabetical donor sorting.
- Navigation and integration of application operations.

Convert the console-based implementation into a full-stack application by:

- Replacing Scanner inputs with frontend forms.
- Replacing console outputs with UI components.
- Replacing temporary ArrayList storage with MongoDB.
- Moving business logic into Java service classes.
- Replacing console menu options with website navigation and buttons.

Preserve original method names and recognizable logic wherever practical.

Keep the Java code simple, organized, readable and commented. Avoid unnecessary architectural complexity.

Preserve both original reference files without modifying or deleting them.

### 6. Frontend and Backend Architecture

Use a clean layered architecture:

Vaadin Java Frontend  
↓  
Spring Boot Java Service Layer  
↓  
Spring Data MongoDB Repository  
↓  
MongoDB Database

Expose backend functionality separately through REST API controllers.

Both the Vaadin frontend and REST controllers should use the same service layer to avoid duplicating business logic.

Suggested backend classes:

- `PulseLinkApplication.java`
- `Donor.java`
- `DonorRepository.java`
- `DonorService.java`
- `DonorController.java`
- `DonorValidator.java`
- Appropriate security and configuration classes.

Suggested frontend classes:

- `MainLayout.java`
- `HomeView.java`
- `FindDonorsView.java`
- `RegisterDonorView.java`
- `ManageDonorsView.java`
- `AvailabilityView.java`
- `LoginView.java`
- `AboutView.java`

Use appropriate Vaadin components for forms, buttons, dropdowns, grids, dialogs and notifications.

Every page, button and form must be connected to actual backend functionality.

### 7. REST API Implementation

Implement functional REST API endpoints:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/donors | Register donor |
| GET | /api/donors | Retrieve authorized donor records |
| GET | /api/donors/{id} | Retrieve a specific donor |
| GET | /api/donors/search | Search available donors |
| PUT | /api/donors/{id} | Update donor details |
| PATCH | /api/donors/{id}/availability | Update availability |
| DELETE | /api/donors/{id} | Delete donor |

Support searching using bloodGroup and location parameters.

Implement appropriate JSON responses, HTTP status codes, validation, authorization and exception handling.

Provide a Postman collection or curl commands to test the APIs independently.

Do not create dummy endpoints or hardcoded responses.

### 8. MongoDB and Security

Use MongoDB as the actual persistent database.

Create an appropriate `pulselink` database and donor collection.

Implement:

- Permanent donor storage.
- Database-backed search operations.
- Donor updates and deletion.
- Unique donor ID and phone number constraints.
- Appropriate database indexes.
- Duplicate record handling.
- Persistent storage after application restarts.

Do not use browser localStorage or temporary Java lists as the primary database.

Use Spring Security to implement:

- Administrator and donor roles.
- Password hashing.
- Role-based authorization.
- Donor ownership checks.
- Protected management pages and APIs.
- Appropriate CSRF protection.
- Donor privacy and consent controls.

Do not publicly expose private donor phone numbers or sensitive information.

Provide fictional demonstration donors and configurable demo accounts for local testing.

Do not commit real credentials, passwords or secrets to GitHub.

### 9. Docker and Local Execution

I already have Docker Desktop installed on my Mac.

Configure the complete application using Docker and Docker Compose.

Create:

- `Dockerfile`
- `compose.yaml` or `docker-compose.yml`
- `.dockerignore`
- `.gitignore`
- `.env.example`, if required.

Docker Compose should run both the Spring Boot/Vaadin application and MongoDB.

Use a persistent Docker volume for MongoDB.

The application should start using:

`docker compose up --build`

Website URL:

http://localhost:8080

Ensure compatibility with macOS and Windows running Docker Desktop, using appropriate container images.

Avoid requiring manual MongoDB installation.

If your environment supports Docker execution, actually build and run the application, inspect logs and resolve errors.

### 10. Testing and Verification

Verify the actual functionality of the application:

- Donor registration and input validation.
- Duplicate ID and phone number rejection.
- Both donor search methods.
- Availability-based filtering.
- Donor editing, sorting and deletion.
- Login and role-based access.
- REST API responses.
- Privacy and authorization controls.
- MongoDB persistence after container restarts.
- Website navigation and functional buttons.
- Desktop and mobile responsiveness.

Inspect the rendered website if browser tools are available.

Fix functional and visual issues before marking the project as complete.

If a browser testing tool fails, use alternative testing methods where available instead of repeatedly waiting for the same tool.

Do not claim that builds or tests have passed unless they have actually been executed successfully.

### 11. GitHub Repository

Develop the complete project exclusively for:

https://github.com/Amrutha8Hasini/JAVA2_EL

Inspect the repository before making changes.

Use a separate development branch named `pulselink-fullstack` where appropriate.

Maintain meaningful Git checkpoints after major development stages.

Do not modify my previous JAVA_EL repository, overwrite existing repository history or force-push changes.

Ask for my approval before pushing to GitHub.

If direct GitHub write access is unavailable, prepare the complete project and provide the exact commands required to upload it to JAVA2_EL.

### 12. Session Continuity and Progress Tracking

This is mandatory because my Claude usage limit may be reached before development is completed.

At the beginning, create:

**PROJECT_REQUIREMENTS.md**

Save the complete project requirements, technology stack, architecture, design requirements, reference files and GitHub repository details.

**PROJECT_PROGRESS.md**

Continuously update this file with:

- Completed tasks.
- Pending tasks.
- Current implementation status.
- Files created and modified.
- Technical decisions and dependency versions.
- Commands executed.
- Build and test results.
- Known errors and attempted fixes.
- Current Git branch and latest checkpoint.
- Exact next step required to continue.

Update the progress file after every major task and before potentially long-running operations.

Save actual source files continuously. Do not keep important implementation details only inside the conversation.

If development is interrupted, another account or coding agent must be able to read these documents, inspect the existing files and continue from where the previous session stopped without restarting the project.

### 13. Final Deliverables

Provide the complete application containing:

- Java Vaadin frontend.
- Java Spring Boot backend.
- MongoDB integration.
- Functional REST APIs.
- Authentication and authorization.
- Complete website pages and styling.
- Docker and Maven configuration.
- Fictional demonstration data.
- API testing commands or Postman collection.
- README.md with setup and execution instructions.
- PROJECT_REQUIREMENTS.md.
- PROJECT_PROGRESS.md.
- Actual test results.
- Original reference files.

Do not create viva preparation documents, presentation scripts or unnecessary academic documentation.

### 14. Execution Instructions

Act as a full-stack development agent and proceed with actual implementation.

First analyse the attached files, inspect the repository, create the requirements and progress documents, and then implement the application systematically.

Do not stop after providing a plan. Create the actual project files.

If your environment cannot directly access my Mac, run Docker or modify GitHub, provide the complete project as a downloadable ZIP or folder, including all source files and exact local execution commands.

Make the downloadable project available at meaningful development checkpoints so that progress is not lost if my usage limit is reached.

Clearly distinguish completed and tested functionality from anything that remains untested.

Do not use paid services or APIs without my permission.

The final objective is a polished, functional Java full-stack blood donor finder website integrating frontend, backend, MongoDB and REST APIs, preserving all six members' original Java contributions and prepared for deployment through Docker and the JAVA2_EL GitHub repository.

Begin implementation now.