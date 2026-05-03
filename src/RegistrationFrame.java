import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RegistrationFrame extends JFrame {

    // Palette — lighter input backgrounds so text is always visible
    private static final Color BG         = new Color(30, 30, 46);
    private static final Color PANEL      = new Color(49, 50, 68);
    private static final Color INPUT_BG   = new Color(69, 71, 90);   // lighter — text clearly visible
    private static final Color INPUT_FG   = new Color(220, 224, 244); // near-white text
    private static final Color BORDER_CLR = new Color(108, 112, 134);
    private static final Color ACCENT     = new Color(250, 179, 135);
    private static final Color LABEL_FG   = new Color(186, 194, 222);
    private static final Color RED        = new Color(243, 139, 168);
    private static final Color BLUE_BTN   = new Color(137, 180, 250);

    private JTextField     nameField, emailField, idField;
    private JPasswordField passField, confirmPassField;
    private JComboBox<String> roleBox, deptBox;
    private JLabel         statusLabel;

    public RegistrationFrame() {
        setTitle("TMS — New User Registration");
        setSize(520, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Create New Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT);

        JLabel subtitle = new JLabel("NUCES Peshawar  —  Trip Management System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(147, 153, 178));

        header.add(title,    BorderLayout.CENTER);
        header.add(subtitle, BorderLayout.SOUTH);

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(new CompoundBorder(
                new LineBorder(BORDER_CLR, 1),
                new EmptyBorder(22, 28, 22, 28)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx   = 0;

        int r = 0;

        r = addLabel(form, g, r, "Full Name");
        nameField = makeTextField("e.g. Ali Raza");
        g.gridy = r++; form.add(nameField, g);

        r = addLabel(form, g, r, "Official Email");
        emailField = makeTextField("yourname@nu.edu.pk");
        g.gridy = r++; form.add(emailField, g);

        r = addLabel(form, g, r, "Role");
        roleBox = makeCombo(new String[]{"STUDENT", "TEACHER", "HOD"});
        g.gridy = r++; form.add(roleBox, g);

        r = addLabel(form, g, r, "Student / Employee ID");
        idField = makeTextField("e.g. STU-001 or EMP-042");
        g.gridy = r++; form.add(idField, g);

        r = addLabel(form, g, r, "Department");
        deptBox = makeCombo(new String[]{
            "Computer Science", "Software Engineering",
            "Electrical Engineering", "Business Administration"});
        g.gridy = r++; form.add(deptBox, g);

        r = addLabel(form, g, r, "Password  (10+ chars · uppercase · lowercase · digit · symbol)");
        passField = makePasswordField();
        g.gridy = r++; form.add(passField, g);

        r = addLabel(form, g, r, "Confirm Password");
        confirmPassField = makePasswordField();
        g.gridy = r++; form.add(confirmPassField, g);

        g.insets = new Insets(8, 0, 4, 0);
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(RED);
        g.gridy = r++; form.add(statusLabel, g);

        g.insets = new Insets(4, 0, 6, 0);
        JButton regBtn = makeButton("Register Account", ACCENT);
        regBtn.addActionListener(e -> doRegister());
        g.gridy = r++; form.add(regBtn, g);

        g.insets = new Insets(0, 0, 0, 0);
        JButton backBtn = makeButton("Back to Login", BLUE_BTN);
        backBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        g.gridy = r; form.add(backBtn, g);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(16, 28, 16, 28));
        outer.add(form);

        JScrollPane scroll = new JScrollPane(outer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        add(root);
    }

    private void doRegister() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String id    = idField.getText().trim();
        String role  = (String) roleBox.getSelectedItem();
        String dept  = (String) deptBox.getSelectedItem();
        String pass  = new String(passField.getPassword());
        String cpass = new String(confirmPassField.getPassword());

        if (name.isEmpty() || email.isEmpty() || id.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }
        if (!email.toLowerCase().endsWith("@nu.edu.pk")) {
            statusLabel.setText("Must use an official @nu.edu.pk email address.");
            return;
        }
        if (DataStore.getInstance().emailExists(email)) {
            statusLabel.setText("That email is already registered.");
            return;
        }
        if (!pass.equals(cpass)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }
        if (!isValidPassword(pass)) {
            statusLabel.setText("<html>Password needs 10+ chars: uppercase, lowercase, digit &amp; symbol.</html>");
            return;
        }

        String uid     = "U" + (System.currentTimeMillis() % 100000);
        User   newUser = switch (role) {
            case "TEACHER" -> new Teacher(uid, email, pass, id, dept, "Lecturer");
            case "HOD"     -> new HOD(uid, email, pass, id, dept);
            default        -> new Student(uid, email, pass, id, 3.0f, dept);
        };

        DataStore.getInstance().addUser(newUser);
        JOptionPane.showMessageDialog(this,
                "Account created successfully!\n\n"
                + "Email : " + email + "\n"
                + "Role  : " + role  + "\n\n"
                + "You can now log in.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        new LoginFrame().setVisible(true);
    }

    private boolean isValidPassword(String p) {
        if (p.length() < 10) return false;
        boolean up = false, lo = false, dig = false, sym = false;
        for (char c : p.toCharArray()) {
            if      (Character.isUpperCase(c)) up  = true;
            else if (Character.isLowerCase(c)) lo  = true;
            else if (Character.isDigit(c))     dig = true;
            else                               sym = true;
        }
        return up && lo && dig && sym;
    }

    // ── Widget helpers ────────────────────────────────────────────────────────
    private int addLabel(JPanel form, GridBagConstraints g, int row, String text) {
        g.insets = new Insets(10, 0, 3, 0);
        g.gridy  = row;
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(LABEL_FG);
        form.add(l, g);
        g.insets = new Insets(0, 0, 0, 0);
        return row + 1;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics gfx) {
                super.paintComponent(gfx);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) gfx;
                    g2.setColor(new Color(130, 135, 160));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    Insets ins = getInsets();
                    int y = (getHeight() - getFontMetrics(getFont()).getHeight()) / 2
                            + getFontMetrics(getFont()).getAscent();
                    g2.drawString(placeholder, ins.left + 2, y);
                }
            }
        };
        applyInputStyle(f);
        return f;
    }

    private JPasswordField makePasswordField() {
        JPasswordField f = new JPasswordField();
        applyInputStyle(f);
        return f;
    }

    private void applyInputStyle(JComponent c) {
        c.setPreferredSize(new Dimension(430, 38));
        c.setBackground(INPUT_BG);
        c.setForeground(INPUT_FG);
        if (c instanceof JTextField tf)   tf.setCaretColor(Color.WHITE);
        if (c instanceof JPasswordField p) p.setCaretColor(Color.WHITE);
        c.setBorder(new CompoundBorder(
                new LineBorder(BORDER_CLR, 1),
                new EmptyBorder(5, 10, 5, 10)));
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setOpaque(true);
    }

    private JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(INPUT_BG);
        cb.setForeground(INPUT_FG);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setPreferredSize(new Dimension(430, 38));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list,
                    Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? BORDER_CLR : INPUT_BG);
                setForeground(INPUT_FG);
                setBorder(new EmptyBorder(4, 10, 4, 10));
                return this;
            }
        });
        return cb;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(new Color(30, 30, 46));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(430, 40));
        return b;
    }
}
