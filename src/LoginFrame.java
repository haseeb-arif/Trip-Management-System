import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private static final Color BG     = new Color(30, 30, 46);
    private static final Color PANEL  = new Color(49, 50, 68);
    private static final Color ACCENT = new Color(250, 179, 135);
    private static final Color TEXT   = new Color(205, 214, 244);
    private static final Color SUB    = new Color(147, 153, 178);
    private static final Color RED    = new Color(243, 139, 168);

    private JTextField     emailField;
    private JPasswordField passField;
    private JLabel         statusLabel;

    public LoginFrame() {
        setTitle("TMS — Trip Management System | Login");
        setSize(460, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(makeHeader(),    BorderLayout.NORTH);
        root.add(makeLoginForm(), BorderLayout.CENTER);
        root.add(makeFooter(),    BorderLayout.SOUTH);
        add(root);
    }

    private JPanel makeHeader() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));

        JLabel logo = new JLabel("🎓 TMS", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Trip Management System", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(SUB);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel inst = new JLabel("NUCES Peshawar", SwingConstants.CENTER);
        inst.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        inst.setForeground(new Color(108, 112, 134));
        inst.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(logo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(4));
        p.add(inst);
        return p;
    }

    private JPanel makeLoginForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);
        outer.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 4, 8, 4);
        g.gridwidth = 2;

        JLabel title = new JLabel("Sign In");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT);
        g.gridx = 0; g.gridy = 0;
        form.add(title, g);

        g.gridwidth = 1;
        JLabel emailLbl = styledLabel("Email:");
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
        form.add(emailLbl, g);

        emailField = styledField();
        g.gridy = 2;
        form.add(emailField, g);

        JLabel passLbl = styledLabel("Password:");
        g.gridy = 3;
        form.add(passLbl, g);

        passField = new JPasswordField();
        styleInput(passField);
        g.gridy = 4;
        form.add(passField, g);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(RED);
        g.gridy = 5;
        form.add(statusLabel, g);

        JButton loginBtn = styledButton("Login", ACCENT);
        loginBtn.addActionListener(e -> doLogin());
        g.gridy = 6;
        form.add(loginBtn, g);

        JButton registerBtn = styledButton("New User? Register Here", new Color(137, 180, 250));
        registerBtn.addActionListener(e -> {
            dispose();
            new RegistrationFrame().setVisible(true);
        });
        g.gridy = 7;
        g.insets = new Insets(4, 4, 4, 4);
        form.add(registerBtn, g);

        // Demo credentials hint
        JLabel hint = new JLabel("<html><center><font color='#6c7086'>Demo: admin@nu.edu.pk / Admin@123<br>"
                + "teacher@nu.edu.pk / Teacher@123<br>"
                + "hod.cs@nu.edu.pk / Hod@1234<br>"
                + "student@nu.edu.pk / Student@123</font></center></html>");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g.gridy = 8;
        g.insets = new Insets(10, 4, 4, 4);
        form.add(hint, g);

        outer.add(form);
        return outer;
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pass  = new String(passField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        User user = DataStore.getInstance().authenticate(email, pass);
        if (user == null) {
            statusLabel.setText("Invalid email or password. Try again.");
            passField.setText("");
            return;
        }

        dispose();
        switch (user.getRole()) {
            case "ADMIN"   -> new AdminDashboard((Admin) user).setVisible(true);
            case "HOD"     -> new HODDashboard((HOD) user).setVisible(true);
            case "TEACHER" -> new TeacherDashboard((Teacher) user).setVisible(true);
            case "STUDENT" -> new StudentDashboard((Student) user).setVisible(true);
            default        -> {
                JOptionPane.showMessageDialog(null, "Unknown role: " + user.getRole());
                new LoginFrame().setVisible(true);
            }
        }
    }

    private JPanel makeFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(new Color(24, 24, 37));
        JLabel l = new JLabel("Trip Management System v1.0  |  NUCES Peshawar");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(SUB);
        p.add(l);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(SUB);
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    private void styleInput(JComponent c) {
        c.setPreferredSize(new Dimension(280, 34));
        c.setBackground(BG);
        if (c instanceof JTextField tf) { tf.setForeground(TEXT); tf.setCaretColor(Color.WHITE); }
        if (c instanceof JPasswordField pf) { pf.setForeground(TEXT); pf.setCaretColor(Color.WHITE); }
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(new Color(30, 30, 46));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(280, 36));
        return b;
    }
}
