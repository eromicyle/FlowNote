package service;

import model.Models;
import storage.FileStorage;
import util.DataPaths;
import util.HashUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class Services {
    private Services() {}

    public static class UserManager {
        private final List<Models.User> users;

        public UserManager() {
            this.users = FileStorage.load(DataPaths.users(), ArrayList::new);
        }

        public boolean signup(String username, String password) {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                return false;
            }
            if (findByUsername(username).isPresent()) {
                return false;
            }
            users.add(new Models.User(username.trim(), HashUtil.sha256(password)));
            save();
            return true;
        }

        public Models.User login(String username, String password) {
            if (username == null || password == null) {
                return null;
            }
            Optional<Models.User> user = findByUsername(username.trim());
            if (user.isEmpty()) {
                return null;
            }
            String hash = HashUtil.sha256(password);
            return user.get().getPasswordHash().equals(hash) ? user.get() : null;
        }

        public boolean exists(String username) {
            return findByUsername(username).isPresent();
        }

        private Optional<Models.User> findByUsername(String username) {
            return users.stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username))
                    .findFirst();
        }

        private void save() {
            FileStorage.save(DataPaths.users(), users);
        }
    }

    public static class TaskManager {
        private final String username;
        private final List<Models.Task> tasks;

        public TaskManager(String username) {
            this.username = username;
            this.tasks = FileStorage.load(DataPaths.tasks(username), ArrayList::new);
        }

        public List<Models.Task> getTasks() {
            return tasks;
        }

        public void addTask(Models.Task task) {
            tasks.add(task);
            save();
        }

        public void deleteTask(Models.Task task) {
            tasks.remove(task);
            save();
        }

        public void updateTask(Models.Task task) {
            save();
        }

        public void toggleComplete(Models.Task task, boolean completed) {
            task.setStatus(completed ? Models.TaskStatus.COMPLETED : Models.TaskStatus.PENDING);
            save();
        }

        public List<Models.Task> tasksForDate(LocalDate date) {
            if (date == null) {
                return List.of();
            }
            return tasks.stream()
                    .filter(t -> date.equals(t.getDueDate()))
                    .collect(Collectors.toList());
        }

        public void save() {
            FileStorage.save(DataPaths.tasks(username), tasks);
        }
    }

    public static class NoteManager {
        private final String username;
        private final List<Models.Note> notes;

        public NoteManager(String username) {
            this.username = username;
            this.notes = FileStorage.load(DataPaths.notes(username), ArrayList::new);
        }

        public List<Models.Note> getNotes() {
            return notes;
        }

        public void add(Models.Note note) {
            notes.add(note);
            save();
        }

        public void delete(Models.Note note) {
            notes.remove(note);
            save();
        }

        public void save() {
            FileStorage.save(DataPaths.notes(username), notes);
        }
    }

    public static class TrashManager {
        private final String username;
        private final List<Models.TrashItem> items;

        public TrashManager(String username) {
            this.username = username;
            this.items = FileStorage.load(DataPaths.trash(username), ArrayList::new);
        }

        public List<Models.TrashItem> getItems() {
            return items;
        }

        public int getCount() {
            return items.size();
        }

        public void moveTask(Models.Task task) {
            items.add(new Models.TrashItem(task.getId(), Models.TrashType.TASK, java.time.LocalDateTime.now(), task));
            save();
        }

        public void moveNote(Models.Note note) {
            items.add(new Models.TrashItem(note.getId(), Models.TrashType.NOTE, java.time.LocalDateTime.now(), note));
            save();
        }

        public void restore(Models.TrashItem item, TaskManager taskManager, NoteManager noteManager) {
            if (item == null) {
                return;
            }
            if (item.getType() == Models.TrashType.TASK && item.getOriginalData() instanceof Models.Task task) {
                taskManager.addTask(task);
            } else if (item.getType() == Models.TrashType.NOTE && item.getOriginalData() instanceof Models.Note note) {
                noteManager.add(note);
            }
            items.remove(item);
            save();
        }

        public void deletePermanently(Models.TrashItem item) {
            if (item == null) {
                return;
            }
            items.remove(item);
            save();
        }

        private void save() {
            FileStorage.save(DataPaths.trash(username), items);
        }
    }

    public static class StatsManager {
        private final String username;
        private final List<Models.DailyStats> stats;

        public StatsManager(String username) {
            this.username = username;
            this.stats = FileStorage.load(DataPaths.stats(username), ArrayList::new);
        }

        public Models.DailyStats refreshStats(List<Models.Task> tasks) {
            LocalDate today = LocalDate.now();

            List<Models.Task> baseList = tasks.stream()
                    .filter(t -> today.equals(t.getDueDate()))
                    .toList();
            if (baseList.isEmpty()) {
                baseList = tasks;
            }

            int total = baseList.size();
            int completed = (int) baseList.stream().filter(t -> t.getStatus() == Models.TaskStatus.COMPLETED).count();

            Models.DailyStats todayStats = findOrCreate(today);
            todayStats.setTasksTotal(total);
            todayStats.setTasksCompleted(completed);

            int streak = calculateStreak();
            todayStats.setStreak(streak);
            save();
            return todayStats;
        }

        public int calculateStreak() {
            LocalDate current = LocalDate.now();
            int streak = 0;
            List<Models.DailyStats> ordered = stats.stream()
                    .sorted(Comparator.comparing(Models.DailyStats::getDate))
                    .toList();

            for (int i = ordered.size() - 1; i >= 0; i--) {
                Models.DailyStats ds = ordered.get(i);
                if (!ds.getDate().equals(current)) {
                    continue;
                }
                if (ds.getTasksCompleted() <= 0) {
                    break;
                }
                streak++;
                current = current.minusDays(1);
            }
            return streak;
        }

        private Models.DailyStats findOrCreate(LocalDate date) {
            Optional<Models.DailyStats> existing = stats.stream()
                    .filter(s -> s.getDate().equals(date))
                    .findFirst();
            if (existing.isPresent()) {
                return existing.get();
            }
            Models.DailyStats created = new Models.DailyStats(date, 0, 0, 0);
            stats.add(created);
            return created;
        }

        private void save() {
            FileStorage.save(DataPaths.stats(username), stats);
        }
    }

    public static class PomodoroManager {
        private final String username;
        private final List<Models.PomodoroSession> sessions;

        public PomodoroManager(String username) {
            this.username = username;
            this.sessions = FileStorage.load(DataPaths.pomodoro(username), ArrayList::new);
        }

        public int getTodayCount() {
            return findOrCreate(LocalDate.now()).getFocusCount();
        }

        public void incrementFocus() {
            Models.PomodoroSession session = findOrCreate(LocalDate.now());
            session.setFocusCount(session.getFocusCount() + 1);
            save();
        }

        private Models.PomodoroSession findOrCreate(LocalDate date) {
            Optional<Models.PomodoroSession> existing = sessions.stream()
                    .filter(s -> s.getDate().equals(date))
                    .findFirst();
            if (existing.isPresent()) {
                return existing.get();
            }
            Models.PomodoroSession created = new Models.PomodoroSession(date, 0);
            sessions.add(created);
            return created;
        }

        private void save() {
            FileStorage.save(DataPaths.pomodoro(username), sessions);
        }
    }

    public static class SettingsManager {
        private final String username;

        public SettingsManager(String username) {
            this.username = username;
        }

        public Models.AppSettings loadAppSettings() {
            return FileStorage.load(DataPaths.appSettings(), () -> new Models.AppSettings(false, ""));
        }

        public void saveAppSettings(Models.AppSettings settings) {
            FileStorage.save(DataPaths.appSettings(), settings);
        }

        public Models.UserSettings loadUserSettings() {
            return FileStorage.load(DataPaths.settings(username), () -> new Models.UserSettings("Academic Modern"));
        }

        public void saveUserSettings(Models.UserSettings settings) {
            FileStorage.save(DataPaths.settings(username), settings);
        }
    }
}
