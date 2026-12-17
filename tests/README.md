# Bloom Tests

JUnit 5 tests, run in CI on every push:

- `InvitationCodeTest`: six-digit length, numeric format, uniqueness across 5,000 draws
- `PasswordUtilTest`: salted hashes, no plaintext, correct-vs-wrong password
- `RoleAccessTest`: users can enter only the roles they hold
- `DatabaseSchemaTest`: first run creates every table and column the app queries

See the [project README](../README.md#tests) for the commands.
