# Bloom — Role-Based Access & Help System

[![Analytics CI](https://github.com/genellejenkins1/bloom/actions/workflows/analytics-ci.yml/badge.svg)](https://github.com/genellejenkins1/bloom/actions/workflows/analytics-ci.yml)
[![Java 17](https://img.shields.io/badge/java-17-orange.svg)](https://openjdk.org/projects/jdk/17/)
[![Python 3.11](https://img.shields.io/badge/python-3.11-blue.svg)](https://www.python.org/)

Bloom is a JavaFX desktop application with SQLite persistence that manages secure,
invitation-based onboarding and role-aware access for an education platform. Users
are provisioned by an admin, onboard with a one-time invitation code, and then see
an interface scoped to their role — **Admin**, **Instructor**, or **Student** —
including a built-in help-article knowledge base.

Built as a five-person team project (ASU, Group 39, Fall 2024). See
[Contributions](#contributions) for my specific role.

---

## Screenshots

**Login anomaly detection** — IsolationForest flagging off-hours / high-failed-attempt sessions:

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
  users to different dashboards and capabilities. A user may hold multiple roles.
- **Account lifecycle.** First-time setup, password reset, and admin-driven user
  add/remove and role assignment.
- **Help-article knowledge base.** Create, view, read in detail, and restore
  (soft-delete recovery) help articles.
- **SQLite persistence.** Schema and connections managed in `SQL.java` /
  `DatabaseConnection.java`; `Users` and `Invitations` tables with uniqueness and
  default constraints.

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

Data lives in two core SQLite tables:

- **`Users`** — `user_id` (PK), `username` (unique), `password`, name fields,
  `email`, `is_admin`, `is_set_up`.
- **`Invitations`** — `username`, `email`, `invitation_code`, `role`, `is_used`.

---

## Build & run

> Prerequisites: JDK 17+ and a JavaFX SDK configured in your IDE.

```bash
# From Eclipse: import as an existing project (build.fxbuild / .classpath included),
# ensure libs/sqlite-jdbc-3.46.1.3.jar is on the classpath, then run InitialLogin.

# The app creates appDatabase.db on first run (see SQL.createNewTable()).
```

The first launched account is provisioned as the initial admin; subsequent users
are added by invitation.

---

## Tests

JUnit 5 tests live in `tests/`. The included `InvitationCodeTest` verifies the
one-time-code generator's format and randomness properties:

```bash
# Compile and run with JUnit 5 on the classpath (junit-platform-console-standalone):
javac -cp .:junit-platform-console-standalone.jar -d out src/InvitationCode.java tests/InvitationCodeTest.java
java  -jar junit-platform-console-standalone.jar -cp out --select-class asuHelloWorldJavaFX.InvitationCodeTest
```

---

## Contributions

Bloom was a five-person ASU team project (Group 39). In practice I was the primary
developer — I did the majority of the implementation, with tasks nominally
distributed across the team for the course. I built and own the secure
invitation-code onboarding system (random, single-use, role-bound codes and the
invite/redeem flow) and the access-control testing across user scenarios.

The source-file headers credit the full team; this was a **team project where I was the lead/primary developer**. Naming the specific modules I built (invitation system, role routing, access-control tests) makes the contribution concrete for any reviewer who opens the files.

## ML / AI analytics companion

A Python analytics layer in [`analytics/`](analytics/) adds: **semantic search + RAG** over the help articles (embeddings/pgvector-ready), **login anomaly detection** (IsolationForest), and a **usage-analytics dashboard** (SQL + pandas). See [`analytics/README.md`](analytics/README.md).

## Security note

Invitation codes are generated with `SecureRandom` (not `java.util.Random`),
formatted to a fixed six digits, stored with an `is_used` flag for single-use
enforcement, and bound to a specific username/email/role at issue time. A
production hardening pass would add code expiry timestamps, rate-limited redemption,
and hashed-at-rest passwords (the coursework version stores credentials in plain
text — see roadmap).
