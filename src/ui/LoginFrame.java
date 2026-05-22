package ui;

import model.Models;
import service.Services;
import util.ThemeManager;
import util.UIStyle;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class LoginFrame extends JFrame {
    private final Services.UserManager userManager = new Services.UserManager();
    private final Services.SettingsManager settingsManager = new Services.SettingsManager("");

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPassword;
    private JCheckBox rememberMe;

    public LoginFrame() {
        setTitle("FlowNote - Login");
        setSize(480, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        initUI();
        loadAppSettings();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("FlowNote");
        title.setFont(UIStyle.FONT_TITLE);

        JPanel form = new JPanel(new GridLayout(6, 1, 10, 10));
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        showPassword = new JCheckBox("Show password");
        rememberMe = new JCheckBox("Remember me");

        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(showPassword);
        form.add(rememberMe);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 10));
        JButton loginButton = new JButton("Login");
        JButton signupButton = new JButton("Sign Up");
        actions.add(loginButton);
        actions.add(signupButton);

        JLabel tip = new JLabel("Small steps every day.");
        tip.setFont(UIStyle.FONT_MEDIUM);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.add(actions, BorderLayout.NORTH);
        footer.add(tip, BorderLayout.SOUTH);
        root.add(footer, BorderLayout.SOUTH);

        add(root);

        showPassword.addActionListener(e -> passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '•'));
        loginButton.addActionListener(e -> handleLogin());
        signupButton.addActionListener(e -> handleSignup());

        ThemeManager.setTheme(ThemeManager.ThemePreset.ACADEMIC_MODERN);
        ThemeManager.applyTheme(this);
    }

    private void loadAppSettings() {
        Models.AppSettings settings = settingsManager.loadAppSettings();
        if (settings.isRememberMe()) {
            rememberMe.setSelected(true);
            usernameField.setText(settings.getLastUsername());
        }
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        Models.User user = userManager.login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
            return;
        }

        Models.AppSettings settings = new Models.AppSettings(rememberMe.isSelected(), rememberMe.isSelected() ? username : "");
        settingsManager.saveAppSettings(settings);

        SwingUtilities.invokeLater(() -> {
            dispose();
            new MainFrame(user).setVisible(true);
        });
    }

    private void handleSignup() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        boolean created = userManager.signup(username, password);
        if (!created) {
            JOptionPane.showMessageDialog(this, "Signup failed. Username may exist or fields are empty.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Account created. You can login now.");
    }
}
