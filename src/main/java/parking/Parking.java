package parking;

import java.time.Instant;
import java.time.Duration;
import java.time.DateTimeException;
import java.io.PrintStream;
import java.util.Objects;

public final class Parking {
    private static final long DAY = 86400;
    private Parking() {}

    public static long feeAed(Instant entry, Instant exit) {
        Duration stay = Duration.between(Objects.requireNonNull(entry), Objects.requireNonNull(exit));
        if (stay.isNegative()) throw new IllegalArgumentException("Exit precedes entry");
        long seconds = stay.getSeconds() + (stay.getNano() == 0 ? 0 : 1);
        if (seconds <= 900) return 0;
        long days = seconds / DAY;
        long startedHours = (seconds % DAY + 3599) / 3600;
        return days * 60 + Math.min(60, startedHours * 8);
    }

    static int run(String[] args, PrintStream output, PrintStream errors) {
        if (args.length != 2) {
            errors.println("Usage: parking.Parking ENTRY_ISO_INSTANT EXIT_ISO_INSTANT");
            return 2;
        }
        try {
            output.println("AED " + feeAed(Instant.parse(args[0]), Instant.parse(args[1])));
            return 0;
        } catch (DateTimeException | IllegalArgumentException e) {
            errors.println("Invalid parking stay: " + e.getMessage());
            return 2;
        }
    }

    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != 0) System.exit(status);
    }
}
