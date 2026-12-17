# Bloom — Role-Based Access & Help System

[![Analytics CI](https://github.com/genellejenkins1/bloom/actions/workflows/analytics-ci.yml/badge.svg)](https://github.com/genellejenkins1/bloom/actions/workflows/analytics-ci.yml)
[![Java tests](https://github.com/genellejenkins1/bloom/actions/workflows/java-tests.yml/badge.svg)](https://github.com/genellejenkins1/bloom/actions/workflows/java-tests.yml)
[![Java 17](https://img.shields.io/badge/java-17-orange.svg)](https://openjdk.org/projects/jdk/17/)
[![Python 3.11](https://img.shields.io/badge/python-3.11-blue.svg)](https://www.python.org/)

Bloom is a JavaFX desktop application with SQLite persistence that manages secure,
invitation-based onboarding and role-aware access for an education platform. Users
are provisioned by an admin, onboard with a one-time invitation code, and can enter only the roles
they were granted (**Admin**, **Instructor**, or **Student**). Admins get user and
invitation management; all roles get a built-in help-article knowledge base.

Built as a five-person team project (ASU, Group 39, Fall 2024). See
[Contributions](#contributions) for my specific role.

---

## Screenshots

**Login anomaly detection** — IsolationForest flagging off-hours / high-failed-attempt sessions (synthetic logs):

![Login Anomaly Detection](analytics/outputs/login_anomalies.png)

**Usage analytics dashboard** — users by role, invitation redemption rate, logins over time, help-article views:

![Usage Analytics Dashboard](analytics/outputs/usage_dashboard.png)

> JavaFX UI screenshots require running the app locally (JDK 17 + JavaFX SDK). See [Build & run](#build--run).

---

## Features

- **Invitation-based onboarding.** Admins invite users by username, email, and role.
  A cryptographically random six-digit one-time code (`InvitationCode`,
  backed by `java.security.SecureRandom`) is generated and stored; the invited user
  redeems it on first login.
- **Role-based access control.** Three roles (Admin / Instructor / Student) route
  admins to an admin dashboard and everyone else to a shared user dashboard. A user may
  hold multiple roles.
- **Account lifecycle.** First-time setup, password reset, and admin-driven user
  add/remove and role assignment.
- **Help-article knowledge base.** Create, view, read in detail, and restore
  (soft-delete recovery) help articles.
- **SQLite persistence.** Schema and connections are managed in
  `DatabaseConnection.java`, which creates the `Users`, `Invitations`, and
  `HelpArticles` tables on first run.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| UI | JavaFX |
| Persistence | SQLite via `sqlite-jdbc` (`libs/sqlite-jdbc-3.46.1.3.jar`) |
| Build / IDE | Eclipse (`build.fxbuild`) |
| Tests | JUnit 5 (see `tests/`) |

---

## Architecture

See [`ARCHITECTURE.md`](ARCHITECTURE.md) for the screen-flow and data model. In short:

```
LoginPage / InitialLogin ──> InvitationCode redemption ──> SetupPage
        │                                                      │
        └────────────> RoleSelectionPage ──> AdminDashboard / UserDashboard
                                                   │
                                   UserListPage · AddRemoveRolePage · DeleteUserPage
                                   InviteUserPage · ResetPasswordPage
                                   Help: Create / View / Detail / Restore
```

Data lives in three SQLite tables:

- **`Users`**: `id` (PK), `username`, `password` (PBKDF2 hash), name fields,
  `email`, `role`, `is_admin`, `is_set_up`.
- **`Invitations`**: `id` (PK), `username`, `email`, `invitation_code`, `role`, `is_used`.
- **`HelpArticles`**: `id` (PK), `title`, `description`, `keywords`, `group_name`, `body`,
  `level`, `links`, `deleted` (soft delete).

---

## Build & run

> Prerequisites: JDK 17+ and a JavaFX SDK configured in your IDE.

```bash
# From Eclipse: import as an existing project (build.fxbuild / .classpath included),
# ensure libs/sqlite-jdbc-3.46.1.3.jar is on the classpath, then run ASUHelloWorldJavaFX.

# The app creates appDatabase.db on first run (see DatabaseConnection.initializeDatabase()).
```

The first launched account is provisioned as the initial admin; subsequent users
are added by invitation.

---

## Tests

JUnit 5 tests live in `tests/` and run in CI on every push:

- `InvitationCodeTest`: code length, numeric format, uniqueness across 5,000 draws
- `PasswordUtilTest`: no plaintext in hashes, random salts, correct-vs-wrong password
- `RoleAccessTest`: a Student cannot enter the Admin role; only held roles are allowed
- `DatabaseSchemaTest`: first run creates every table and column the app queries

```bash
# Run from the repo root, with junit-platform-console-standalone.jar saved as junit.jar
javac -cp junit.jar -d out src/InvitationCode.java src/DatabaseConnection.java src/PasswordUtil.java src/RoleAccess.java tests/*.java
java -jar junit.jar execute -cp out:libs/sqlite-jdbc-3.46.1.3.jar --scan-classpath
```

---

## Contributions

Bloom was a five-person ASU team project (Group 39). In practice I was the primary
developer — I did the majority of the implementation, with tasks nominally
distributed across the team for the course. I built and own the secure
invitation-code onboarding system (random, single-use, role-bound codes and the
invite/redeem flow) and the access-control testing across user scenarios.

The source-file headers credit the full team. After the course I made the following changes on my own: salted password hashing, role-selection enforcement, the JUnit tests, and the Python analytics companion.

## ML / AI analytics companion

A Python analytics layer in [`analytics/`](analytics/), added after the course, provides: **help-article retrieval** (TF-IDF by default, optional sentence-transformer embeddings) with optional LLM answers, **login anomaly detection** (IsolationForest), and a **usage-analytics dashboard** (SQL + pandas). All three currently run on synthetic logs and a demo database; the Java app does not yet write login events. See [`analytics/README.md`](analytics/README.md).

## Security note

- **Invitation codes** are generated with `SecureRandom` (not `java.util.Random`),
  uniform over all six-digit values, bound to the roles an admin assigns, and
  consumed by code (`is_used = 1`) when the account is activated.
- **Passwords** are stored as salted PBKDF2-HMAC-SHA256 hashes (210,000 iterations,
  JDK only; see `PasswordUtil`) and checked with a constant-time comparison.
  Accounts created by the original coursework build, which stored plaintext, are
  upgraded to a hash the next time they log in.
- **Roles** are enforced: the role picker lists only roles the user holds, and the
  choice is re-checked before routing (`RoleAccess`), so a Student cannot open the
  Admin dashboard. Single-role users are routed directly.

Not yet done (a production pass would add these): code expiry timestamps,
rate-limited login and redemption, separate Instructor and Student dashboards,
and session handling.
