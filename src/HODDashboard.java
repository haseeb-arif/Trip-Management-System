import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class HODDashboard extends JFrame {

    private HOD hod;
    private DataStore ds;
    private DefaultTableModel pendingModel;
    private DefaultTableModel allModel;

    private static final Color BG      = new Color(30, 30, 46);
    private static final Color PANEL   = new Color(49, 50, 68);
    private static final Color ACCENT  = new Color(203, 166, 247);
    private static final Color TEXT    = new Color(205, 214, 244);
    private static final Color SUBTEXT = new Color(147, 153, 178);
    private static final Color GREEN   = new Color(166, 227, 161);
    private static final Color RED     = new Color(243, 139, 168);

    public HODDashboard(HOD hod) {
        this.hod = hod;
        this.ds  = DataStore.getInstance();

        setTitle("TMS — HOD Dashboard | " + hod.getName());
        setSize(1000, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(makeHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("⏳ Pending Approval",   makePendingPanel());
        tabs.addTab("📄 All Dept. Proposals", makeAllPanel());
        tabs.addTab("✅ Approved Trips",      makeTripsPanel());

        root.add(tabs, BorderLayout.CENTER);
        root.add(makeStatusBar(), BorderLayout.SOUTH);
        add(root);
    }

    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("HOD Dashboard — " + hod.getName().toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JLabel info = new JLabel("Department: " + hod.getDepartment() + "  |  ID: " + hod.getEmployeeID());
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(SUBTEXT);

        JButton logout = btn("Logout", RED);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(PANEL);
        right.add(logout);

        p.add(title, BorderLayout.WEST);
        p.add(info,  BorderLayout.SOUTH);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Pending Proposals Tab ─────────────────────────────────────────────────
    private JPanel makePendingPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Proposal ID", "Title", "Destination", "Submitted By", "Start", "End", "Budget (Rs.)", "Objectives"};
        pendingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(pendingModel));
        refreshPendingTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);

        JButton refresh = btn("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshPendingTable());

        JButton approve = btn("✅ Approve — Forward to Admin", GREEN);
        approve.addActionListener(e -> doDecision(table, "APPROVED_HOD"));

        JButton reject = btn("❌ Reject", RED);
        reject.addActionListener(e -> doDecision(table, "REJECTED"));

        btnPanel.add(refresh);
        btnPanel.add(approve);
        btnPanel.add(reject);

        p.add(new JLabel("  Proposals Pending Your Approval:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshPendingTable() {
        if (pendingModel == null) return;
        pendingModel.setRowCount(0);
        for (TripProposal pr : ds.getPendingHODProposals(hod.getDepartment())) {
            pendingModel.addRow(new Object[]{
                    pr.getProposalID(), pr.getTripTitle(), pr.getDestination(),
                    pr.getSubmittedByName(), pr.getStartDate(), pr.getEndDate(),
                    String.format("%.0f", pr.getBudgetEstimate()), pr.getObjectives()
            });
        }
    }

    private void doDecision(JTable table, String decision) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a proposal first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String propID = (String) pendingModel.getValueAt(row, 0);
        TripProposal found = null;
        for (TripProposal pr : ds.getAllProposals())
            if (pr.getProposalID().equals(propID)) { found = pr; break; }
        if (found == null) return;

        if (decision.equals("REJECTED")) {
            String reason = JOptionPane.showInputDialog(this, "Enter rejection reason:", "Rejection Reason", JOptionPane.PLAIN_MESSAGE);
            if (reason == null || reason.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Rejection reason is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            found.setRejectionReason(reason.trim());
            found.setStatus("REJECTED");
            JOptionPane.showMessageDialog(this, "Proposal rejected.\nReason recorded.", "Rejected", JOptionPane.INFORMATION_MESSAGE);
        } else {
            found.setStatus("PENDING_ADMIN");
            JOptionPane.showMessageDialog(this,
                    "Proposal approved by HOD!\nForwarded to Admin for final approval.",
                    "Approved", JOptionPane.INFORMATION_MESSAGE);
        }
        refreshPendingTable();
        refreshAllTable();
    }

    // ── All Proposals Tab ─────────────────────────────────────────────────────
    private JPanel makeAllPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Proposal ID", "Title", "Submitted By", "Start", "End", "Budget (Rs.)", "Status"};
        allModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(allModel));
        refreshAllTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);
        JButton refresh = btn("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshAllTable());
        btnPanel.add(refresh);

        p.add(new JLabel("  All Department Proposals:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshAllTable() {
        if (allModel == null) return;
        allModel.setRowCount(0);
        for (TripProposal pr : ds.getAllProposals()) {
            if (pr.getDepartment().equals(hod.getDepartment())) {
                allModel.addRow(new Object[]{
                        pr.getProposalID(), pr.getTripTitle(), pr.getSubmittedByName(),
                        pr.getStartDate(), pr.getEndDate(),
                        String.format("%.0f", pr.getBudgetEstimate()), pr.getStatus()
                });
            }
        }
    }

    // ── Approved Trips Tab ────────────────────────────────────────────────────
    private JPanel makeTripsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Trip ID", "Title", "Destination", "Start", "End", "Seats Left", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(model));

        for (Trip t : ds.getAllTrips()) {
            if (t.getAcademicDept().equals(hod.getDepartment())) {
                model.addRow(new Object[]{
                        t.getTripID(), t.getTitle(), t.getDestination(),
                        t.getStartDate(), t.getEndDate(), t.getSeatsLeft(), t.getStatus()
                });
            }
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        p.add(new JLabel("  Approved Trips — " + hod.getDepartment() + ":"), BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JTable styleTable(JTable t) {
        t.setBackground(PANEL);
        t.setForeground(TEXT);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.setGridColor(new Color(88, 91, 112));
        t.setSelectionBackground(new Color(88, 91, 112));
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(30, 30, 46));
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        return t;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(new Color(30, 30, 46));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 14, 6, 14));
        return b;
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
