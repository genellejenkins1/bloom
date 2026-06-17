# Bloom Tests

JUnit 5 unit tests for Bloom's security-relevant logic.

- `InvitationCodeTest.java` — verifies the one-time invitation-code generator
  (`InvitationCode.generateOTP()`): fixed six-digit length, numeric/zero-padded
  format, uniqueness across 5,000 draws, and non-constant output.

## Run

Download `junit-platform-console-standalone.jar` (JUnit 5), then:

```bash
javac -cp .:junit-platform-console-standalone.jar -d out \
    ../src/InvitationCode.java InvitationCodeTest.java
java -jar junit-platform-console-standalone.jar \
    -cp out --select-class asuHelloWorldJavaFX.InvitationCodeTest
```
