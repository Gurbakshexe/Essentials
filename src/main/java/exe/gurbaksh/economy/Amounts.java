package exe.gurbaksh.economy;

import exe.gurbaksh.economy.account.Account;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parsing and display of money amounts. All balances are whole numbers stored as {@code long}. */
public final class Amounts {
    public static final long MAX = Account.MAX_BALANCE;

    private static final Pattern AMOUNT = Pattern.compile("(\\d+(?:\\.\\d+)?|\\.\\d+)([kmbt]?)");
    private static final String[] SUFFIXES = {"K", "M", "B", "T"};

    private Amounts() {
    }

    /**
     * Parses text such as {@code 1500}, {@code 1,500}, {@code $5k} or {@code 2.5m}.
     * Fractions are dropped, huge values are capped at {@link #MAX}.
     *
     * @return the amount, or empty when the text is not a plain non-negative number
     */
    public static OptionalLong parse(String input) {
        if (input == null) {
            return OptionalLong.empty();
        }
        String text = input.toLowerCase(Locale.ROOT).replace(",", "").replace("$", "").trim();
        if (text.isEmpty() || text.length() > 40) {
            return OptionalLong.empty();
        }
        Matcher matcher = AMOUNT.matcher(text);
        if (!matcher.matches()) {
            return OptionalLong.empty();
        }
        BigDecimal value = new BigDecimal(matcher.group(1));
        String suffix = matcher.group(2);
        if (!suffix.isEmpty()) {
            int power = 3 * (1 + "kmbt".indexOf(suffix.charAt(0)));
            value = value.scaleByPowerOfTen(power);
        }
        value = value.setScale(0, RoundingMode.DOWN);
        if (value.compareTo(BigDecimal.valueOf(MAX)) > 0) {
            return OptionalLong.of(MAX);
        }
        return OptionalLong.of(value.longValueExact());
    }

    /** Converts a double (for example from the Vault API) to whole units, rounding down. */
    public static long floor(double value) {
        if (Double.isNaN(value) || value <= 0) {
            return 0;
        }
        return value >= MAX ? MAX : (long) Math.floor(value);
    }

    /** Converts a double to whole units, rounding up. */
    public static long ceil(double value) {
        if (Double.isNaN(value) || value <= 0) {
            return 0;
        }
        return value >= MAX ? MAX : (long) Math.ceil(value);
    }

    /** Short display form: 950, 1.5K, 3.2M, 1.0B, 2.0T. */
    public static String format(long amount) {
        if (amount < 1000) {
            return Long.toString(Math.max(0, amount));
        }
        double scaled = amount;
        int index = -1;
        while (scaled >= 1000 && index < SUFFIXES.length - 1) {
            scaled /= 1000.0;
            index++;
        }
        // Rounding to one decimal must never print "1000.0K"; roll over to the next unit instead.
        if (Math.round(scaled * 10) >= 10000 && index < SUFFIXES.length - 1) {
            scaled /= 1000.0;
            index++;
        }
        return String.format(Locale.US, "%.1f%s", scaled, SUFFIXES[index]);
    }
}
