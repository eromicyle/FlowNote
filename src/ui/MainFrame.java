package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import model.Models;
import service.Services;
import ui.panels.AppPanels;
import util.ThemeManager;
import util.UIStyle;

public class MainFrame extends JFrame {
    private final Models.User user;
    private final Services.TaskManager taskManager;
    private final Services.NoteManager noteManager;
    private final Services.StatsManager statsManager;
    private final Services.PomodoroManager pomodoroManager;
    private final Services.TrashManager trashManager;
    private final Services.SettingsManager settingsManager;

    private AppPanels.DashboardPanel dashboardPanel;
    private AppPanels.TasksPanel tasksPanel;
    private AppPanels.NotesPanel notesPanel;
    private AppPanels.AnalyticsPanel analyticsPanel;
    private AppPanels.KanbanPanel kanbanPanel;
    private AppPanels.TrashPanel trashPanel;
    private JButton trashBtn;
    private JButton analyticsBtn;
    private JButton kanbanBtn;
    private JPanel content;
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String activeNav = "Dashboard";

    public MainFrame(Models.User user) {
        this.user = user;
        this.taskManager = new Services.TaskManager(user.getUsername());
        this.noteManager = new Services.NoteManager(user.getUsername());
        this.statsManager = new Services.StatsManager(user.getUsername());
        this.pomodoroManager = new Services.PomodoroManager(user.getUsername());
        this.trashManager = new Services.TrashManager(user.getUsername());
        this.settingsManager = new Services.SettingsManager(user.getUsername());

        initTheme();
        initUI();
    }

    private void initTheme() {
        Models.UserSettings settings = settingsManager.loadUserSettings();
        ThemeManager.setTheme(ThemeManager.findThemeByName(settings.getTheme()));
    }

    private void initUI() {
        setTitle("FlowNote");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setName("sidebar");
        sidebar.setLayout(new javax.swing.BoxLayout(sidebar, javax.swing.BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel brand = new JLabel("FlowNote");
        brand.setFont(UIStyle.FONT_TITLE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(javax.swing.Box.createVerticalStrut(18));

        JButton dashboardBtn = createSidebarButton("Dashboard");
        JButton tasksBtn = createSidebarButton("Tasks");
        JButton notesBtn = createSidebarButton("Notes");
        JButton calendarBtn = createSidebarButton("Calendar");
        JButton timerBtn = createSidebarButton("Timer");
        analyticsBtn = createSidebarButton("Analytics");
        kanbanBtn = createSidebarButton("Kanban");
        JButton settingsBtn = createSidebarButton("Settings");
        trashBtn = createSidebarButton("Trash");

        registerNavButton("Dashboard", dashboardBtn);
        registerNavButton("Tasks", tasksBtn);
        registerNavButton("Notes", notesBtn);
        registerNavButton("Calendar", calendarBtn);
        registerNavButton("Timer", timerBtn);
        registerNavButton("Kanban", kanbanBtn);
        registerNavButton("Analytics", analyticsBtn);
        registerNavButton("Trash", trashBtn);
        registerNavButton("Settings", settingsBtn);

        sidebar.add(dashboardBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(tasksBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(notesBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(calendarBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(timerBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(kanbanBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(analyticsBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(trashBtn);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(settingsBtn);

        content = new JPanel(new CardLayout());
        dashboardPanel = new AppPanels.DashboardPanel(taskManager, noteManager, statsManager,
                this::openTaskFromDashboard, this::openNoteFromDashboard);
        tasksPanel = new AppPanels.TasksPanel(taskManager, trashManager, settingsManager,
                this::refreshDashboard, this::refreshTrash);
        notesPanel = new AppPanels.NotesPanel(noteManager, trashManager, settingsManager,
                this::refreshTrash);
        AppPanels.CalendarPanel calendarPanel = new AppPanels.CalendarPanel(taskManager);
        AppPanels.PomodoroPanel pomodoroPanel = new AppPanels.PomodoroPanel(pomodoroManager);
        kanbanPanel = new AppPanels.KanbanPanel(taskManager, this::refreshDashboard);
        analyticsPanel = new AppPanels.AnalyticsPanel(taskManager, noteManager, statsManager);
        trashPanel = new AppPanels.TrashPanel(trashManager, taskManager, noteManager, this::refreshTrash);
        AppPanels.SettingsPanel settingsPanel = new AppPanels.SettingsPanel(settingsManager, this::applyThemeToAll, this::logout);

        content.add(dashboardPanel, "Dashboard");
        content.add(tasksPanel, "Tasks");
        content.add(notesPanel, "Notes");
        content.add(calendarPanel, "Calendar");
        content.add(pomodoroPanel, "Timer");
        content.add(kanbanPanel, "Kanban");
        content.add(analyticsPanel, "Analytics");
        content.add(trashPanel, "Trash");
        content.add(settingsPanel, "Settings");

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        dashboardBtn.addActionListener(e -> switchCard("Dashboard"));
        tasksBtn.addActionListener(e -> switchCard("Tasks"));
        notesBtn.addActionListener(e -> switchCard("Notes"));
        calendarBtn.addActionListener(e -> switchCard("Calendar"));
        timerBtn.addActionListener(e -> switchCard("Timer"));
        kanbanBtn.addActionListener(e -> switchCard("Kanban"));
        analyticsBtn.addActionListener(e -> switchCard("Analytics"));
        trashBtn.addActionListener(e -> switchCard("Trash"));
        settingsBtn.addActionListener(e -> switchCard("Settings"));

        ThemeManager.applyTheme(this);
        ThemeManager.addListener(theme -> applyThemeToAll());
        setActiveNav("Dashboard");
        refreshTrash();
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setName("navButton");
        button.setFont(UIStyle.FONT_BOLD);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        return button;
    }

    private void registerNavButton(String key, JButton button) {
        navButtons.put(key, button);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!key.equals(activeNav)) {
                    button.setBackground(ThemeManager.getTheme().getAccent());
                    button.setForeground(Color.WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!key.equals(activeNav)) {
                    applyNavStyle(key, button);
                }
            }
        });
        applyNavStyle(key, button);
    }

    private void switchCard(String name) {
        CardLayout layout = (CardLayout) content.getLayout();
        layout.show(content, name);
        setActiveNav(name);
        if ("Dashboard".equals(name)) {
            refreshDashboard();
        } else if ("Tasks".equals(name)) {
            if (tasksPanel != null) {
                tasksPanel.refresh();
            }
        } else if ("Notes".equals(name)) {
            if (notesPanel != null) {
                notesPanel.refresh();
            }
        } else if ("Kanban".equals(name)) {
            refreshKanban();
        } else if ("Analytics".equals(name)) {
            refreshAnalytics();
        }
    }

    private void refreshDashboard() {
        dashboardPanel.refresh();
    }

    private void openTaskFromDashboard(Models.Task task) {
        switchCard("Tasks");
        if (tasksPanel != null) {
            tasksPanel.selectTask(task);
        }
    }

    private void openNoteFromDashboard(Models.Note note) {
        switchCard("Notes");
        if (notesPanel != null) {
            notesPanel.openNoteFromDashboard(note);
        }
    }

    private void refreshKanban() {
        if (kanbanPanel != null) {
            kanbanPanel.refresh();
        }
    }

    private void refreshAnalytics() {
        if (analyticsPanel != null) {
            analyticsPanel.refresh();
        }
    }

    private void applyThemeToAll() {
        ThemeManager.applyTheme(this);
        updateNavStyles();
        refreshDashboard();
        refreshAnalytics();
        repaint();
    }

    private void refreshTrash() {
        if (trashPanel != null) {
            trashPanel.refresh();
        }
        if (tasksPanel != null) {
            tasksPanel.refresh();
        }
        if (notesPanel != null) {
            notesPanel.refresh();
        }
        if (dashboardPanel != null) {
            dashboardPanel.refresh();
        }
        refreshKanban();
        refreshAnalytics();
        if (trashBtn != null) {
            int count = trashManager.getCount();
            trashBtn.setText(count == 0 ? "Trash" : "Trash (" + count + ")");
        }
        updateNavStyles();
    }

    private void setActiveNav(String name) {
        activeNav = name;
        updateNavStyles();
    }

    private void updateNavStyles() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            applyNavStyle(entry.getKey(), entry.getValue());
        }
    }

    private void applyNavStyle(String key, JButton button) {
        if (key.equals(activeNav)) {
            button.setBackground(ThemeManager.getTheme().getPrimary());
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(ThemeManager.getTheme().getCard());
            button.setForeground(ThemeManager.getTheme().getText());
        }
    }

    private void logout() {
        dispose();
        javax.swing.SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
