package ui.panels;

import model.Models;
import service.Services;
import util.DateFormatUtil;
import util.QuoteUtil;
import util.SimpleDocumentListener;
import util.ThemeManager;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.AbstractDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyledDocument;
import javax.swing.text.StyledEditorKit;
import javax.swing.text.StyleConstants;
import javax.swing.text.rtf.RTFEditorKit;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public final class AppPanels {
    private AppPanels() {}

    public static class DashboardPanel extends JPanel {
        private final Services.TaskManager taskManager;
        private final Services.NoteManager noteManager;
        private final Services.StatsManager statsManager;
        private final Consumer<Models.Task> onTaskOpen;
        private final Consumer<Models.Note> onNoteOpen;

        private final JLabel dateTimeLabel = new JLabel();
        private final JLabel streakLabel = new JLabel("Streak: 0 days");
        private final JLabel completedLabel = new JLabel("Completed: 0 / 0");
        private final JLabel quoteLabel = new JLabel();
        private final JList<Models.Task> tasksList = new JList<>();
        private final JList<Models.Note> notesList = new JList<>();
        private final ProgressChart progressChart = new ProgressChart();
        private final JPanel tasksCard = new JPanel(new CardLayout());
        private final JPanel notesCard = new JPanel(new CardLayout());
        private final JLabel tasksEmptyLabel = new JLabel("No tasks yet. Add your first task to get started.");
        private final JLabel notesEmptyLabel = new JLabel("No notes yet. Create your first note.");

        public DashboardPanel(Services.TaskManager taskManager, Services.NoteManager noteManager, Services.StatsManager statsManager,
                              Consumer<Models.Task> onTaskOpen, Consumer<Models.Note> onNoteOpen) {
            this.taskManager = taskManager;
            this.noteManager = noteManager;
            this.statsManager = statsManager;
            this.onTaskOpen = onTaskOpen;
            this.onNoteOpen = onNoteOpen;
            setLayout(new BorderLayout(15, 15));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel header = new JPanel(new BorderLayout());
            JLabel title = new JLabel("Dashboard");
            title.setFont(UIStyle.FONT_TITLE);
            dateTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            header.add(title, BorderLayout.WEST);
            header.add(dateTimeLabel, BorderLayout.EAST);

            JPanel mainRow = new JPanel(new GridLayout(1, 3, 12, 12));
            tasksEmptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            notesEmptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            tasksCard.add(new JScrollPane(tasksList), "list");
            tasksCard.add(tasksEmptyLabel, "empty");
            notesCard.add(new JScrollPane(notesList), "list");
            notesCard.add(notesEmptyLabel, "empty");
            mainRow.add(createCard("Tasks", tasksCard));
            mainRow.add(createCard("Recent Notes", notesCard));
            mainRow.add(createCard("Progress", progressChart));

            JPanel statsRow = new JPanel(new GridLayout(1, 2, 12, 12));
            statsRow.add(createCard("Streak", streakLabel));
            statsRow.add(createCard("Completed", completedLabel));

            JPanel bottom = new JPanel(new BorderLayout(10, 10));
            bottom.add(statsRow, BorderLayout.NORTH);
            quoteLabel.setFont(UIStyle.FONT_MEDIUM);
            bottom.add(quoteLabel, BorderLayout.SOUTH);

            add(header, BorderLayout.NORTH);
            add(mainRow, BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);

            quoteLabel.setText("Quote: " + QuoteUtil.randomQuote());
            tasksList.setToolTipText("Double-click a task to open it");
            notesList.setToolTipText("Double-click a note to open it");
            progressChart.setToolTipText("Completed vs Remaining tasks");

            tasksList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JLabel label = new JLabel(value.getTitle());
                label.setOpaque(true);
                label.setFont(UIStyle.FONT_MEDIUM);
                if (isSelected) {
                    label.setBackground(ThemeManager.getTheme().getPrimary());
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(ThemeManager.getTheme().getCard());
                    label.setForeground(ThemeManager.getTheme().getText());
                }
                return label;
            });

            notesList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JLabel label = new JLabel(value.getTitle());
                label.setOpaque(true);
                label.setFont(UIStyle.FONT_MEDIUM);
                if (isSelected) {
                    label.setBackground(ThemeManager.getTheme().getPrimary());
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(ThemeManager.getTheme().getCard());
                    label.setForeground(ThemeManager.getTheme().getText());
                }
                return label;
            });

            tasksList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && onTaskOpen != null) {
                        Models.Task task = tasksList.getSelectedValue();
                        if (task != null) {
                            onTaskOpen.accept(task);
                        }
                    }
                }
            });

            notesList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && onNoteOpen != null) {
                        Models.Note note = notesList.getSelectedValue();
                        if (note != null) {
                            onNoteOpen.accept(note);
                        }
                    }
                }
            });

            Timer timer = new Timer(1000, e -> dateTimeLabel.setText(DateFormatUtil.format(LocalDateTime.now())));
            timer.start();

            refresh();
        }

        public void refresh() {
            List<Models.Task> tasksToday = taskManager.tasksForDate(LocalDate.now());
            if (tasksToday.isEmpty()) {
                tasksToday = taskManager.getTasks();
            }
            tasksList.setListData(tasksToday.toArray(new Models.Task[0]));
            CardLayout tasksLayout = (CardLayout) tasksCard.getLayout();
            tasksLayout.show(tasksCard, tasksToday.isEmpty() ? "empty" : "list");

            List<Models.Note> sortedNotes = noteManager.getNotes().stream()
                    .sorted(Comparator.comparing(Models.Note::getUpdatedAt).reversed())
                    .toList();
            notesList.setListData(sortedNotes.stream()
                    .limit(6)
                    .toArray(Models.Note[]::new));
            CardLayout notesLayout = (CardLayout) notesCard.getLayout();
            notesLayout.show(notesCard, sortedNotes.isEmpty() ? "empty" : "list");

            Models.DailyStats stats = statsManager.refreshStats(taskManager.getTasks());
            int total = stats.getTasksTotal();
            int completed = stats.getTasksCompleted();
            int percent = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
            progressChart.setData(completed, total);
            streakLabel.setText("Streak: " + stats.getStreak() + " days");
            completedLabel.setText("Completed: " + completed + " / " + total + " (" + percent + "%)");
        }

        private JPanel createCard(String title, java.awt.Component content) {
            JPanel card = new JPanel(new BorderLayout(8, 8));
            card.setName("card");
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getTheme().getPrimary(), 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
            JLabel label = new JLabel(title);
            label.setFont(UIStyle.FONT_BOLD);
            card.add(label, BorderLayout.NORTH);
            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private static class ProgressChart extends JPanel {
            private int completed;
            private int total;

            ProgressChart() {
                setPreferredSize(new Dimension(240, 140));
            }

            void setData(int completed, int total) {
                this.completed = completed;
                this.total = total;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int max = Math.max(total, 1);
                int remaining = Math.max(total - completed, 0);

                int padding = 16;
                int labelWidth = 90;
                int barHeight = 16;
                int gap = 14;
                int barX = padding + labelWidth;
                int barWidth = Math.max(60, getWidth() - barX - padding);
                int startY = padding + 10;

                drawBar(g2, "Completed", completed, max, barX, startY, barWidth, barHeight,
                        ThemeManager.getTheme().getPrimary());
                drawBar(g2, "Remaining", remaining, max, barX, startY + barHeight + gap, barWidth, barHeight,
                        ThemeManager.getTheme().getMuted());

                g2.setColor(ThemeManager.getTheme().getText());
                g2.setFont(UIStyle.FONT_MEDIUM);
                g2.drawString("Completed " + completed + " of " + total, padding, startY + barHeight + gap + barHeight + 22);

                g2.setFont(UIStyle.FONT_REGULAR);
                g2.drawString("Completed", padding, startY + barHeight - 3);
                g2.drawString("Remaining", padding, startY + barHeight + gap + barHeight - 3);
            }

            private void drawBar(Graphics2D g2, String label, int value, int max, int x, int y, int width, int height, Color color) {
                g2.setColor(new Color(ThemeManager.getTheme().getCard().getRGB()));
                g2.fillRoundRect(x, y, width, height, 10, 10);
                int filled = (int) Math.round(width * (value / (double) max));
                g2.setColor(color);
                g2.fillRoundRect(x, y, filled, height, 10, 10);
                g2.setColor(ThemeManager.getTheme().getText());
                g2.setFont(UIStyle.FONT_REGULAR);
                g2.drawString(String.valueOf(value), x + width + 6, y + height - 2);
            }
        }
    }

    public static class AnalyticsPanel extends JPanel {
        private final Services.TaskManager taskManager;
        private final Services.NoteManager noteManager;
        private final Services.StatsManager statsManager;

        private final JLabel totalNotesLabel = new JLabel();
        private final JLabel totalTasksLabel = new JLabel();
        private final JLabel totalWordsLabel = new JLabel();
        private final JLabel streakLabel = new JLabel();
        private final JLabel monthlySummaryLabel = new JLabel();
        private final JList<String> categoriesList = new JList<>();
        private final WeeklyChart weeklyChart = new WeeklyChart();

        private final List<JPanel> cards = new ArrayList<>();

        public AnalyticsPanel(Services.TaskManager taskManager, Services.NoteManager noteManager, Services.StatsManager statsManager) {
            this.taskManager = taskManager;
            this.noteManager = noteManager;
            this.statsManager = statsManager;

            setLayout(new BorderLayout(15, 15));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Analytics");
            title.setFont(UIStyle.FONT_TITLE);

            JPanel top = new JPanel(new GridLayout(1, 4, 12, 12));
            top.add(createCard("Total Notes", totalNotesLabel));
            top.add(createCard("Tasks Completed", totalTasksLabel));
            top.add(createCard("Words Written", totalWordsLabel));
            top.add(createCard("Streak", streakLabel));

            JPanel middle = new JPanel(new GridLayout(1, 2, 12, 12));
            middle.add(createCard("Weekly Activity", weeklyChart));
            middle.add(createCard("Top Categories", new JScrollPane(categoriesList)));

            JPanel bottom = new JPanel(new GridLayout(1, 1, 12, 12));
            bottom.add(createCard("Monthly Summary", monthlySummaryLabel));

            add(title, BorderLayout.NORTH);
            add(top, BorderLayout.CENTER);

            JPanel lower = new JPanel(new BorderLayout(12, 12));
            lower.add(middle, BorderLayout.CENTER);
            lower.add(bottom, BorderLayout.SOUTH);
            add(lower, BorderLayout.SOUTH);

            refresh();
        }

        public void refresh() {
            List<Models.Task> tasks = taskManager.getTasks();
            List<Models.Note> notes = noteManager.getNotes();

            totalNotesLabel.setText(String.valueOf(notes.size()));

            long completedTasks = tasks.stream().filter(t -> t.getStatus() == Models.TaskStatus.COMPLETED).count();
            totalTasksLabel.setText(String.valueOf(completedTasks));

            int words = notes.stream().mapToInt(n -> countWords(n.getContent())).sum();
            totalWordsLabel.setText(String.valueOf(words));

            Models.DailyStats stats = statsManager.refreshStats(tasks);
            streakLabel.setText(stats.getStreak() + " days");

            refreshWeeklyActivity(tasks);
            refreshCategories(tasks);
            refreshMonthlySummary(tasks, notes);
            updateCardBorders();
        }

        private void refreshWeeklyActivity(List<Models.Task> tasks) {
            LocalDate today = LocalDate.now();
            int[] counts = new int[7];
            String[] labels = new String[7];
            for (int i = 0; i < 7; i++) {
                LocalDate day = today.minusDays(6 - i);
                labels[i] = day.getDayOfWeek().name().substring(0, 3);
                int count = 0;
                for (Models.Task task : tasks) {
                    if (task.getCompletedAt() == null) {
                        continue;
                    }
                    if (task.getCompletedAt().toLocalDate().equals(day)) {
                        count++;
                    }
                }
                counts[i] = count;
            }
            weeklyChart.setData(labels, counts);
        }

        private void refreshCategories(List<Models.Task> tasks) {
            Map<String, Integer> counts = new HashMap<>();
            for (Models.Task task : tasks) {
                String category = task.getCategory();
                if (category == null || category.isBlank()) {
                    continue;
                }
                counts.merge(category.trim(), 1, Integer::sum);
            }
            List<String> items = counts.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(6)
                    .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                    .toList();
            if (items.isEmpty()) {
                categoriesList.setListData(new String[]{"No categories yet"});
            } else {
                categoriesList.setListData(items.toArray(new String[0]));
            }
        }

        private void refreshMonthlySummary(List<Models.Task> tasks, List<Models.Note> notes) {
            LocalDate today = LocalDate.now();
            int completedThisMonth = 0;
            for (Models.Task task : tasks) {
                if (task.getCompletedAt() == null) {
                    continue;
                }
                LocalDate completed = task.getCompletedAt().toLocalDate();
                if (completed.getMonth() == today.getMonth() && completed.getYear() == today.getYear()) {
                    completedThisMonth++;
                }
            }

            int notesThisMonth = 0;
            for (Models.Note note : notes) {
                LocalDateTime createdAt = note.getCreatedAt();
                if (createdAt == null) {
                    createdAt = note.getUpdatedAt();
                }
                if (createdAt == null) {
                    continue;
                }
                LocalDate created = createdAt.toLocalDate();
                if (created.getMonth() == today.getMonth() && created.getYear() == today.getYear()) {
                    notesThisMonth++;
                }
            }
            monthlySummaryLabel.setText("This month: " + completedThisMonth + " tasks completed • " + notesThisMonth + " notes created");
        }

        private int countWords(String text) {
            if (text == null || text.trim().isEmpty()) {
                return 0;
            }
            return text.trim().split("\\s+").length;
        }

        private JPanel createCard(String title, java.awt.Component content) {
            JPanel card = new JPanel(new BorderLayout(8, 8));
            card.setName("card");
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getTheme().getPrimary(), 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
            JLabel label = new JLabel(title);
            label.setFont(UIStyle.FONT_BOLD);
            card.add(label, BorderLayout.NORTH);
            card.add(content, BorderLayout.CENTER);
            cards.add(card);
            return card;
        }

        private void updateCardBorders() {
            for (JPanel card : cards) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.getTheme().getPrimary(), 1),
                        new EmptyBorder(12, 12, 12, 12)
                ));
            }
        }

        private static class WeeklyChart extends JPanel {
            private String[] labels = new String[0];
            private int[] values = new int[0];

            WeeklyChart() {
                setPreferredSize(new Dimension(240, 140));
            }

            void setData(String[] labels, int[] values) {
                this.labels = labels;
                this.values = values;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int padding = 16;
                int width = getWidth() - padding * 2;
                int height = getHeight() - padding * 2 - 20;
                int max = 1;
                int total = 0;
                for (int value : values) {
                    max = Math.max(max, value);
                    total += value;
                }
                if (values.length == 0 || total == 0) {
                    g2.setColor(ThemeManager.getTheme().getMuted());
                    g2.setFont(UIStyle.FONT_MEDIUM);
                    String msg = "No activity yet";
                    int msgWidth = g2.getFontMetrics().stringWidth(msg);
                    g2.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2);
                    return;
                }
                int barCount = values.length == 0 ? 1 : values.length;
                int gap = 6;
                int barWidth = Math.max(12, (width - (barCount - 1) * gap) / barCount);

                for (int i = 0; i < values.length; i++) {
                    int barHeight = (int) Math.round(height * (values[i] / (double) max));
                    int x = padding + i * (barWidth + gap);
                    int y = padding + height - barHeight;
                    g2.setColor(ThemeManager.getTheme().getPrimary());
                    g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);

                    g2.setColor(ThemeManager.getTheme().getText());
                    g2.setFont(UIStyle.FONT_REGULAR);
                    String label = labels[i];
                    int labelWidth = g2.getFontMetrics().stringWidth(label);
                    g2.drawString(label, x + (barWidth - labelWidth) / 2, padding + height + 15);
                }
            }
        }
    }

    public static class KanbanPanel extends JPanel {
        private final Services.TaskManager taskManager;
        private final Runnable onChange;

        private final JList<Models.Task> todoList = new JList<>();
        private final JList<Models.Task> progressList = new JList<>();
        private final JList<Models.Task> doneList = new JList<>();
        private final JPanel todoCard = new JPanel(new CardLayout());
        private final JPanel progressCard = new JPanel(new CardLayout());
        private final JPanel doneCard = new JPanel(new CardLayout());
        private final JLabel todoEmptyLabel = new JLabel("No tasks in To Do");
        private final JLabel progressEmptyLabel = new JLabel("No tasks in Progress");
        private final JLabel doneEmptyLabel = new JLabel("No tasks in Done");

        public KanbanPanel(Services.TaskManager taskManager, Runnable onChange) {
            this.taskManager = taskManager;
            this.onChange = onChange;
            setLayout(new BorderLayout(15, 15));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Kanban Board");
            title.setFont(UIStyle.FONT_TITLE);

            JPanel board = new JPanel(new GridLayout(1, 3, 12, 12));
            board.add(createColumn("To Do", todoList, todoCard, todoEmptyLabel, Models.TaskStatus.PENDING));
            board.add(createColumn("In Progress", progressList, progressCard, progressEmptyLabel, Models.TaskStatus.IN_PROGRESS));
            board.add(createColumn("Done", doneList, doneCard, doneEmptyLabel, Models.TaskStatus.COMPLETED));

            add(title, BorderLayout.NORTH);
            add(board, BorderLayout.CENTER);

            configureList(todoList, Models.TaskStatus.PENDING);
            configureList(progressList, Models.TaskStatus.IN_PROGRESS);
            configureList(doneList, Models.TaskStatus.COMPLETED);

            refresh();
        }

        public void refresh() {
            List<Models.Task> tasks = taskManager.getTasks();
            todoList.setListData(tasks.stream()
                    .filter(t -> t.getStatus() == Models.TaskStatus.PENDING)
                    .toArray(Models.Task[]::new));
            progressList.setListData(tasks.stream()
                    .filter(t -> t.getStatus() == Models.TaskStatus.IN_PROGRESS)
                    .toArray(Models.Task[]::new));
            doneList.setListData(tasks.stream()
                    .filter(t -> t.getStatus() == Models.TaskStatus.COMPLETED)
                    .toArray(Models.Task[]::new));
            updateColumn(todoCard, todoList);
            updateColumn(progressCard, progressList);
            updateColumn(doneCard, doneList);
        }

        private JPanel createColumn(String title, JList<Models.Task> list, JPanel cardBody, JLabel emptyLabel,
                                    Models.TaskStatus status) {
            JPanel card = new JPanel(new BorderLayout(8, 8));
            card.setName("card");
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getTheme().getPrimary(), 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
            JLabel label = new JLabel(title);
            label.setFont(UIStyle.FONT_BOLD);
            card.add(label, BorderLayout.NORTH);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setFont(UIStyle.FONT_MEDIUM);
            cardBody.add(new JScrollPane(list), "list");
            cardBody.add(emptyLabel, "empty");
            card.add(cardBody, BorderLayout.CENTER);
            return card;
        }

        private void configureList(JList<Models.Task> list, Models.TaskStatus status) {
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setToolTipText("Drag a task to move it between columns");
            list.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
                JPanel panel = new JPanel(new BorderLayout(4, 4));
                panel.setBorder(new EmptyBorder(6, 6, 6, 6));
                panel.setBackground(isSelected ? ThemeManager.getTheme().getPrimary() : ThemeManager.getTheme().getCard());
                JLabel title = new JLabel(value.getTitle());
                title.setFont(UIStyle.FONT_MEDIUM);
                title.setForeground(isSelected ? Color.WHITE : ThemeManager.getTheme().getText());
                panel.add(title, BorderLayout.NORTH);
                if (value.getDueDate() != null) {
                    JLabel due = new JLabel("Due: " + DateFormatUtil.format(value.getDueDate()));
                    due.setFont(UIStyle.FONT_REGULAR);
                    due.setForeground(isSelected ? Color.WHITE : ThemeManager.getTheme().getMuted());
                    panel.add(due, BorderLayout.SOUTH);
                }
                return panel;
            });

            list.setDragEnabled(true);
            list.setTransferHandler(new TaskTransferHandler(status));
        }

        private void updateColumn(JPanel card, JList<Models.Task> list) {
            CardLayout layout = (CardLayout) card.getLayout();
            layout.show(card, list.getModel().getSize() == 0 ? "empty" : "list");
        }

        private class TaskTransferHandler extends javax.swing.TransferHandler {
            private final Models.TaskStatus targetStatus;

            TaskTransferHandler(Models.TaskStatus targetStatus) {
                this.targetStatus = targetStatus;
            }

            @Override
            public int getSourceActions(JComponent c) {
                return MOVE;
            }

            @Override
            protected Transferable createTransferable(JComponent c) {
                if (c instanceof JList<?> list) {
                    Object value = list.getSelectedValue();
                    if (value instanceof Models.Task task) {
                        return new java.awt.datatransfer.StringSelection(task.getId());
                    }
                }
                return null;
            }

            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.stringFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    String id = (String) support.getTransferable()
                            .getTransferData(java.awt.datatransfer.DataFlavor.stringFlavor);
                    Models.Task task = taskManager.getTasks().stream()
                            .filter(t -> t.getId().equals(id))
                            .findFirst()
                            .orElse(null);
                    if (task == null) {
                        return false;
                    }
                    task.setStatus(targetStatus);
                    taskManager.save();
                    refresh();
                    onChange.run();
                    return true;
                } catch (Exception e) {
                    System.err.println("Failed to move task in Kanban board.");
                    e.printStackTrace();
                    return false;
                }
            }
        }
    }

    public static class TasksPanel extends JPanel {
        private final Services.TaskManager taskManager;
        private final Services.TrashManager trashManager;
        private final Services.SettingsManager settingsManager;
        private final Runnable onChange;
        private final Runnable onTrashChange;

        private final JTextField searchField = new JTextField();
        private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "Pending", "In Progress", "Completed"});
        private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"Date Created", "Due Date", "Priority", "Completion Status", "Alphabetical"});
        private final JButton sortDirBtn = new JButton("Asc");
        private final JTable table;
        private final TaskTableModel tableModel;
        private final JLabel detailsLabel = new JLabel("Select a task to see details.");
        private Models.UserSettings userSettings;
        private final JLabel emptyLabel = new JLabel("No tasks yet. Click Add to create your first task.");

        public TasksPanel(Services.TaskManager taskManager, Services.TrashManager trashManager, Services.SettingsManager settingsManager,
                          Runnable onChange, Runnable onTrashChange) {
            this.taskManager = taskManager;
            this.trashManager = trashManager;
            this.settingsManager = settingsManager;
            this.onChange = onChange;
            this.onTrashChange = onTrashChange;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel top = new JPanel(new BorderLayout(12, 12));
            JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
            searchPanel.add(new JLabel("Search"), BorderLayout.WEST);
            searchPanel.add(searchField, BorderLayout.CENTER);

            JPanel filterPanel = new JPanel(new GridLayout(1, 3, 8, 8));
            filterPanel.add(statusFilter);
            filterPanel.add(sortBy);
            filterPanel.add(sortDirBtn);

            top.add(searchPanel, BorderLayout.CENTER);
            top.add(filterPanel, BorderLayout.EAST);
            searchField.setToolTipText("Search tasks by title");
            statusFilter.setToolTipText("Filter tasks by status");
            sortBy.setToolTipText("Sort tasks");
            sortDirBtn.setToolTipText("Toggle ascending / descending");

            JPanel actions = new JPanel(new GridLayout(1, 3, 10, 10));
            JButton addBtn = new JButton("Add");
            JButton editBtn = new JButton("Edit");
            JButton deleteBtn = new JButton("Delete");
            addBtn.setToolTipText("Create a new task");
            editBtn.setToolTipText("Edit the selected task");
            deleteBtn.setToolTipText("Move task to Trash");
            actions.add(addBtn);
            actions.add(editBtn);
            actions.add(deleteBtn);
            top.add(actions, BorderLayout.SOUTH);

            tableModel = new TaskTableModel();
            table = new JTable(tableModel);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.getColumnModel().getColumn(0).setMaxWidth(70);

            JPanel detailsPanel = new JPanel(new BorderLayout());
            detailsPanel.setName("card");
            detailsPanel.setBorder(BorderFactory.createTitledBorder("Details"));
            detailsLabel.setVerticalAlignment(SwingConstants.TOP);
            detailsPanel.add(detailsLabel, BorderLayout.CENTER);
            emptyLabel.setFont(UIStyle.FONT_MEDIUM);

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);
            add(detailsPanel, BorderLayout.SOUTH);

            addBtn.addActionListener(e -> openTaskDialog(null));
            editBtn.addActionListener(e -> editSelected());
            deleteBtn.addActionListener(e -> deleteSelected());

            searchField.getDocument().addDocumentListener((SimpleDocumentListener) e -> refreshTable());
            statusFilter.addActionListener(e -> refreshTable());
            sortBy.addActionListener(e -> updateSortPreference());
            sortDirBtn.addActionListener(e -> toggleSortDirection());
            table.getSelectionModel().addListSelectionListener(e -> showDetails());

            loadSortPreference();
            tableModel.setTasks(taskManager.getTasks());
        }

        private void openTaskDialog(Models.Task task) {
            TaskDialog dialog = new TaskDialog(task);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                if (task == null) {
                    taskManager.addTask(dialog.getTask());
                } else {
                    taskManager.updateTask(task);
                }
                refreshTable();
                onChange.run();
            }
        }

        private void editSelected() {
            Models.Task task = getSelectedTask();
            if (task == null) {
                return;
            }
            openTaskDialog(task);
        }

        private void deleteSelected() {
            Models.Task task = getSelectedTask();
            if (task == null) {
                return;
            }
            trashManager.moveTask(task);
            taskManager.deleteTask(task);
            refreshTable();
            onChange.run();
            onTrashChange.run();
        }

        private void toggleSelected() {
            Models.Task task = getSelectedTask();
            if (task == null) {
                return;
            }
            boolean completed = task.getStatus() != Models.TaskStatus.COMPLETED;
            taskManager.toggleComplete(task, completed);
            refreshTable();
            onChange.run();
        }

        private Models.Task getSelectedTask() {
            int row = table.getSelectedRow();
            if (row < 0) {
                return null;
            }
            return tableModel.getTaskAt(row);
        }

        private void showDetails() {
            Models.Task task = getSelectedTask();
            if (task == null) {
                detailsLabel.setText("Select a task to see details.");
                return;
            }
            StringBuilder sb = new StringBuilder("<html>");
            sb.append("<b>Title:</b> ").append(task.getTitle()).append("<br>");
            if (task.getDescription() != null && !task.getDescription().isBlank()) {
                sb.append("<b>Description:</b> ").append(task.getDescription()).append("<br>");
            }
            if (task.getDueDate() != null) {
                sb.append("<b>Due:</b> ").append(DateFormatUtil.format(task.getDueDate())).append("<br>");
            }
            if (task.getPriority() != null) {
                sb.append("<b>Priority:</b> ").append(task.getPriority()).append("<br>");
            }
            if (task.getCategory() != null && !task.getCategory().isBlank()) {
                sb.append("<b>Category:</b> ").append(task.getCategory()).append("<br>");
            }
            sb.append("<b>Status:</b> ").append(task.getStatus()).append("</html>");
            detailsLabel.setText(sb.toString());
        }

        private void refreshTable() {
            String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
            String status = (String) statusFilter.getSelectedItem();

            List<Models.Task> filtered = new ArrayList<>();
            for (Models.Task task : taskManager.getTasks()) {
                boolean matchesQuery = query.isBlank() || task.getTitle().toLowerCase(Locale.ROOT).contains(query);
                boolean matchesStatus = "All".equals(status)
                        || ("Pending".equals(status) && task.getStatus() == Models.TaskStatus.PENDING)
                        || ("In Progress".equals(status) && task.getStatus() == Models.TaskStatus.IN_PROGRESS)
                        || ("Completed".equals(status) && task.getStatus() == Models.TaskStatus.COMPLETED);
                if (matchesQuery && matchesStatus) {
                    filtered.add(task);
                }
            }
            filtered.sort(getTaskComparator());
            tableModel.setTasks(filtered);
            if (filtered.isEmpty()) {
                detailsLabel.setText("No tasks to show. Click Add to create one.");
            } else {
                showDetails();
            }
        }

        public void refresh() {
            refreshTable();
        }

        public void selectTask(Models.Task task) {
            if (task == null) {
                return;
            }
            searchField.setText("");
            statusFilter.setSelectedItem("All");
            refreshTable();
            int row = tableModel.findRowById(task.getId());
            if (row >= 0) {
                table.setRowSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
            }
        }

        private void loadSortPreference() {
            userSettings = settingsManager.loadUserSettings();
            String sortValue = userSettings.getTasksSortBy();
            sortBy.setSelectedItem(sortValue == null ? "Date Created" : sortValue);
            sortDirBtn.setText(userSettings.isTasksSortAsc() ? "Asc" : "Desc");
        }

        private void updateSortPreference() {
            if (userSettings == null) {
                userSettings = settingsManager.loadUserSettings();
            }
            userSettings.setTasksSortBy((String) sortBy.getSelectedItem());
            userSettings.setTasksSortAsc("Asc".equals(sortDirBtn.getText()));
            settingsManager.saveUserSettings(userSettings);
            refreshTable();
        }

        private void toggleSortDirection() {
            sortDirBtn.setText("Asc".equals(sortDirBtn.getText()) ? "Desc" : "Asc");
            updateSortPreference();
        }

        private Comparator<Models.Task> getTaskComparator() {
            String sortKey = (String) sortBy.getSelectedItem();
            Comparator<Models.Task> comparator;
            if ("Due Date".equals(sortKey)) {
                comparator = Comparator.comparing(Models.Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));
            } else if ("Priority".equals(sortKey)) {
                comparator = Comparator.comparing(Models.Task::getPriority, Comparator.nullsLast(Comparator.naturalOrder()));
            } else if ("Completion Status".equals(sortKey)) {
                comparator = Comparator.comparing(Models.Task::getStatus, Comparator.nullsLast(Comparator.naturalOrder()));
            } else if ("Alphabetical".equals(sortKey)) {
                comparator = Comparator.comparing(task -> {
                    String title = task.getTitle();
                    return title == null ? "" : title;
                }, String.CASE_INSENSITIVE_ORDER);
            } else {
                comparator = Comparator.comparing(Models.Task::getCreatedAt);
            }
            if ("Desc".equals(sortDirBtn.getText())) {
                comparator = comparator.reversed();
            }
            return comparator;
        }

        private class TaskTableModel extends AbstractTableModel {
            private final String[] columns = {"Done", "Task"};
            private List<Models.Task> data = new ArrayList<>();

            public void setTasks(List<Models.Task> tasks) {
                data = tasks;
                fireTableDataChanged();
            }

            public Models.Task getTaskAt(int row) {
                return data.get(row);
            }

            public int findRowById(String id) {
                for (int i = 0; i < data.size(); i++) {
                    if (data.get(i).getId().equals(id)) {
                        return i;
                    }
                }
                return -1;
            }

            @Override
            public int getRowCount() {
                return data.size();
            }

            @Override
            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return columns[column];
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return columnIndex == 0;
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                Models.Task task = data.get(rowIndex);
                if (columnIndex == 0) {
                    return task.getStatus() == Models.TaskStatus.COMPLETED;
                }
                return task.getTitle();
            }

            @Override
            public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
                if (columnIndex != 0) {
                    return;
                }
                Models.Task task = data.get(rowIndex);
                boolean completed = Boolean.TRUE.equals(aValue);
                taskManager.toggleComplete(task, completed);
                fireTableRowsUpdated(rowIndex, rowIndex);
                onChange.run();
            }
        }

        private class TaskDialog extends JDialog {
            private final JTextField titleField = new JTextField();
            private final JTextField descriptionField = new JTextField();
            private final JTextField dueDateField = new JTextField();
            private final JComboBox<Models.TaskPriority> priorityField = new JComboBox<>(Models.TaskPriority.values());
            private final JTextField categoryField = new JTextField();
            private boolean saved;
            private final Models.Task task;

            TaskDialog(Models.Task task) {
                super(javax.swing.SwingUtilities.getWindowAncestor(TasksPanel.this), "Task Details", ModalityType.APPLICATION_MODAL);
                this.task = task == null ? new Models.Task("") : task;
                setSize(420, 320);
                setLocationRelativeTo(TasksPanel.this);
                initForm();
                if (task != null) {
                    populate(task);
                }
            }

            private void initForm() {
                JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
                panel.setBorder(new EmptyBorder(15, 15, 15, 15));
                panel.add(new JLabel("Title *"));
                panel.add(titleField);
                panel.add(new JLabel("Description"));
                panel.add(descriptionField);
                panel.add(new JLabel("Due Date (yyyy-MM-dd)"));
                panel.add(dueDateField);
                panel.add(new JLabel("Priority"));
                panel.add(priorityField);
                panel.add(new JLabel("Category"));
                panel.add(categoryField);

                JButton saveBtn = new JButton("Save");
                JButton cancelBtn = new JButton("Cancel");
                panel.add(saveBtn);
                panel.add(cancelBtn);

                saveBtn.addActionListener(e -> onSave());
                cancelBtn.addActionListener(e -> dispose());

                add(panel);
            }

            private void populate(Models.Task task) {
                titleField.setText(task.getTitle());
                descriptionField.setText(task.getDescription());
                if (task.getDueDate() != null) {
                    dueDateField.setText(task.getDueDate().format(DateTimeFormatter.ISO_DATE));
                }
                if (task.getPriority() != null) {
                    priorityField.setSelectedItem(task.getPriority());
                }
                categoryField.setText(task.getCategory());
            }

            private void onSave() {
                String title = titleField.getText().trim();
                if (title.isBlank()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Title is required.");
                    return;
                }
                task.setTitle(title);
                task.setDescription(descriptionField.getText().trim());
                task.setCategory(categoryField.getText().trim());
                task.setPriority((Models.TaskPriority) priorityField.getSelectedItem());
                String dateValue = dueDateField.getText().trim();
                if (!dateValue.isBlank()) {
                    try {
                        task.setDueDate(LocalDate.parse(dateValue, DateTimeFormatter.ISO_DATE));
                    } catch (java.time.format.DateTimeParseException ex) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Invalid date. Use yyyy-MM-dd.");
                        return;
                    }
                } else {
                    task.setDueDate(null);
                }
                saved = true;
                dispose();
            }

            boolean isSaved() {
                return saved;
            }

            Models.Task getTask() {
                return task;
            }
        }
    }

    public static class NotesPanel extends JPanel {
        private final Services.NoteManager noteManager;
        private final Services.TrashManager trashManager;
        private final Services.SettingsManager settingsManager;
        private final Runnable onTrashChange;
        private final JList<Models.Note> notesList = new JList<>();
        private final JTextField searchField = new JTextField();
        private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"Last Modified", "Date Created", "Alphabetical"});
        private final JButton sortDirBtn = new JButton("Desc");
        private final JTabbedPane tabbedPane = new JTabbedPane();
        private final Map<String, EditorTab> openTabs = new HashMap<>();
        private Models.UserSettings userSettings;
        private final JLabel listEmptyLabel = new JLabel("No notes yet. Click New to create your first note.");

        public NotesPanel(Services.NoteManager noteManager, Services.TrashManager trashManager, Services.SettingsManager settingsManager,
                          Runnable onTrashChange) {
            this.noteManager = noteManager;
            this.trashManager = trashManager;
            this.settingsManager = settingsManager;
            this.onTrashChange = onTrashChange;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            notesList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JLabel label = new JLabel(value.getTitle());
                label.setOpaque(true);
                label.setFont(UIStyle.FONT_MEDIUM);
                if (isSelected) {
                    label.setBackground(ThemeManager.getTheme().getPrimary());
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(ThemeManager.getTheme().getCard());
                    label.setForeground(ThemeManager.getTheme().getText());
                }
                return label;
            });

            notesList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        openSelected();
                    }
                }
            });

            JPanel listPanel = new JPanel(new BorderLayout(8, 8));
            JPanel listHeader = new JPanel(new GridLayout(1, 3, 6, 6));
            listHeader.add(searchField);
            listHeader.add(sortBy);
            listHeader.add(sortDirBtn);
            listPanel.add(listHeader, BorderLayout.NORTH);
            listPanel.add(new JScrollPane(notesList), BorderLayout.CENTER);
            listEmptyLabel.setFont(UIStyle.FONT_MEDIUM);
            listEmptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            listPanel.add(listEmptyLabel, BorderLayout.SOUTH);
            searchField.setToolTipText("Search notes by title");
            sortBy.setToolTipText("Sort notes");
            sortDirBtn.setToolTipText("Toggle ascending / descending");

            JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JButton newBtn = new JButton("New");
            JButton openBtn = new JButton("Open");
            JButton saveBtn = new JButton("Save");
            JButton deleteBtn = new JButton("Delete");
            newBtn.setToolTipText("Create a new note");
            openBtn.setToolTipText("Open the selected note in a tab");
            saveBtn.setToolTipText("Save the active note");
            deleteBtn.setToolTipText("Move selected note to Trash");
            toolbar.add(newBtn);
            toolbar.add(openBtn);
            toolbar.add(saveBtn);
            toolbar.add(deleteBtn);
            rightPanel.add(toolbar, BorderLayout.NORTH);
            rightPanel.add(tabbedPane, BorderLayout.CENTER);

            JPanel root = new JPanel(new BorderLayout(12, 12));
            root.add(listPanel, BorderLayout.WEST);
            root.add(rightPanel, BorderLayout.CENTER);
            add(root, BorderLayout.CENTER);

            newBtn.addActionListener(e -> createNew());
            openBtn.addActionListener(e -> openSelected());
            saveBtn.addActionListener(e -> saveCurrentTab());
            deleteBtn.addActionListener(e -> deleteSelectedNote());

            searchField.getDocument().addDocumentListener((SimpleDocumentListener) e -> refreshList(searchField.getText()));
            sortBy.addActionListener(e -> updateSortPreference());
            sortDirBtn.addActionListener(e -> toggleSortDirection());

            bindShortcuts();
            ThemeManager.addListener(theme -> applyThemeToOpenTabs());

            loadSortPreference();
            refreshList("");
        }

        private void createNew() {
            Models.Note note = new Models.Note("Untitled");
            noteManager.add(note);
            refreshList(searchField.getText());
            notesList.setSelectedValue(note, true);
            openNote(note);
        }

        private void openSelected() {
            Models.Note note = notesList.getSelectedValue();
            if (note == null) {
                return;
            }
            openNote(note);
        }

        private void openNote(Models.Note note) {
            EditorTab existing = openTabs.get(note.getId());
            if (existing != null) {
                tabbedPane.setSelectedComponent(existing);
                return;
            }
            EditorTab tab = new EditorTab(note);
            openTabs.put(note.getId(), tab);
            tabbedPane.addTab(tab.getDisplayTitle(), tab);
            int index = tabbedPane.indexOfComponent(tab);
            tabbedPane.setTabComponentAt(index, tab.createTabHeader(() -> closeTab(tab)));
            tabbedPane.setSelectedComponent(tab);
            ThemeManager.applyTheme(tab);
            tab.applyThemeStyles();
        }

            private void closeTab(EditorTab tab) {
                if (tab == null) {
                    return;
                }
                if (tab.isDirty()) {
                    int result = javax.swing.JOptionPane.showConfirmDialog(this,
                            "Save changes before closing?", "Unsaved Changes",
                            javax.swing.JOptionPane.YES_NO_CANCEL_OPTION);
                    if (result == javax.swing.JOptionPane.CANCEL_OPTION) {
                        return;
                    }
                    if (result == javax.swing.JOptionPane.YES_OPTION) {
                        tab.save(true);
                    }
                }
                tab.stopTimers();
                openTabs.remove(tab.getNote().getId());
                tabbedPane.remove(tab);
            }

        private void saveCurrentTab() {
            EditorTab tab = getCurrentTab();
            if (tab != null) {
                tab.save(true);
            }
        }

        private void deleteSelectedNote() {
            Models.Note note = notesList.getSelectedValue();
            if (note == null) {
                EditorTab tab = getCurrentTab();
                if (tab != null) {
                    note = tab.getNote();
                }
            }
            if (note == null) {
                return;
            }
            trashManager.moveNote(note);
            noteManager.delete(note);
            EditorTab open = openTabs.get(note.getId());
            if (open != null) {
                closeTab(open);
            }
            refreshList(searchField.getText());
            onTrashChange.run();
        }

        private void refreshList(String query) {
            String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            List<Models.Note> filtered = noteManager.getNotes().stream()
                    .filter(n -> q.isBlank() || n.getTitle().toLowerCase(Locale.ROOT).contains(q))
                    .sorted(getNoteComparator())
                    .toList();
            notesList.setListData(filtered.toArray(new Models.Note[0]));
            listEmptyLabel.setVisible(filtered.isEmpty());
        }

        public void refresh() {
            refreshList(searchField.getText());
        }

        public void openNoteFromDashboard(Models.Note note) {
            if (note == null) {
                return;
            }
            refreshList("");
            notesList.setSelectedValue(note, true);
            openNote(note);
        }

        private void loadSortPreference() {
            userSettings = settingsManager.loadUserSettings();
            String sortValue = userSettings.getNotesSortBy();
            sortBy.setSelectedItem(sortValue == null ? "Last Modified" : sortValue);
            sortDirBtn.setText(userSettings.isNotesSortAsc() ? "Asc" : "Desc");
        }

        private void updateSortPreference() {
            if (userSettings == null) {
                userSettings = settingsManager.loadUserSettings();
            }
            userSettings.setNotesSortBy((String) sortBy.getSelectedItem());
            userSettings.setNotesSortAsc("Asc".equals(sortDirBtn.getText()));
            settingsManager.saveUserSettings(userSettings);
            refreshList(searchField.getText());
        }

        private void toggleSortDirection() {
            sortDirBtn.setText("Asc".equals(sortDirBtn.getText()) ? "Desc" : "Asc");
            updateSortPreference();
        }

        private Comparator<Models.Note> getNoteComparator() {
            String sortKey = (String) sortBy.getSelectedItem();
            Comparator<Models.Note> comparator;
            if ("Date Created".equals(sortKey)) {
                comparator = Comparator.comparing(Models.Note::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            } else if ("Alphabetical".equals(sortKey)) {
                comparator = Comparator.comparing(Models.Note::getTitle, String.CASE_INSENSITIVE_ORDER);
            } else {
                comparator = Comparator.comparing(Models.Note::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            }
            if ("Desc".equals(sortDirBtn.getText())) {
                comparator = comparator.reversed();
            }
            return comparator;
        }

        private void bindShortcuts() {
            tabbedPane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK), "closeTab");
            tabbedPane.getActionMap().put("closeTab", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    EditorTab tab = getCurrentTab();
                    if (tab != null) {
                        closeTab(tab);
                    }
                }
            });

            tabbedPane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK), "nextTab");
            tabbedPane.getActionMap().put("nextTab", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int count = tabbedPane.getTabCount();
                    if (count > 1) {
                        int next = (tabbedPane.getSelectedIndex() + 1) % count;
                        tabbedPane.setSelectedIndex(next);
                    }
                }
            });

            tabbedPane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "prevTab");
            tabbedPane.getActionMap().put("prevTab", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int count = tabbedPane.getTabCount();
                    if (count > 1) {
                        int prev = tabbedPane.getSelectedIndex() - 1;
                        if (prev < 0) {
                            prev = count - 1;
                        }
                        tabbedPane.setSelectedIndex(prev);
                    }
                }
            });
        }

        private EditorTab getCurrentTab() {
            java.awt.Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof EditorTab tab) {
                return tab;
            }
            return null;
        }

        private void applyThemeToOpenTabs() {
            for (EditorTab tab : openTabs.values()) {
                tab.applyThemeStyles();
            }
        }

        private class EditorTab extends JPanel {
            private final Models.Note note;
            private final JTextField titleField = new JTextField();
            private final JTextPane contentArea = new JTextPane();
            private final JLabel statsLabel = new JLabel("0 words • 0 characters • ~0 min read");
            private boolean dirty;
            private boolean suppressDirty;
            private Timer statsTimer;
            private Timer autoSaveTimer;
            private JLabel titleLabel;
            private final RTFEditorKit rtfKit = new RTFEditorKit();
            private Exception lastRtfExportError;
            private boolean rtfErrorReported;

            EditorTab(Models.Note note) {
                this.note = note;
                setLayout(new BorderLayout(8, 8));
                setBorder(BorderFactory.createTitledBorder("Editor"));
                contentArea.setEditorKit(rtfKit);
                contentArea.setDocument(rtfKit.createDefaultDocument());
                titleField.setText(note.getTitle());
                loadContent(note.getContent());
                applyThemeStyles();

                JPanel top = new JPanel(new BorderLayout(6, 6));
                JPanel formatBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                JButton boldBtn = new JButton("B");
                JButton italicBtn = new JButton("I");
                JButton underlineBtn = new JButton("U");
                JButton bulletBtn = new JButton("•");
                boldBtn.setFont(UIStyle.FONT_BOLD);
                italicBtn.setFont(UIStyle.FONT_MEDIUM);
                underlineBtn.setFont(UIStyle.FONT_MEDIUM);
                bulletBtn.setFont(UIStyle.FONT_MEDIUM);
                boldBtn.setToolTipText("Bold (Ctrl+B)");
                italicBtn.setToolTipText("Italic (Ctrl+I)");
                underlineBtn.setToolTipText("Underline (Ctrl+U)");
                bulletBtn.setToolTipText("Insert bullets");

                boldBtn.addActionListener(new StyledEditorKit.BoldAction());
                italicBtn.addActionListener(new StyledEditorKit.ItalicAction());
                underlineBtn.addActionListener(new StyledEditorKit.UnderlineAction());
                bulletBtn.addActionListener(e -> insertBullet());

                formatBar.add(boldBtn);
                formatBar.add(italicBtn);
                formatBar.add(underlineBtn);
                formatBar.add(bulletBtn);

                top.add(titleField, BorderLayout.NORTH);
                top.add(formatBar, BorderLayout.SOUTH);

                add(top, BorderLayout.NORTH);
                add(new JScrollPane(contentArea), BorderLayout.CENTER);

                JPanel footer = new JPanel(new BorderLayout(6, 6));
                statsLabel.setFont(UIStyle.FONT_REGULAR);
                footer.add(statsLabel, BorderLayout.WEST);
                add(footer, BorderLayout.SOUTH);

                statsTimer = new Timer(120, e -> updateStats());
                statsTimer.setRepeats(false);
                SimpleDocumentListener titleListener = e -> {
                    if (suppressDirty) {
                        return;
                    }
                    markDirty(true);
                };
                SimpleDocumentListener contentListener = e -> {
                    if (suppressDirty) {
                        return;
                    }
                    markDirty(true);
                    scheduleStatsUpdate();
                };
                titleField.getDocument().addDocumentListener(titleListener);
                contentArea.getDocument().addDocumentListener(contentListener);
                scheduleStatsUpdate();

                bindFormatShortcuts();

                autoSaveTimer = new Timer(2000, e -> {
                    if (dirty) {
                        save(false);
                    }
                });
                autoSaveTimer.start();
            }

            Models.Note getNote() {
                return note;
            }

            boolean isDirty() {
                return dirty;
            }

            void save(boolean showErrors) {
                String title = titleField.getText().trim();
                note.setTitle(title.isBlank() ? "Untitled" : title);
                String rtf = exportRtf();
                if (rtf == null) {
                    if (!rtfErrorReported) {
                        System.err.println("Failed to export formatted text for note: " + note.getTitle());
                        if (lastRtfExportError != null) {
                            lastRtfExportError.printStackTrace();
                        }
                        if (showErrors) {
                            javax.swing.JOptionPane.showMessageDialog(this,
                                    "Formatted save failed. Saved as plain text.");
                        }
                        rtfErrorReported = true;
                    }
                    note.setContent(contentArea.getText());
                } else {
                    rtfErrorReported = false;
                    note.setContent(rtf);
                }
                noteManager.save();
                markDirty(false);
                refreshList(searchField.getText());
                notesList.repaint();
            }

            void markDirty(boolean dirty) {
                this.dirty = dirty;
                updateTabTitle();
            }

            String getDisplayTitle() {
                String title = titleField.getText().trim();
                if (title.isBlank()) {
                    title = "Untitled";
                }
                return dirty ? title + " *" : title;
            }

            java.awt.Component createTabHeader(Runnable onClose) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                panel.setOpaque(false);
                titleLabel = new JLabel(getDisplayTitle());
                JButton closeBtn = new JButton("x");
                closeBtn.setMargin(new java.awt.Insets(0, 6, 0, 6));
                closeBtn.setFocusPainted(false);
                closeBtn.setToolTipText("Close tab");
                closeBtn.addActionListener(e -> onClose.run());
                panel.add(titleLabel);
                panel.add(closeBtn);
                return panel;
            }

            void updateTabTitle() {
                if (titleLabel != null) {
                    titleLabel.setText(getDisplayTitle());
                }
                int index = tabbedPane.indexOfComponent(this);
                if (index >= 0) {
                    tabbedPane.setTitleAt(index, getDisplayTitle());
                }
            }

            void stopTimers() {
                if (statsTimer != null) {
                    statsTimer.stop();
                }
                if (autoSaveTimer != null) {
                    autoSaveTimer.stop();
                }
            }

            void applyThemeStyles() {
                ThemeManager.Theme theme = ThemeManager.getTheme();
                suppressDirty = true;
                try {
                    StyledDocument doc = contentArea.getStyledDocument();
                    SimpleAttributeSet attrs = new SimpleAttributeSet();
                    StyleConstants.setForeground(attrs, theme.getText());
                    doc.setCharacterAttributes(0, doc.getLength(), attrs, false);
                    contentArea.setCharacterAttributes(attrs, false);
                } finally {
                    suppressDirty = false;
                }
            }

            private void scheduleStatsUpdate() {
                if (statsTimer != null) {
                    statsTimer.restart();
                }
            }

            private void updateStats() {
                String text;
                try {
                    StyledDocument doc = contentArea.getStyledDocument();
                    text = doc.getText(0, doc.getLength());
                } catch (BadLocationException e) {
                    text = contentArea.getText();
                }
                if (text == null) {
                    text = "";
                }
                int chars = text.length();
                int words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
                int minutes = words == 0 ? 0 : (int) Math.ceil(words / 200.0);
                statsLabel.setText(words + " words • " + chars + " characters • ~" + minutes + " min read");
            }

            private void bindFormatShortcuts() {
                contentArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK), "bold");
                contentArea.getActionMap().put("bold", new StyledEditorKit.BoldAction());
                contentArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK), "italic");
                contentArea.getActionMap().put("italic", new StyledEditorKit.ItalicAction());
                contentArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_U, InputEvent.CTRL_DOWN_MASK), "underline");
                contentArea.getActionMap().put("underline", new StyledEditorKit.UnderlineAction());
            }

            private void insertBullet() {
                try {
                    StyledDocument doc = contentArea.getStyledDocument();
                    int start = contentArea.getSelectionStart();
                    int end = contentArea.getSelectionEnd();
                    Element root = doc.getDefaultRootElement();
                    int startLine = root.getElementIndex(start);
                    int endLine = root.getElementIndex(end);
                    for (int i = endLine; i >= startLine; i--) {
                        int lineStart = root.getElement(i).getStartOffset();
                        doc.insertString(lineStart, "• ", null);
                    }
                } catch (BadLocationException e) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Could not insert bullets.");
                }
            }

            private void loadContent(String content) {
                if (content == null || content.isBlank()) {
                    contentArea.setText("");
                    return;
                }
                if (content.trim().startsWith("{\\rtf")) {
                    StyledDocument doc = contentArea.getStyledDocument();
                    try {
                        doc.remove(0, doc.getLength());
                        rtfKit.read(new StringReader(content), doc, 0);
                    } catch (IOException | BadLocationException e) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Could not load formatted text.");
                        contentArea.setText("");
                    }
                } else {
                    contentArea.setText(content);
                }
            }

            private String exportRtf() {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                StyledDocument doc = contentArea.getStyledDocument();
                if (doc instanceof AbstractDocument abstractDoc) {
                    abstractDoc.readLock();
                    try {
                        rtfKit.write(output, doc, 0, doc.getLength());
                    } catch (IOException | BadLocationException e) {
                        lastRtfExportError = e;
                        return null;
                    } finally {
                        abstractDoc.readUnlock();
                    }
                } else {
                    try {
                        rtfKit.write(output, doc, 0, doc.getLength());
                    } catch (IOException | BadLocationException e) {
                        lastRtfExportError = e;
                        return null;
                    }
                }
                lastRtfExportError = null;
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        }
    }

    public static class CalendarPanel extends JPanel {
        private final Services.TaskManager taskManager;
        private YearMonth currentMonth = YearMonth.now();
        private final JLabel monthLabel = new JLabel();
        private final JPanel grid = new JPanel(new GridLayout(6, 7, 4, 4));
        private final JList<String> tasksList = new JList<>();
        private LocalDate selectedDate = LocalDate.now();

        public CalendarPanel(Services.TaskManager taskManager) {
            this.taskManager = taskManager;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel header = new JPanel(new BorderLayout());
            JButton prev = new JButton("<");
            JButton next = new JButton(">");
            monthLabel.setFont(UIStyle.FONT_BOLD);
            monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
            header.add(prev, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(next, BorderLayout.EAST);

            JPanel weekdays = new JPanel(new GridLayout(1, 7, 4, 4));
            for (java.time.DayOfWeek day : java.time.DayOfWeek.values()) {
                JLabel label = new JLabel(day.name().substring(0, 3), JLabel.CENTER);
                label.setFont(UIStyle.FONT_BOLD);
                weekdays.add(label);
            }

            JPanel center = new JPanel(new BorderLayout(6, 6));
            center.add(weekdays, BorderLayout.NORTH);
            center.add(grid, BorderLayout.CENTER);

            add(header, BorderLayout.NORTH);
            add(center, BorderLayout.CENTER);
            add(new JScrollPane(tasksList), BorderLayout.SOUTH);

            prev.addActionListener(e -> {
                currentMonth = currentMonth.minusMonths(1);
                refreshCalendar();
            });
            next.addActionListener(e -> {
                currentMonth = currentMonth.plusMonths(1);
                refreshCalendar();
            });

            refreshCalendar();
            refreshTasks();
        }

        private void refreshCalendar() {
            grid.removeAll();
            monthLabel.setText(currentMonth.getMonth().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH)
                    + " " + currentMonth.getYear());

            LocalDate first = currentMonth.atDay(1);
            int start = first.getDayOfWeek().getValue();
            int daysInMonth = currentMonth.lengthOfMonth();

            for (int i = 1; i < start; i++) {
                grid.add(new JLabel(""));
            }
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate date = currentMonth.atDay(day);
                JButton btn = new JButton(String.valueOf(day));
                btn.setName(date.equals(selectedDate) ? "calendarDaySelected" : "calendarDay");
                btn.setOpaque(true);
                btn.setFocusPainted(false);
                btn.setBackground(ThemeManager.getTheme().getCard());
                btn.setForeground(ThemeManager.getTheme().getText());
                if (!taskManager.tasksForDate(date).isEmpty()) {
                    btn.setFont(UIStyle.FONT_BOLD);
                }
                if (date.equals(selectedDate)) {
                    btn.setBackground(ThemeManager.getTheme().getPrimary());
                    btn.setForeground(Color.WHITE);
                }
                btn.addActionListener(e -> {
                    selectedDate = date;
                    refreshCalendar();
                    refreshTasks();
                });
                grid.add(btn);
            }
            while (grid.getComponentCount() < 42) {
                grid.add(new JLabel(""));
            }
            revalidate();
            repaint();
        }

        private void refreshTasks() {
            List<Models.Task> tasks = taskManager.tasksForDate(selectedDate);
            String[] titles = tasks.stream()
                    .map(t -> t.getTitle() + " (" + DateFormatUtil.format(t.getDueDate()) + ")")
                    .toArray(String[]::new);
            tasksList.setListData(titles);
        }
    }

    public static class PomodoroPanel extends JPanel {
        private final Services.PomodoroManager pomodoroManager;
        private final JLabel timerLabel = new JLabel("25:00", JLabel.CENTER);
        private final JLabel sessionsLabel = new JLabel();
        private final JSpinner focusSpinner = new JSpinner(new SpinnerNumberModel(25, 1, 180, 1));
        private final JSpinner breakSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 60, 1));

        private int focusSeconds = 25 * 60;
        private int breakSeconds = 5 * 60;
        private int remaining = focusSeconds;
        private boolean focusMode = true;
        private boolean running = false;
        private final Timer timer;

        public PomodoroPanel(Services.PomodoroManager pomodoroManager) {
            this.pomodoroManager = pomodoroManager;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            timerLabel.setFont(UIStyle.FONT_TITLE);
            sessionsLabel.setText("Sessions Today: " + pomodoroManager.getTodayCount());

            JPanel settingsRow = new JPanel(new GridLayout(1, 5, 10, 10));
            settingsRow.add(new JLabel("Focus (min)"));
            settingsRow.add(focusSpinner);
            settingsRow.add(new JLabel("Break (min)"));
            settingsRow.add(breakSpinner);
            JButton applyBtn = new JButton("Apply");
            settingsRow.add(applyBtn);

            JPanel header = new JPanel(new BorderLayout(8, 8));
            header.add(settingsRow, BorderLayout.NORTH);
            header.add(sessionsLabel, BorderLayout.SOUTH);

            JPanel controls = new JPanel(new GridLayout(1, 3, 10, 10));
            JButton startBtn = new JButton("Start");
            JButton pauseBtn = new JButton("Pause");
            JButton resetBtn = new JButton("Reset");
            controls.add(startBtn);
            controls.add(pauseBtn);
            controls.add(resetBtn);

            add(header, BorderLayout.NORTH);
            add(timerLabel, BorderLayout.CENTER);
            add(controls, BorderLayout.SOUTH);

            timer = new Timer(1000, e -> tick());

            startBtn.addActionListener(e -> start());
            pauseBtn.addActionListener(e -> pause());
            resetBtn.addActionListener(e -> reset());
            applyBtn.addActionListener(e -> applySettings());
        }

        private void applySettings() {
            int focusMinutes = (int) focusSpinner.getValue();
            int breakMinutes = (int) breakSpinner.getValue();
            focusSeconds = focusMinutes * 60;
            breakSeconds = breakMinutes * 60;
            reset();
        }

        private void start() {
            if (!running) {
                running = true;
                timer.start();
            }
        }

        private void pause() {
            running = false;
            timer.stop();
        }

        private void reset() {
            pause();
            focusMode = true;
            remaining = focusSeconds;
            updateLabel();
        }

        private void tick() {
            if (remaining > 0) {
                remaining--;
                updateLabel();
                return;
            }
            if (focusMode) {
                pomodoroManager.incrementFocus();
                sessionsLabel.setText("Sessions Today: " + pomodoroManager.getTodayCount());
            }
            focusMode = !focusMode;
            remaining = focusMode ? focusSeconds : breakSeconds;
            updateLabel();
        }

        private void updateLabel() {
            int minutes = remaining / 60;
            int seconds = remaining % 60;
            timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
        }
    }

    public static class TrashPanel extends JPanel {
        private final Services.TrashManager trashManager;
        private final Services.TaskManager taskManager;
        private final Services.NoteManager noteManager;
        private final Runnable onTrashChange;

        private final TrashTableModel tableModel = new TrashTableModel();
        private final JTable table = new JTable(tableModel);
        private final JLabel emptyLabel = new JLabel("Trash is empty.");
        private final JPanel centerPanel = new JPanel(new CardLayout());
        private final String CARD_TABLE = "table";
        private final String CARD_EMPTY = "empty";

        public TrashPanel(Services.TrashManager trashManager, Services.TaskManager taskManager, Services.NoteManager noteManager,
                          Runnable onTrashChange) {
            this.trashManager = trashManager;
            this.taskManager = taskManager;
            this.noteManager = noteManager;
            this.onTrashChange = onTrashChange;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Trash");
            title.setFont(UIStyle.FONT_TITLE);

            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.getColumnModel().getColumn(0).setMaxWidth(100);

            JPanel actions = new JPanel(new GridLayout(1, 2, 10, 10));
            JButton restoreBtn = new JButton("Restore");
            JButton deleteBtn = new JButton("Delete Permanently");
            restoreBtn.setToolTipText("Restore selected item");
            deleteBtn.setToolTipText("Delete selected item forever");
            actions.add(restoreBtn);
            actions.add(deleteBtn);

            emptyLabel.setFont(UIStyle.FONT_MEDIUM);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);

            centerPanel.add(new JScrollPane(table), CARD_TABLE);
            centerPanel.add(emptyLabel, CARD_EMPTY);

            add(title, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);
            add(actions, BorderLayout.SOUTH);

            restoreBtn.addActionListener(e -> restoreSelected());
            deleteBtn.addActionListener(e -> deleteSelected());

            refresh();
        }

        public void refresh() {
            tableModel.setItems(trashManager.getItems());
            CardLayout layout = (CardLayout) centerPanel.getLayout();
            if (trashManager.getItems().isEmpty()) {
                layout.show(centerPanel, CARD_EMPTY);
            } else {
                layout.show(centerPanel, CARD_TABLE);
            }
        }

        private void restoreSelected() {
            Models.TrashItem item = getSelectedItem();
            if (item == null) {
                return;
            }
            trashManager.restore(item, taskManager, noteManager);
            refresh();
            onTrashChange.run();
        }

        private void deleteSelected() {
            Models.TrashItem item = getSelectedItem();
            if (item == null) {
                return;
            }
            int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Delete permanently? This cannot be undone.", "Confirm Delete",
                    javax.swing.JOptionPane.YES_NO_OPTION);
            if (confirm != javax.swing.JOptionPane.YES_OPTION) {
                return;
            }
            trashManager.deletePermanently(item);
            refresh();
            onTrashChange.run();
        }

        private Models.TrashItem getSelectedItem() {
            int row = table.getSelectedRow();
            if (row < 0) {
                return null;
            }
            return tableModel.getItemAt(row);
        }

        private static class TrashTableModel extends AbstractTableModel {
            private final String[] columns = {"Type", "Title", "Deleted At"};
            private List<Models.TrashItem> data = new ArrayList<>();

            void setItems(List<Models.TrashItem> items) {
                data = new ArrayList<>(items);
                fireTableDataChanged();
            }

            Models.TrashItem getItemAt(int row) {
                return data.get(row);
            }

            @Override
            public int getRowCount() {
                return data.size();
            }

            @Override
            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return columns[column];
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                Models.TrashItem item = data.get(rowIndex);
                if (columnIndex == 0) {
                    return item.getType().name();
                }
                if (columnIndex == 1) {
                    return item.getTitle();
                }
                return DateFormatUtil.format(item.getDeletedAt());
            }
        }
    }

    public static class SettingsPanel extends JPanel {
        private final Services.SettingsManager settingsManager;
        private final Runnable onThemeChange;
        private final Runnable onLogout;
        private final JComboBox<String> themeBox = new JComboBox<>();

        public SettingsPanel(Services.SettingsManager settingsManager, Runnable onThemeChange, Runnable onLogout) {
            this.settingsManager = settingsManager;
            this.onThemeChange = onThemeChange;
            this.onLogout = onLogout;
            setLayout(new BorderLayout(12, 12));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Settings");
            title.setFont(UIStyle.FONT_TITLE);

            JPanel content = new JPanel();
            content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));

            JPanel themeRow = new JPanel(new BorderLayout(8, 8));
            themeRow.setName("card");
            themeRow.setBorder(new EmptyBorder(12, 12, 12, 12));
            JLabel themeLabel = new JLabel("Theme");
            themeLabel.setFont(UIStyle.FONT_MEDIUM);
            for (ThemeManager.ThemePreset theme : ThemeManager.getThemes()) {
                themeBox.addItem(theme.getDisplayName());
            }
            themeRow.add(themeLabel, BorderLayout.WEST);
            themeRow.add(themeBox, BorderLayout.EAST);
            themeRow.setMaximumSize(new Dimension(400, 50));

            JPanel actions = new JPanel(new GridLayout(1, 2, 12, 12));
            actions.setMaximumSize(new Dimension(400, 45));
            JButton saveBtn = new JButton("Save Settings");
            JButton logoutBtn = new JButton("Logout");
            actions.add(saveBtn);
            actions.add(logoutBtn);

            content.add(themeRow);
            content.add(javax.swing.Box.createVerticalStrut(12));
            content.add(actions);

            add(title, BorderLayout.NORTH);
            add(content, BorderLayout.CENTER);

            loadSettings();

            saveBtn.addActionListener(e -> saveSettings());
            logoutBtn.addActionListener(e -> onLogout.run());
        }

        private void loadSettings() {
            Models.UserSettings settings = settingsManager.loadUserSettings();
            themeBox.setSelectedItem(settings.getTheme());
        }

        private void saveSettings() {
            String theme = (String) themeBox.getSelectedItem();
            Models.UserSettings settings = settingsManager.loadUserSettings();
            settings.setTheme(theme);
            settingsManager.saveUserSettings(settings);
            ThemeManager.setTheme(ThemeManager.findThemeByName(theme));
            onThemeChange.run();
        }
    }
}
