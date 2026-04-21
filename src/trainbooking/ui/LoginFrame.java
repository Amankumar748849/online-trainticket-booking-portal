package trainbooking.ui;

import trainbooking.dao.UserDAO;
import trainbooking.models.User;
import trainbooking.utils.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    // Login fields
    private JTextField     loginEmail;
    private JPasswordField loginPassword;

    // Register fields
    private JTextField     regName, regEmail, regPhone;
    private JPasswordField regPassword, regConfirm;

    private JTabbedPane tabs;

    public LoginFrame() {
        setTitle("RailWay Express — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(UITheme.BG_DARK);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(30, 40, 10, 40));

        JLabel logo = UITheme.label("🚂 RailWay Express", UITheme.FONT_TITLE, UITheme.ACCENT_ORANGE);
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = UITheme.label("Your Journey Begins Here", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        header.add(Box.createVerticalStrut(20));
        root.add(header, BorderLayout.NORTH);

        // ── Tabs ─────────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_CARD);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_SUBHEAD);
        tabs.addTab("  Login  ",  buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());
        root.add(tabs, BorderLayout.CENTER);
    }

    // ── LOGIN PANEL ──────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 8, 0);
        g.gridx = 0; g.gridwidth = 1;

        g.gridy = 0;
        panel.add(UITheme.label("Email Address", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
        g.gridy = 1;
        loginEmail = UITheme.styledField(20);
        panel.add(loginEmail, g);

        g.gridy = 2;
        panel.add(UITheme.label("Password", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
        g.gridy = 3;
        loginPassword = UITheme.styledPasswordField(20);
        panel.add(loginPassword, g);

        g.gridy = 4;
        g.insets = new Insets(20, 0, 8, 0);
        UITheme.StyledButton btnLogin = UITheme.primaryButton("LOGIN →");
        btnLogin.setPreferredSize(new Dimension(200, 42));
        btnLogin.addActionListener(e -> doLogin());
        panel.add(btnLogin, g);

        g.gridy = 5;
        g.insets = new Insets(4, 0, 0, 0);
        JLabel hint = UITheme.label("Admin: admin@trainportal.com / admin123", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(hint, g);

        return panel;
    }

    // ── REGISTER PANEL ────────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        g.gridx = 0; g.gridwidth = 1;

        String[] labels = {"Full Name", "Email Address", "Phone Number", "Password", "Confirm Password"};
        int row = 0;
        for (String lbl : labels) {
            g.gridy = row++;
            panel.add(UITheme.label(lbl, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
            g.gridy = row++;
            switch (lbl) {
                case "Full Name":      regName     = UITheme.styledField(20);     panel.add(regName,     g); break;
                case "Email Address":  regEmail    = UITheme.styledField(20);     panel.add(regEmail,    g); break;
                case "Phone Number":   regPhone    = UITheme.styledField(20);     panel.add(regPhone,    g); break;
                case "Password":       regPassword = UITheme.styledPasswordField(20); panel.add(regPassword, g); break;
                case "Confirm Password": regConfirm = UITheme.styledPasswordField(20); panel.add(regConfirm, g); break;
            }
        }

        g.gridy = row;
        g.insets = new Insets(15, 0, 0, 0);
        UITheme.StyledButton btnReg = UITheme.primaryButton("CREATE ACCOUNT");
        btnReg.setPreferredSize(new Dimension(200, 42));
        btnReg.addActionListener(e -> doRegister());
        panel.add(btnReg, g);

        return panel;
    }

    // ── ACTIONS ───────────────────────────────────────────────────────────────
    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pass  = new String(loginPassword.getPassword());
        if (email.isEmpty() || pass.isEmpty()) {
            showError("Please fill in all fields."); return;
        }
        User user = userDAO.login(email, pass);
        if (user != null) {
            dispose();
            if (user.isAdmin()) {
                new AdminDashboard(user).setVisible(true);
            } else {
                new MainDashboard(user).setVisible(true);
            }
        } else {
            showError("Invalid email or password.");
        }
    }

    private void doRegister() {
        String name  = regName.getText().trim();
        String email = regEmail.getText().trim();
        String phone = regPhone.getText().trim();
        String pass  = new String(regPassword.getPassword());
        String conf  = new String(regConfirm.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            showError("All fields are required."); return;
        }
        if (!pass.equals(conf)) {
            showError("Passwords do not match."); return;
        }
        if (pass.length() < 6) {
            showError("Password must be at least 6 characters."); return;
        }
        if (userDAO.emailExists(email)) {
            showError("This email is already registered."); return;
        }

        User newUser = new User();
        newUser.setFullName(name);
        newUser.setEmail(email);
        newUser.setPhone(phone);

        if (userDAO.register(newUser, pass)) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully! Please login.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            tabs.setSelectedIndex(0);
            loginEmail.setText(email);
        } else {
            showError("Registration failed. Please try again.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}
