package parking;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import static org.junit.Assert.*;

public class ParkingTest {
    private final Instant entry = Instant.parse("2026-01-01T23:45:00Z");
    private long fee(long seconds) {
        return Parking.feeAed(entry, entry.plusSeconds(seconds));
    }
    @Test public void noStay() { assertEquals(0, fee(0)); }
    @Test public void exactGrace() { assertEquals(0, fee(900)); }
    @Test public void afterGrace() {
        assertEquals(8, Parking.feeAed(entry, entry.plusSeconds(900).plusNanos(1)));
    }
    @Test public void exactHour() { assertEquals(8, fee(3600)); }
    @Test public void nextHour() { assertEquals(16, fee(3601)); }
    @Test public void capped() { assertEquals(60, fee(8 * 3600)); }
    @Test public void fullDays() { assertEquals(120, fee(172800)); }
    @Test public void noSecondGrace() { assertEquals(68, fee(86401)); }
    @Test public void reversed() {
        assertThrows(IllegalArgumentException.class, () -> fee(-1));
    }

    @Test public void exactDay() { assertEquals(60, fee(86400)); }
    @Test public void justBeforeCap() { assertEquals(56, fee(7 * 3600)); }
    @Test public void justAfterCapThreshold() {
        assertEquals(60, Parking.feeAed(entry, entry.plusSeconds(7 * 3600).plusNanos(1)));
    }
    @Test public void partialDayAfterTwoFullDays() {
        assertEquals(136, fee(2 * 86400 + 3601));
    }
    @Test public void equivalentOffsetCliTimestamps() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        int status = runCli(new String[] {"2026-01-02T03:45:00+04:00", "2026-01-02T04:46:00+04:00"}, output, errors);
        assertEquals(0, status);
        assertEquals("AED 16", output.toString(StandardCharsets.UTF_8).trim());
        assertEquals("", errors.toString(StandardCharsets.UTF_8));
    }
    @Test public void fractionalHourRoundsUp() {
        assertEquals(16, Parking.feeAed(entry, entry.plusSeconds(3600).plusNanos(1)));
    }
    @Test public void nullEntry() {
        assertThrows(NullPointerException.class, () -> Parking.feeAed(null, entry));
    }
    @Test public void nullExit() {
        assertThrows(NullPointerException.class, () -> Parking.feeAed(entry, null));
    }

    private int runCli(String[] args, ByteArrayOutputStream output, ByteArrayOutputStream errors) {
        return Parking.run(args, new PrintStream(output, true, StandardCharsets.UTF_8),
            new PrintStream(errors, true, StandardCharsets.UTF_8));
    }

    @Test public void validCli() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        int status = runCli(new String[] {"2026-01-01T23:45:00Z", "2026-01-02T00:46:00Z"}, output, errors);
        assertEquals(0, status);
        assertEquals("AED 16", output.toString(StandardCharsets.UTF_8).trim());
        assertEquals("", errors.toString(StandardCharsets.UTF_8));
    }

    @Test public void missingCliArguments() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        assertEquals(2, runCli(new String[0], output, errors));
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("Usage:"));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test public void malformedCliDate() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        assertEquals(2, runCli(new String[] {"not-a-date", entry.toString()}, output, errors));
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("Invalid parking stay:"));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test public void reversedCliDates() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        assertEquals(2, runCli(new String[] {entry.toString(), entry.minusSeconds(1).toString()}, output, errors));
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("Exit precedes entry"));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }
}
