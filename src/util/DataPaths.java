package util;

import java.io.File;

public final class DataPaths {
    private static final String DATA_DIR = "data";

    private DataPaths() {}

    public static String users() {
        return path("users.dat");
    }

    public static String appSettings() {
        return path("app_settings.dat");
    }

    public static String tasks(String username) {
        return path("tasks_" + FileNameUtil.sanitize(username) + ".dat");
    }

    public static String notes(String username) {
        return path("notes_" + FileNameUtil.sanitize(username) + ".dat");
    }

    public static String stats(String username) {
        return path("stats_" + FileNameUtil.sanitize(username) + ".dat");
    }

    public static String settings(String username) {
        return path("settings_" + FileNameUtil.sanitize(username) + ".dat");
    }

    public static String pomodoro(String username) {
        return path("pomodoro_" + FileNameUtil.sanitize(username) + ".dat");
    }

    public static String trash(String username) {
        return path("trash_" + FileNameUtil.sanitize(username) + ".dat");
    }

    private static String path(String fileName) {
        return DATA_DIR + File.separator + fileName;
    }
}
