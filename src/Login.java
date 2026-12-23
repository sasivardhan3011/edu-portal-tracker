import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Base64;
import java.util.Properties;
import java.util.regex.Pattern;

import javax.mail.*;
import javax.mail.internet.*;

public class Login extends JFrame {

    private final Color dark = new Color(13, 16, 38);
    private final Color purple = new Color(105, 76, 220);
    private final Color cardColor = new Color(29, 33, 57);
    private final Color inputColor = new Color(39, 44, 72);
    private final Color muted = new Color(175, 182, 210);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private JCheckBox rememberMe;

    private char passwordEchoChar;
    private boolean passwordVisible = false;

    // Each saved account is stored in its own DPAPI-encrypted file.
    private final Path credentialsDirectory =
        Paths.get(System.getProperty("user.home"),
            "AppData", "Roaming", "EduTrack", "SavedAccounts");

    public Login() {

        setTitle("EduTrack | Student Management System");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        mainPanel.add(createWelcomePanel());
        mainPanel.add(createLoginPanel());

        add(mainPanel);

        // Saved accounts are NOT automatically loaded.
        // The user must click "Use Saved Account".
    }

    // ==================================================
    // WELCOME PANEL
    // ==================================================

    private JPanel createWelcomePanel() {

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                GradientPaint gradient = new GradientPaint(
                    0, 0, dark,
                    getWidth(), getHeight(),
                    new Color(91, 62, 190)
                );

                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-100, 420, 300, 300);
                g2.fillOval(330, -120, 300, 300);
            }
        };

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(80, 55, 60, 45));

        JLabel logo = new JLabel("✦  EduTrack");
        logo.setFont(new Font("SansSerif", Font.BOLD, 36));
        logo.setForeground(Color.WHITE);

        JLabel heading = new JLabel(
            "<html>Manage students.<br>Build better futures.</html>"
        );

        heading.setFont(new Font("SansSerif", Font.BOLD, 32));
        heading.setForeground(Color.WHITE);

        JLabel description = new JLabel(
            "<html>Your complete academic management platform.<br>"
            + "Manage students, attendance, courses and results<br>"
            + "all in one place.</html>"
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(new Color(220, 220, 245));

        JLabel footer = new JLabel("STUDENT MANAGEMENT SYSTEM");

        footer.setFont(new Font("SansSerif", Font.BOLD, 11));
        footer.setForeground(new Color(180, 175, 230));

        panel.add(logo);
        panel.add(Box.createVerticalStrut(115));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(25));
        panel.add(description);
        panel.add(Box.createVerticalGlue());
        panel.add(footer);

        return panel;
    }

    // ==================================================
    // LOGIN PANEL
    // ==================================================

    private JPanel createLoginPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 23, 43));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(cardColor);
        card.setBorder(new EmptyBorder(40, 38, 40, 38));

        JLabel title = new JLabel("Welcome back!");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Sign in to your administrator account"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        JLabel userLabel = new JLabel("USERNAME OR EMAIL");
        styleLabel(userLabel);

        usernameField = new JTextField();
        styleInput(usernameField);

        JLabel passLabel = new JLabel("PASSWORD");
        styleLabel(passLabel);

        passwordField = new JPasswordField();
        styleInput(passwordField);

        passwordEchoChar = passwordField.getEchoChar();

        JButton showButton = new JButton("SHOW");

        showButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        showButton.setForeground(new Color(190, 175, 255));
        showButton.setBackground(inputColor);
        showButton.setBorderPainted(false);
        showButton.setFocusPainted(false);
        showButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        showButton.addActionListener(e -> togglePassword(showButton));

        JPanel passwordPanel = new JPanel(new BorderLayout(5, 0));

        passwordPanel.setBackground(inputColor);
        passwordPanel.setPreferredSize(new Dimension(340, 48));
        passwordPanel.setMaximumSize(new Dimension(340, 48));
        passwordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField.setPreferredSize(new Dimension(260, 48));
        showButton.setPreferredSize(new Dimension(75, 48));

        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(showButton, BorderLayout.EAST);

        rememberMe = new JCheckBox("Save this account securely");

        rememberMe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rememberMe.setForeground(muted);
        rememberMe.setBackground(cardColor);
        rememberMe.setFocusPainted(false);
        rememberMe.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton savedAccountsButton =
            new JButton("USE SAVED ACCOUNT");

        styleSecondaryButton(savedAccountsButton);
        savedAccountsButton.addActionListener(
            e -> chooseSavedAccount()
        );

        JButton managePasswordsButton =
            new JButton("Manage Saved Passwords");

        styleLink(managePasswordsButton);
        managePasswordsButton.addActionListener(
            e -> manageSavedAccounts()
        );

        JButton loginButton = new JButton("SIGN IN   →");
        styleButton(loginButton);

        loginButton.addActionListener(e -> authenticate());
        passwordField.addActionListener(e -> authenticate());

        JButton forgotButton = new JButton("Forgot Password?");
        styleLink(forgotButton);
        forgotButton.addActionListener(e -> forgotPassword());

        JButton createButton = new JButton("Create Admin Account");
        styleLink(createButton);
        createButton.addActionListener(e -> createAdmin());

        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(255, 100, 120));

        JLabel footer = new JLabel(
            "EduTrack  •  Student Management System"
        );

        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(new Color(150, 157, 185));

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);

        card.add(Box.createVerticalStrut(32));

        card.add(userLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(usernameField);

        card.add(Box.createVerticalStrut(20));

        card.add(passLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(passwordPanel);

        card.add(Box.createVerticalStrut(12));
        card.add(rememberMe);

        card.add(Box.createVerticalStrut(10));
        card.add(savedAccountsButton);

        card.add(Box.createVerticalStrut(5));
        card.add(managePasswordsButton);

        card.add(Box.createVerticalStrut(15));
        card.add(loginButton);

        card.add(Box.createVerticalStrut(10));
        card.add(forgotButton);

        card.add(Box.createVerticalStrut(5));
        card.add(createButton);

        card.add(Box.createVerticalStrut(15));
        card.add(messageLabel);

        card.add(Box.createVerticalStrut(20));
        card.add(footer);

        panel.add(card);

        return panel;
    }

    // ==================================================
    // STYLING
    // ==================================================

    private void styleLabel(JLabel label) {

        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(muted);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleInput(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setForeground(Color.WHITE);
        field.setBackground(inputColor);
        field.setCaretColor(Color.WHITE);

        field.setPreferredSize(new Dimension(340, 48));
        field.setMaximumSize(new Dimension(340, 48));

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(75, 81, 120)
                ),
                new EmptyBorder(8, 12, 8, 12)
            )
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleButton(JButton button) {

        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(purple);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(340, 48));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleSecondaryButton(JButton button) {

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(58, 54, 100));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(340, 40));
        button.setPreferredSize(new Dimension(340, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleLink(JButton button) {

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(new Color(190, 175, 255));
        button.setBackground(cardColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void togglePassword(JButton button) {

        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            passwordField.setEchoChar((char) 0);
            button.setText("HIDE");
        } else {
            passwordField.setEchoChar(passwordEchoChar);
            button.setText("SHOW");
        }
    }

    // ==================================================
    // PASSWORD HASHING
    // ==================================================

    private String hashPassword(String password)
            throws Exception {

        MessageDigest digest =
            MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
            password.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hex = new StringBuilder();

        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }

    // ==================================================
    // WINDOWS DPAPI ENCRYPTION
    // ==================================================

    private String runDPAPI(String mode, String input)
            throws Exception {

        String operation;

        if ("protect".equals(mode)) {

            operation =
                "$b=[Convert]::FromBase64String($s);"
                + "$p=[Security.Cryptography.ProtectedData]::Protect("
                + "$b,$null,"
                + "[Security.Cryptography.DataProtectionScope]::CurrentUser);"
                + "[Convert]::ToBase64String($p)";

        } else {

            operation =
                "$b=[Convert]::FromBase64String($s);"
                + "$p=[Security.Cryptography.ProtectedData]::Unprotect("
                + "$b,$null,"
                + "[Security.Cryptography.DataProtectionScope]::CurrentUser);"
                + "[Convert]::ToBase64String($p)";
        }

        String script =
            "$ErrorActionPreference='Stop';"
            + "Add-Type -AssemblyName System.Security;"
            + "$s=[Console]::In.ReadToEnd().Trim();"
            + operation;

        Process process = new ProcessBuilder(
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-Command",
            script
        ).redirectErrorStream(true).start();

        try (OutputStream os = process.getOutputStream()) {
            os.write(input.getBytes(StandardCharsets.UTF_8));
        }

        String output;

        try (InputStream is = process.getInputStream()) {
            output = new String(
                is.readAllBytes(),
                StandardCharsets.UTF_8
            ).trim();
        }

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new Exception(
                "Windows credential protection failed: " + output
            );
        }

        return output;
    }

    // ==================================================
    // SAVED ACCOUNT STORAGE
    // ==================================================

    private void saveCredentials() throws Exception {

        String username = usernameField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            throw new Exception("Enter a username and password first.");
        }

        Files.createDirectories(credentialsDirectory);

        String fileName = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(username.getBytes(StandardCharsets.UTF_8));

        Path accountFile = credentialsDirectory.resolve(
            fileName + ".dat"
        );

        String data = username + "\n" + password;

        String encoded = Base64.getEncoder().encodeToString(
            data.getBytes(StandardCharsets.UTF_8)
        );

        String encrypted = runDPAPI("protect", encoded);

        Files.writeString(
            accountFile,
            encrypted,
            StandardCharsets.UTF_8
        );
    }

    private java.util.Map<String, Path> getSavedAccounts() {

        java.util.Map<String, Path> accounts =
            new java.util.LinkedHashMap<>();

        try {

            if (!Files.exists(credentialsDirectory)) {
                return accounts;
            }

            try (DirectoryStream<Path> stream =
                     Files.newDirectoryStream(
                         credentialsDirectory, "*.dat")) {

                for (Path file : stream) {

                    try {

                        String encrypted = Files.readString(
                            file, StandardCharsets.UTF_8
                        ).trim();

                        String decoded =
                            runDPAPI("unprotect", encrypted);

                        byte[] bytes =
                            Base64.getDecoder().decode(decoded);

                        String data = new String(
                            bytes, StandardCharsets.UTF_8
                        );

                        int separator = data.indexOf('\n');

                        if (separator > 0) {

                            String username =
                                data.substring(0, separator);

                            accounts.put(username, file);
                        }

                    } catch (Exception e) {
                        System.err.println(
                            "Could not read saved account: "
                            + file.getFileName()
                        );
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return accounts;
    }

    private void chooseSavedAccount() {

        java.util.Map<String, Path> accounts =
            getSavedAccounts();

        if (accounts.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "No saved accounts were found.\n"
                + "Sign in and select 'Save this account securely'.",
                "No Saved Accounts",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String[] usernames =
            accounts.keySet().toArray(new String[0]);

        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Choose an account to use:",
            "EduTrack Saved Accounts",
            JOptionPane.PLAIN_MESSAGE,
            null,
            usernames,
            usernames[0]
        );

        if (selected == null) return;

        try {

            Path accountFile = accounts.get(selected);

            String encrypted = Files.readString(
                accountFile, StandardCharsets.UTF_8
            ).trim();

            String decoded = runDPAPI("unprotect", encrypted);

            byte[] bytes = Base64.getDecoder().decode(decoded);

            String data = new String(
                bytes, StandardCharsets.UTF_8
            );

            int separator = data.indexOf('\n');

            if (separator < 0) {
                throw new Exception("Invalid saved account.");
            }

            usernameField.setText(data.substring(0, separator));
            passwordField.setText(data.substring(separator + 1));

            rememberMe.setSelected(true);
            passwordField.requestFocusInWindow();

            showMessage("Saved account selected. Click Sign In.");

        } catch (Exception e) {

            showMessage(
                "Unable to open saved account: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private void manageSavedAccounts() {

        java.util.Map<String, Path> accounts =
            getSavedAccounts();

        if (accounts.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "There are no saved accounts to manage.",
                "Manage Saved Passwords",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String[] usernames =
            accounts.keySet().toArray(new String[0]);

        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Select an account to remove:",
            "Manage Saved Passwords",
            JOptionPane.PLAIN_MESSAGE,
            null,
            usernames,
            usernames[0]
        );

        if (selected == null) return;

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete the saved credentials for:\n"
            + selected + "?",
            "Delete Saved Account",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {

                Files.deleteIfExists(accounts.get(selected));

                JOptionPane.showMessageDialog(
                    this,
                    "Saved account deleted successfully.",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                if (usernameField.getText().trim().equals(selected)) {
                    usernameField.setText("");
                    passwordField.setText("");
                    rememberMe.setSelected(false);
                }

            } catch (Exception e) {

                showMessage(
                    "Unable to delete account: " + e.getMessage()
                );
            }
        }
    }

    private void deleteSavedCredentials(String username) {

        try {

            if (!Files.exists(credentialsDirectory)) return;

            String fileName = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                    username.getBytes(StandardCharsets.UTF_8)
                );

            Files.deleteIfExists(
                credentialsDirectory.resolve(fileName + ".dat")
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================================================
    // LOGIN - USERNAME OR EMAIL
    // ==================================================

    private void authenticate() {

        String loginInput = usernameField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        if (loginInput.isEmpty() || password.isEmpty()) {
            showMessage(
                "Please enter your username/email and password."
            );
            return;
        }

        String sql =
            "SELECT full_name FROM admins "
            + "WHERE (username = ? OR email = ?) "
            + "AND password_hash = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, loginInput);
            statement.setString(2, loginInput);
            statement.setString(3, hashPassword(password));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String name = result.getString("full_name");

                    if (rememberMe.isSelected()) {

                        try {
                            saveCredentials();
                        } catch (Exception saveError) {

                            JOptionPane.showMessageDialog(
                                this,
                                "Login succeeded, but the account "
                                + "could not be saved:\n"
                                + saveError.getMessage(),
                                "Password Manager",
                                JOptionPane.WARNING_MESSAGE
                            );
                        }

                    } else {

                        deleteSavedCredentials(loginInput);
                    }

                    JOptionPane.showMessageDialog(
                        this,
                        "Welcome, " + name
                        + "!\nLogin successful.",
                        "EduTrack",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    dispose();

                    SwingUtilities.invokeLater(() -> {
                        new Dashboard(name).setVisible(true);
                    });

                } else {

                    showMessage(
                        "Invalid username/email or password."
                    );
                }
            }

        } catch (Exception e) {

            showMessage(
                "Login failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // CREATE ADMIN ACCOUNT
    // ==================================================

    private void createAdmin() {

        JTextField verifyUsername = new JTextField();
        JPasswordField verifyPassword = new JPasswordField();

        Object[] verifyFields = {
            "Existing admin username/email:", verifyUsername,
            "Existing admin password:", verifyPassword
        };

        int choice = JOptionPane.showConfirmDialog(
            this,
            verifyFields,
            "Verify Existing Administrator",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) return;

        if (!verifyAdmin(
                verifyUsername.getText().trim(),
                new String(verifyPassword.getPassword()))) {

            JOptionPane.showMessageDialog(
                this,
                "Existing admin verification failed.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JTextField fullName = new JTextField();
        JTextField username = new JTextField();
        JTextField email = new JTextField();

        JPasswordField password = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();

        Object[] fields = {
            "Full Name:", fullName,
            "New Username:", username,
            "Email Address:", email,
            "New Password:", password,
            "Confirm Password:", confirmPassword
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Create Admin Account",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = fullName.getText().trim();
        String newUsername = username.getText().trim();
        String newEmail = email.getText().trim();

        String newPassword =
            new String(password.getPassword());

        String confirm =
            new String(confirmPassword.getPassword());

        if (name.isEmpty() || newUsername.isEmpty()
                || newEmail.isEmpty() || newPassword.isEmpty()
                || confirm.isEmpty()) {

            showMessage("Please fill in all fields.");
            return;
        }

        if (!Pattern.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                newEmail)) {

            showMessage("Please enter a valid email address.");
            return;
        }

        if (!validNewPassword(newPassword)) {

            showMessage(
                "Password must contain:\n"
                + "• At least 8 characters\n"
                + "• One uppercase letter\n"
                + "• One lowercase letter\n"
                + "• One number\n"
                + "• One special character"
            );

            return;
        }

        if (!newPassword.equals(confirm)) {
            showMessage("Passwords do not match.");
            return;
        }

        String sql =
            "INSERT INTO admins "
            + "(full_name, username, email, password_hash) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, newUsername);
            statement.setString(3, newEmail);
            statement.setString(4, hashPassword(newPassword));

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "New administrator account created successfully!",
                "EduTrack",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLIntegrityConstraintViolationException e) {

            showMessage("Username or email already exists.");

        } catch (Exception e) {

            showMessage(
                "Unable to create account: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private boolean verifyAdmin(
            String username, String password) {

        String sql =
            "SELECT admin_id FROM admins "
            + "WHERE (username = ? OR email = ?) "
            + "AND password_hash = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, hashPassword(password));

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================================================
    // PASSWORD VALIDATION
    // ==================================================

    private boolean validNewPassword(String password) {

        return password.length() >= 8
            && password.matches(".*[A-Z].*")
            && password.matches(".*[a-z].*")
            && password.matches(".*[0-9].*")
            && password.matches(".*[^A-Za-z0-9].*");
    }

    // ==================================================
    // FORGOT PASSWORD
    // ==================================================

    private void forgotPassword() {

        String email = JOptionPane.showInputDialog(
            this,
            "Enter your registered administrator email:",
            "Forgot Password",
            JOptionPane.QUESTION_MESSAGE
        );

        if (email == null || email.trim().isEmpty()) return;

        email = email.trim();

        int adminId;

        String findSql =
            "SELECT admin_id FROM admins WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(findSql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {

                    showMessage(
                        "No administrator account is registered "
                        + "with this email."
                    );

                    return;
                }

                adminId = result.getInt("admin_id");
            }

        } catch (Exception e) {

            showMessage(
                "Unable to check email: " + e.getMessage()
            );

            return;
        }

        String code = String.format(
            "%06d",
            new SecureRandom().nextInt(1_000_000)
        );

        try {

            String insertSql =
                "INSERT INTO password_reset_codes "
                + "(admin_id, reset_code, expires_at, used) "
                + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 10 MINUTE), FALSE)";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                     connection.prepareStatement(insertSql)) {

                statement.setInt(1, adminId);
                statement.setString(2, hashPassword(code));

                statement.executeUpdate();
            }

            sendResetEmail(email, code);

            JOptionPane.showMessageDialog(
                this,
                "A verification code has been sent to:\n"
                + email
                + "\n\nThe code expires in 10 minutes.",
                "Verification Code Sent",
                JOptionPane.INFORMATION_MESSAGE
            );

            verifyResetCode(adminId);

        } catch (Exception e) {

            showMessage(
                "Unable to send reset email: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // VERIFY RESET CODE
    // ==================================================

    private void verifyResetCode(int adminId) {

        JTextField codeField = new JTextField();

        int choice = JOptionPane.showConfirmDialog(
            this,
            new Object[] {
                "Enter the 6-digit code sent to your email:",
                codeField
            },
            "Verify Email",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) return;

        String code = codeField.getText().trim();

        if (!code.matches("\\d{6}")) {

            showMessage("Please enter a valid 6-digit code.");
            return;
        }

        String checkSql =
            "SELECT reset_id FROM password_reset_codes "
            + "WHERE admin_id = ? AND reset_code = ? "
            + "AND used = FALSE AND expires_at > NOW() "
            + "ORDER BY reset_id DESC LIMIT 1";

        int resetId;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(checkSql)) {

            statement.setInt(1, adminId);
            statement.setString(2, hashPassword(code));

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {

                    showMessage(
                        "Invalid or expired verification code."
                    );

                    return;
                }

                resetId = result.getInt("reset_id");
            }

        } catch (Exception e) {

            showMessage(
                "Code verification failed: " + e.getMessage()
            );

            return;
        }

        resetPassword(adminId, resetId);
    }

    // ==================================================
    // RESET PASSWORD
    // ==================================================

    private void resetPassword(int adminId, int resetId) {

        JPasswordField newPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();

        Object[] fields = {
            "Enter new password:", newPassword,
            "Confirm new password:", confirmPassword
        };

        int choice = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Reset Password",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) return;

        String password =
            new String(newPassword.getPassword());

        String confirm =
            new String(confirmPassword.getPassword());

        if (!validNewPassword(password)) {

            showMessage(
                "Password must contain:\n"
                + "• At least 8 characters\n"
                + "• One uppercase letter\n"
                + "• One lowercase letter\n"
                + "• One number\n"
                + "• One special character"
            );

            return;
        }

        if (!password.equals(confirm)) {

            showMessage("Passwords do not match.");
            return;
        }

        String updateAdmin =
            "UPDATE admins SET password_hash = ? "
            + "WHERE admin_id = ?";

        String updateCode =
            "UPDATE password_reset_codes SET used = TRUE "
            + "WHERE reset_id = ? AND used = FALSE "
            + "AND expires_at > NOW()";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                         connection.prepareStatement(updateAdmin)) {

                    statement.setString(1, hashPassword(password));
                    statement.setInt(2, adminId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "Administrator account was not found."
                        );
                    }
                }

                try (PreparedStatement statement =
                         connection.prepareStatement(updateCode)) {

                    statement.setInt(1, resetId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "Verification code is no longer valid."
                        );
                    }
                }

                connection.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "Your password has been reset successfully!\n"
                    + "You can now sign in with your new password.",
                    "Password Reset Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception e) {

                connection.rollback();
                throw e;
            }

        } catch (Exception e) {

            showMessage(
                "Unable to reset password: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // GMAIL SMTP EMAIL
    // ==================================================

    private void sendResetEmail(
            String recipient, String code) throws Exception {

        String sender =
            System.getenv("EDUTRACK_MAIL_USERNAME");

        String appPassword =
            System.getenv("EDUTRACK_MAIL_APP_PASSWORD");

        if (sender == null || appPassword == null
                || sender.isBlank() || appPassword.isBlank()) {

            throw new Exception(
                "Gmail environment variables are missing."
            );
        }

        Properties properties = new Properties();

        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(
            properties,
            new Authenticator() {

                @Override
                protected PasswordAuthentication
                        getPasswordAuthentication() {

                    return new PasswordAuthentication(
                        sender, appPassword
                    );
                }
            }
        );

        Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(sender));

        message.setRecipients(
            Message.RecipientType.TO,
            InternetAddress.parse(recipient)
        );

        message.setSubject(
            "EduTrack - Password Reset Code"
        );

        message.setText(
            "Hello,\n\n"
            + "We received a request to reset your EduTrack "
            + "administrator account password.\n\n"
            + "Your verification code is: " + code + "\n\n"
            + "This code is valid for 10 minutes.\n"
            + "If you did not request this, please ignore this email.\n\n"
            + "Regards,\nEduTrack Student Management System"
        );

        Transport.send(message);
    }

    // ==================================================
    // MESSAGE
    // ==================================================

    private void showMessage(String message) {

        messageLabel.setForeground(
            new Color(255, 100, 120)
        );

        messageLabel.setText(message);
    }

    // ==================================================
    // MAIN
    // ==================================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}