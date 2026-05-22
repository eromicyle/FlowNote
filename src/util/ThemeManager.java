package util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ThemeManager {
    public interface Theme {
        String getDisplayName();
        Color getBackground();
        Color getCard();
        Color getText();
        Color getMuted();
        Color getPrimary();
        Color getAccent();
    }

    public interface ThemeListener {
        void onThemeChanged(Theme theme);
    }

    public enum ThemePreset implements Theme {
        LAVENDER_MINT("Lavender Mint", "#EBE7F2", "#F3EFF8", "#2E1F3D", "#6F5A7A", "#A3D9C9", "#F6C5C8"),
        WARM_CREAM("Warm Cream", "#FDF5E6", "#FFF9F0", "#2A2421", "#6C5F57", "#C96A4C", "#5B6E4E"),
        ACADEMIC_MODERN("Academic Modern", "#F8F9FA", "#FFFFFF", "#333333", "#667085", "#2563EB", "#15803D"),
        DEEP_CHARCOAL("Deep Charcoal", "#121212", "#2C2C2C", "#E0E0E0", "#9E9E9E", "#FFD700", "#FF6B6B"),
        NORD_FOREST("Nord Forest", "#1B2224", "#242E30", "#E5E9F0", "#9AA3A8", "#A3BE8C", "#81A1C1"),
        MIDNIGHT_CYBER("Midnight Cyber", "#0D0E15", "#161925", "#F0F2F5", "#A9B1BB", "#A366FF", "#00F5D4"),
        WARM_ESPRESSO("Warm Espresso", "#1C1A17", "#26231E", "#E6DFD5", "#B8AFA3", "#E0A96D", "#D47A5C");

        private final String displayName;
        private final Color background;
        private final Color card;
        private final Color text;
        private final Color muted;
        private final Color primary;
        private final Color accent;

        ThemePreset(String displayName, String background, String card, String text, String muted, String primary, String accent) {
            this.displayName = displayName;
            this.background = hex(background);
            this.card = hex(card);
            this.text = hex(text);
            this.muted = hex(muted);
            this.primary = hex(primary);
            this.accent = hex(accent);
        }

        @Override
        public String getDisplayName() {
            return displayName;
        }

        @Override
        public Color getBackground() {
            return background;
        }

        @Override
        public Color getCard() {
            return card;
        }

        @Override
        public Color getText() {
            return text;
        }

        @Override
        public Color getMuted() {
            return muted;
        }

        @Override
        public Color getPrimary() {
            return primary;
        }

        @Override
        public Color getAccent() {
            return accent;
        }
    }

    private static final ThemeManager INSTANCE = new ThemeManager();

    private Theme currentTheme = ThemePreset.ACADEMIC_MODERN;
    private final List<ThemeListener> listeners = new ArrayList<>();

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    public static void setTheme(Theme theme) {
        INSTANCE.setThemeInternal(theme);
    }

    public static Theme getTheme() {
        return INSTANCE.currentTheme;
    }

    public static List<ThemePreset> getThemes() {
        return Arrays.asList(ThemePreset.values());
    }

    public static ThemePreset findThemeByName(String name) {
        if (name == null || name.isBlank()) {
            return ThemePreset.ACADEMIC_MODERN;
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (ThemePreset theme : ThemePreset.values()) {
            if (theme.getDisplayName().toLowerCase(Locale.ROOT).equals(normalized)
                    || theme.name().toLowerCase(Locale.ROOT).equals(normalized.replace(" ", "_"))) {
                return theme;
            }
        }
        return ThemePreset.ACADEMIC_MODERN;
    }

    public static void addListener(ThemeListener listener) {
        if (listener != null) {
            INSTANCE.listeners.add(listener);
        }
    }

    public static void removeListener(ThemeListener listener) {
        INSTANCE.listeners.remove(listener);
    }

    private void setThemeInternal(Theme theme) {
        Theme resolved = theme == null ? ThemePreset.ACADEMIC_MODERN : theme;
        if (resolved == currentTheme) {
            return;
        }
        currentTheme = resolved;
        notifyListeners();
    }

    private void notifyListeners() {
        for (ThemeListener listener : List.copyOf(listeners)) {
            listener.onThemeChanged(currentTheme);
        }
    }

    public static void applyTheme(Component component) {
        if (component == null) {
            return;
        }
        applyTo(component, INSTANCE.currentTheme);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyTheme(child);
            }
        }
    }

    private static void applyTo(Component component, Theme theme) {
        component.setFont(UIStyle.FONT_REGULAR);
        component.setForeground(theme.getText());
        if (component instanceof javax.swing.JButton button) {
            String name = button.getName();
            if ("navButton".equals(name)) {
                button.setBackground(theme.getCard());
                button.setForeground(theme.getText());
            } else if ("calendarDay".equals(name)) {
                button.setBackground(theme.getCard());
                button.setForeground(theme.getText());
            } else if ("calendarDaySelected".equals(name)) {
                button.setBackground(theme.getPrimary());
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(theme.getPrimary());
                button.setForeground(Color.WHITE);
            }
        } else if (component instanceof javax.swing.JLabel label) {
            label.setForeground(theme.getText());
        } else if (component instanceof javax.swing.JPanel panel) {
            if ("card".equals(panel.getName())) {
                panel.setBackground(theme.getCard());
            } else if ("sidebar".equals(panel.getName())) {
                panel.setBackground(theme.getCard());
            } else {
                panel.setBackground(theme.getBackground());
            }
        } else if (component instanceof javax.swing.JScrollPane scrollPane) {
            scrollPane.setBackground(theme.getCard());
            if (scrollPane.getViewport() != null) {
                scrollPane.getViewport().setBackground(theme.getCard());
            }
        } else if (component instanceof javax.swing.JTabbedPane tabs) {
            tabs.setBackground(theme.getBackground());
            tabs.setForeground(theme.getText());
            for (int i = 0; i < tabs.getTabCount(); i++) {
                tabs.setBackgroundAt(i, theme.getCard());
                tabs.setForegroundAt(i, theme.getText());
            }
        } else if (component instanceof javax.swing.JCheckBox checkBox) {
            checkBox.setOpaque(true);
            checkBox.setBackground(theme.getBackground());
            checkBox.setForeground(theme.getText());
        } else if (component instanceof javax.swing.JRadioButton radioButton) {
            radioButton.setOpaque(true);
            radioButton.setBackground(theme.getBackground());
            radioButton.setForeground(theme.getText());
        } else if (component instanceof javax.swing.JSpinner spinner) {
            spinner.setBackground(theme.getCard());
            spinner.setForeground(theme.getText());
        } else if (component instanceof javax.swing.JTextField
                || component instanceof javax.swing.JTextArea
                || component instanceof javax.swing.JTextPane
                || component instanceof javax.swing.JPasswordField
                || component instanceof javax.swing.JComboBox
                || component instanceof javax.swing.JList
                || component instanceof javax.swing.JTable) {
            component.setBackground(theme.getCard());
            component.setForeground(theme.getText());
            if (component instanceof javax.swing.JTextArea textArea) {
                textArea.setCaretColor(theme.getText());
            }
            if (component instanceof javax.swing.JTextPane textPane) {
                textPane.setCaretColor(theme.getText());
                textPane.setSelectionColor(theme.getPrimary());
                textPane.setSelectedTextColor(Color.WHITE);
            }
            if (component instanceof javax.swing.JList<?> list) {
                list.setSelectionBackground(theme.getPrimary());
                list.setSelectionForeground(Color.WHITE);
            }
            if (component instanceof javax.swing.JTable table) {
                table.setSelectionBackground(theme.getPrimary());
                table.setSelectionForeground(Color.WHITE);
                table.getTableHeader().setBackground(theme.getCard());
                table.getTableHeader().setForeground(theme.getText());
            }
        } else {
            component.setBackground(theme.getBackground());
        }
    }

    private static Color hex(String value) {
        return new Color(Integer.parseInt(value.substring(1), 16));
    }
}
