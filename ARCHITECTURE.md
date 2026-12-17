# Bloom — Architecture

## Screen flow

```mermaid
flowchart TD
    A[InitialLogin / LoginPage] -->|first run| B[SetupPage<br/>create initial admin]
    A -->|invited user| C[Redeem InvitationCode]
    C --> B
    A -->|returning user| D[RoleSelectionPage]
    B --> D
    D -->|Admin| E[AdminDashboard]
    D -->|Instructor / Student| F[UserDashboard]
    E --> G[UserListPage]
    E --> H[InviteUserPage]
    E --> I[AddRemoveRolePage]
    E --> J[DeleteUserPage]
    E --> K[ResetPasswordPage]
    E --> L[Help: Create / View / Detail / Restore]
    F --> L
```

## Data model

```mermaid
erDiagram
    USERS {
        int id PK
        text username
        text password "PBKDF2 hash"
        text first_name
        text last_name
        text email
        text role "comma-separated"
        int is_admin
        int is_set_up
    }
    INVITATIONS {
        text username
        text email
        text invitation_code "6-digit OTP"
        text role "Admin|Instructor|Student"
        int is_used "default 0"
    }
    HELP_ARTICLES {
        int id PK
        text title
        text description
        text body
        text level
        int deleted "default 0"
    }
    USERS ||--o{ INVITATIONS : "provisioned by"
```

## Key classes

| Class | Responsibility |
|---|---|
| `InitialLogin` / `LoginPage` | Entry point, authentication |
| `SetupPage` | First-time account/admin setup |
| `InvitationCode` | Generate + persist single-use 6-digit codes (`SecureRandom`) |
| `InviteUserPage` | Admin issues invitations (username/email/role) |
| `RoleSelectionPage` | Route by role (Admin / Instructor / Student) |
| `AdminDashboard` / `UserDashboard` | Admin landing page; shared landing page for Instructors and Students |
| `UserListPage`, `AddRemoveRolePage`, `DeleteUserPage` | User management |
| `ResetPasswordPage` | Credential reset |
| `HelpArticle`, `ArticleUtils`, `*ArticlePage` | Help knowledge base (CRUD + restore) |
| `DatabaseConnection` | SQLite schema + connections |
```
