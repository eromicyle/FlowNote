package util;

public final class FileNameUtil {
    private FileNameUtil() {}

    public static String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return "user";
        }
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
