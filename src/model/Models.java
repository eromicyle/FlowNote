package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class Models {
    private Models() {}

    public static class User implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String id;
        private final String username;
        private final String passwordHash;
        private final LocalDateTime createdAt;

        public User(String username, String passwordHash) {
            this.id = UUID.randomUUID().toString();
            this.username = username;
            this.passwordHash = passwordHash;
            this.createdAt = LocalDateTime.now();
        }

        public String getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }

    public enum TaskPriority {
        HIGH,
        MEDIUM,
        LOW
    }

    public enum TaskStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED
    }

    public static class Task implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String id;
        private String title;
        private String description;
        private LocalDate dueDate;
        private TaskPriority priority;
        private String category;
        private TaskStatus status;
        private final LocalDateTime createdAt;
        private LocalDateTime completedAt;

        public Task(String title) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.status = TaskStatus.PENDING;
            this.createdAt = LocalDateTime.now();
            this.priority = TaskPriority.MEDIUM;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public TaskPriority getPriority() {
            return priority;
        }

        public void setPriority(TaskPriority priority) {
            this.priority = priority;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public TaskStatus getStatus() {
            return status;
        }

        public void setStatus(TaskStatus status) {
            this.status = status;
            if (status == TaskStatus.COMPLETED) {
                this.completedAt = LocalDateTime.now();
            } else {
                this.completedAt = null;
            }
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public LocalDateTime getCompletedAt() {
            return completedAt;
        }
    }

    public static class Note implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String id;
        private String title;
        private String content;
        private final LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Note(String title) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.createdAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
            this.updatedAt = LocalDateTime.now();
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
            this.updatedAt = LocalDateTime.now();
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }

    public enum TrashType {
        NOTE,
        TASK
    }

    public static class TrashItem implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String originalId;
        private final TrashType type;
        private final LocalDateTime deletedAt;
        private final Object originalData;

        public TrashItem(String originalId, TrashType type, LocalDateTime deletedAt, Object originalData) {
            this.originalId = originalId;
            this.type = type;
            this.deletedAt = deletedAt;
            this.originalData = originalData;
        }

        public String getOriginalId() {
            return originalId;
        }

        public TrashType getType() {
            return type;
        }

        public LocalDateTime getDeletedAt() {
            return deletedAt;
        }

        public Object getOriginalData() {
            return originalData;
        }

        public String getTitle() {
            if (originalData instanceof Task task) {
                return task.getTitle();
            }
            if (originalData instanceof Note note) {
                return note.getTitle();
            }
            return "Untitled";
        }
    }

    public static class DailyStats implements Serializable {
        private static final long serialVersionUID = 1L;

        private LocalDate date;
        private int tasksCompleted;
        private int tasksTotal;
        private int streak;

        public DailyStats(LocalDate date, int tasksCompleted, int tasksTotal, int streak) {
            this.date = date;
            this.tasksCompleted = tasksCompleted;
            this.tasksTotal = tasksTotal;
            this.streak = streak;
        }

        public LocalDate getDate() {
            return date;
        }

        public int getTasksCompleted() {
            return tasksCompleted;
        }

        public void setTasksCompleted(int tasksCompleted) {
            this.tasksCompleted = tasksCompleted;
        }

        public int getTasksTotal() {
            return tasksTotal;
        }

        public void setTasksTotal(int tasksTotal) {
            this.tasksTotal = tasksTotal;
        }

        public int getStreak() {
            return streak;
        }

        public void setStreak(int streak) {
            this.streak = streak;
        }
    }

    public static class PomodoroSession implements Serializable {
        private static final long serialVersionUID = 1L;

        private LocalDate date;
        private int focusCount;

        public PomodoroSession(LocalDate date, int focusCount) {
            this.date = date;
            this.focusCount = focusCount;
        }

        public LocalDate getDate() {
            return date;
        }

        public int getFocusCount() {
            return focusCount;
        }

        public void setFocusCount(int focusCount) {
            this.focusCount = focusCount;
        }
    }

    public static class UserSettings implements Serializable {
        private static final long serialVersionUID = 1L;

        private String theme;
        private String tasksSortBy = "Date Created";
        private boolean tasksSortAsc = true;
        private String notesSortBy = "Last Modified";
        private boolean notesSortAsc = false;

        public UserSettings(String theme) {
            this.theme = theme;
        }

        public String getTheme() {
            return theme;
        }

        public void setTheme(String theme) {
            this.theme = theme;
        }

        public String getTasksSortBy() {
            return tasksSortBy;
        }

        public void setTasksSortBy(String tasksSortBy) {
            this.tasksSortBy = tasksSortBy;
        }

        public boolean isTasksSortAsc() {
            return tasksSortAsc;
        }

        public void setTasksSortAsc(boolean tasksSortAsc) {
            this.tasksSortAsc = tasksSortAsc;
        }

        public String getNotesSortBy() {
            return notesSortBy;
        }

        public void setNotesSortBy(String notesSortBy) {
            this.notesSortBy = notesSortBy;
        }

        public boolean isNotesSortAsc() {
            return notesSortAsc;
        }

        public void setNotesSortAsc(boolean notesSortAsc) {
            this.notesSortAsc = notesSortAsc;
        }
    }

    public static class AppSettings implements Serializable {
        private static final long serialVersionUID = 1L;

        private boolean rememberMe;
        private String lastUsername;

        public AppSettings(boolean rememberMe, String lastUsername) {
            this.rememberMe = rememberMe;
            this.lastUsername = lastUsername;
        }

        public boolean isRememberMe() {
            return rememberMe;
        }

        public void setRememberMe(boolean rememberMe) {
            this.rememberMe = rememberMe;
        }

        public String getLastUsername() {
            return lastUsername;
        }

        public void setLastUsername(String lastUsername) {
            this.lastUsername = lastUsername;
        }
    }
}
