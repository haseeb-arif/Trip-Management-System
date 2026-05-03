import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;

public class TeacherDashboard extends JFrame {
    private Teacher teacher;
    private DataStore ds;
    private DefaultTableModel proposalsModel;

    private static final Color BG      = new Color(30, 30, 46);
    private static final Color PANEL   = new Color(49, 50, 68);
    private static final Color ACCENT  = new Color(250, 179, 135);
    private static final Color TEXT    = new Color(205, 214, 244);
    private static final Color SUBTEXT = new Color(147, 153, 178);

    public TeacherDashboard(Teacher teacher) {
        this.teacher = teacher;
        this.ds      = DataStore.getInstance();

        setTitle("TMS — Teacher Dashboard | " + teacher.getName());
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(makeHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("📝 Submit Trip Proposal", makeSubmitPanel());
        tabs.addTab("📊 My Proposals", makeProposalsPanel());

        root.add(tabs, BorderLayout.CENTER);
        root.add(makeStatusBar(), BorderLayout.SOUTH);
        add(root);
    }

    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Teacher Dashboard — " + teacher.getName().toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JLabel info = new JLabel("Department: " + teacher.getDepartment()
                + "  |  Designation: " + teacher.getDesignation()
                + "  |  ID: " + teacher.getEmployeeID());
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(SUBTEXT);

        JButton logoutBtn = makeButton("Logout", new Color(243, 139, 168));
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(PANEL);
        right.add(logoutBtn);

        p.add(title, BorderLayout.WEST);
        p.add(info, BorderLayout.SOUTH);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel makeSubmitPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 5, 7, 5);

        JTextField titleField       = makeField(300);
        JTextField destField        = makeField(300);
        JTextField objectivesField  = makeField(300);
        JTextField budgetField      = makeField(150);
        JTextField startDateField   = makeField(150);
        JTextField endDateField     = makeField(150);

        startDateField.setText("2025-06-15");
        endDateField.setText("2025-06-18");

        int row = 0;
        addFormRow(form, gbc, row++, "Trip Title:", titleField);
        addFormRow(form, gbc, row++, "Destination:", destField);
        addFormRow(form, gbc, row++, "Objectives:", objectivesField);
        addFormRow(form, gbc, row++, "Budget Estimate (Rs.):", budgetField);
        addFormRow(form, gbc, row++, "Start Date (YYYY-MM-DD):", startDateField);
        addFormRow(form, gbc, row++, "End Date (YYYY-MM-DD):", endDateField);

        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setForeground(SUBTEXT);
        deptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel deptValue = new JLabel(teacher.getDepartment());
        deptValue.setForeground(TEXT);
        deptValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        form.add(deptLabel, gbc);
        gbc.gridx = 1;
        form.add(deptValue, gbc);

        JButton submitBtn = makeButton("📤 Submit Proposal to HOD", ACCENT);
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 7, 5);
        form.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            String tTitle = titleField.getText().trim();
            String dest   = destField.getText().trim();
            String obj    = objectivesField.getText().trim();
            String budgetStr = budgetField.getText().trim();
            String startStr  = startDateField.getText().trim();
            String endStr    = endDateField.getText().trim();

            if (tTitle.isEmpty() || dest.isEmpty() || budgetStr.isEmpty()
                    || startStr.isEmpty() || endStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields!", "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            float budget;
            try { budget = Float.parseFloat(budgetStr); }
            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Budget must be a valid number!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            LocalDate start, end;
            try {
                start = LocalDate.parse(startStr);
                end   = LocalDate.parse(endStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Please use: YYYY-MM-DD", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(this, "End date must be after the start date!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            TripProposal proposal = new TripProposal(
                    ds.nextProposalID(), tTitle, dest, start, end, budget,
                    teacher.getUserID(), teacher.getName(),
                    teacher.getDepartment(), obj.isEmpty() ? "N/A" : obj);

            ds.addProposal(proposal);

            JOptionPane.showMessageDialog(this,
                    "✅ Proposal Submitted Successfully!\n\nProposal ID: " + proposal.getProposalID()
                            + "\nStatus: PENDING HOD REVIEW\n\nThe HOD will review it, then forward to Admin for final approval.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            titleField.setText(""); destField.setText("");
            objectivesField.setText(""); budgetField.setText("");
            refreshProposalsTable();
        });

        p.add(new JLabel("  Submit New Trip Proposal"), BorderLayout.NORTH);
        p.add(form, BorderLayout.CENTER);
        return p;
    }

    private JPanel makeProposalsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Proposal ID", "Title", "Destination", "Start", "End", "Budget (Rs.)", "Status"};
        proposalsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(proposalsModel));
        refreshProposalsTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);
        JButton refresh = makeButton("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshProposalsTable());
        btnPanel.add(refresh);

        p.add(new JLabel("  My Trip Proposals:"), BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshProposalsTable() {
        if (proposalsModel == null) return;
        proposalsModel.setRowCount(0);
        for (TripProposal p : ds.getProposalsByTeacher(teacher.getUserID())) {
            proposalsModel.addRow(new Object[]{
                    p.getProposalID(), p.getTripTitle(), p.getDestination(),
                    p.getStartDate(), p.getEndDate(),
                    String.format("%.0f", p.getBudgetEstimate()), p.getStatus()
            });
        }
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel l = new JLabel(label);
        l.setForeground(SUBTEXT);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(l, gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JTextField makeField(int width) {
        JTextField f = new JTextField();
        f.setPreferredSize(new Dimension(width, 32));
        f.setBackground(new Color(30, 30, 46));
        f.setForeground(TEXT);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return f;
    }

    private JTable styleTable(JTable table) {
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(88, 91, 112));
        table.setSelectionBackground(new Color(88, 91, 112));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(30, 30, 46));
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        return table;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(new Color(30, 30, 46));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 14, 6, 14));
        return btn;
    }

    private JPanel makeStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(new Color(24, 24, 37));
        p.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        JLabel l = new JLabel("Trip Management System v1.0  |  NUCES Peshawar");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(SUBTEXT);
        p.add(l);
        return p;
    }
}
