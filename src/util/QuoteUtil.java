package util;

import java.util.List;
import java.util.Random;

public final class QuoteUtil {
    private static final List<String> QUOTES = List.of(
            "Small steps every day.",
            "Focus beats talent.",
            "Done is better than perfect.",
            "Consistency builds confidence.",
            "One task at a time.",
            "Progress, not pressure.",
            "Start now, improve later.",
            "Discipline creates freedom."
    );

    private static final Random RANDOM = new Random();

    private QuoteUtil() {}

    public static String randomQuote() {
        return QUOTES.get(RANDOM.nextInt(QUOTES.size()));
    }
}
