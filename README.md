# Airport Parking Fee Testing

A Java fee calculator and automated boundary-value test suite using a fictional airport parking tariff. It demonstrates how to translate pricing rules into predictable code and executable tests.

## Features

- The first 15 minutes are free only if the entire stay fits within that interval.
- Longer stays are charged AED 8 per started hour from arrival, capped at AED 60 for each rolling 24-hour period.
- Midnight does not reset billing, and Java's `Instant` avoids local-time ambiguity.
- Invalid dates, missing command-line arguments, and exits earlier than entry trigger clear errors.

## Technologies and project structure

Java 17+, Maven 3.9+, and JUnit 4.13.2.

```text
pom.xml                              Maven build and test dependencies
src/main/java/parking/Parking.java    Fee rules and command-line entry point
src/test/java/parking/ParkingTest.java  JUnit boundary and CLI tests
.gitignore                           Local and generated file exclusions
```

## Installation and usage

Install a JDK (17 or later) and Maven 3.9 or later. Run these commands from the repository root; Maven downloads the declared dependencies on the first build.

```sh
mvn test
java -cp target/classes parking.Parking 2026-01-01T23:45:00Z 2026-01-02T00:46:00Z
```

Expected output: `AED 16`.

Use two ISO-8601 instants with timezone information. The CLI returns exit code 0 for a valid stay and 2 with a clear error message for bad arguments, dates, or ordering. The Java API rejects null timestamps with `NullPointerException` and reversed dates with `IllegalArgumentException`.

## Tests

```sh
mvn test
```

The tests exercise zero stay, the exact 15-minute boundary, a one-nanosecond overrun, hourly rounding, the rolling daily cap, full days, no grace reset after 24 hours, reversed/null timestamps, and valid and invalid CLI input. The original nine tests were retained and nine further checks added.

Verified December 25, 2026: the updated source compiled with OpenJDK 21.0.13.1 at Java 17 source/target levels and passed **18/18 tests** (0 failures, 0 errors, 0 skipped) using Maven 3.9.11 and JUnit 4.13.2. The same 18 tests passed independently through JUnitCore. A command-line run returned AED 16; an invalid date produced a clear error and exit code 2. An actual Java 17 runtime was not available in this environment.

## Known limitations

This is a fictional tariff rather than any airport's live prices. It does not handle ticketing, discounts, vehicle classes, currency conversion, or payment transactions. No GUI or persistent data store is involved.

## Provenance

AI-assisted portfolio implementation based on a project brief. This repository contains demonstration code, not an original course submission or a deployed service.
