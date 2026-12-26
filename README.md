# Airport Parking Fee Testing

A Java fee calculator and automated boundary-value test suite using a fictional airport parking tariff. It demonstrates how to translate pricing rules into predictable code and executable tests.

## Features

- The first 15 minutes are free only if the entire stay fits within that interval.
- Longer stays are charged AED 8 per started hour from arrival, capped at AED 60 for each rolling 24-hour period.
- Midnight does not reset billing, and Java's `Instant` avoids local-time ambiguity.
- Invalid dates, missing command-line arguments, and exits earlier than entry trigger clear errors.

## Example tariff (elapsed time)

| Stay | Fee (AED) | Rule |
| --- | ---: | --- |
| 15 minutes exactly | 0 | Grace period |
| 15 minutes + 1 ns | 8 | First started hour |
| 61 minutes | 16 | Second started hour |
| 7 hours | 56 | Seven started hours |
| 7 hours + 1 ns | 60 | Daily cap |
| 24 hours + 1 second | 68 | Full day + started hour; no second grace period |

The calculation is a pure function of entry and exit instants. This makes it reproducible and allows boundary-value tests without a live database, clock, or payment system. These prices are illustrative, not official airport rates.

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

The tests exercise zero stay, the exact 15-minute boundary, a one-nanosecond overrun, hourly rounding, the rolling daily cap, full days, no grace reset after 24 hours, reversed/null timestamps, and valid and invalid CLI input. The original nine tests were retained. Additional cases cover CLI validation, exact and fractional cap boundaries, partial stays after multiple complete days, and equivalent timestamps expressed with UTC offsets.

Verified December 25, 2026: the updated source compiled with OpenJDK 21.0.13.1 at Java 17 source/target levels and passed **18/18 tests** (0 failures, 0 errors, 0 skipped) using Maven 3.9.11 and JUnit 4.13.2. The same 18 tests passed independently through JUnitCore. A command-line run returned AED 16; an invalid date produced a clear error and exit code 2. An actual Java 17 runtime was not available in this environment.

Reverified December 26, 2026: **21/21 JUnit 4 tests passed** against the updated test suite and unchanged calculator using the OpenJDK 21 compiler module (`-source 17 -target 17`) and JUnitCore. A separate valid process returned `AED 16`; malformed input exited with status 2. Maven Central plugin resolution was blocked by this particular verification environment, so the December 26 results are direct JUnit execution, not a new Maven lifecycle run. No actual Java 17 runtime or coverage percentage was measured.

## Known limitations

This is a fictional tariff rather than any airport's live prices. It does not handle ticketing, discounts, vehicle classes, currency conversion, or payment transactions. No GUI or persistent data store is involved.

## Provenance

AI-assisted portfolio implementation based on a project brief. This repository contains demonstration code, not an original course submission or a deployed service.
