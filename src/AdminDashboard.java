import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;

public class AdminDashboard extends JFrame {

    private Admin admin;
    private DataStore ds;
    private DefaultTableModel pendingModel;
    private DefaultTableModel tripsModel;
    private DefaultTableModel usersModel;
    private DefaultTableModel allProposalsModel;

    private static final Color BG      = new Color(30, 30, 46);
    private static final Color PANEL   = new Color(49, 50, 68);
    private static final Color ACCENT  = new Color(137, 220, 235);
    private static final Color TEXT    = new Color(205, 214, 244);
    private static final Color SUBTEXT = new Color(147, 153, 178);
    private static final Color GREEN   = new Color(166, 227, 161);
    private static final Color RED     = new Color(243, 139, 168);
    private static final Color YELLOW  = new Color(249, 226, 175);

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        this.ds    = DataStore.getInstance();

        setTitle("TMS — Admin Dashboard | " + admin.getName());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(makeHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("⏳ Pending Admin Approval", makePendingPanel());
        tabs.addTab("✅ All Proposals",           makeAllProposalsPanel());
        tabs.addTab("🗺️ Manage Trips",            makeTripsPanel());
        tabs.addTab("👥 System Users",            makeUsersPanel());

        root.add(tabs, BorderLayout.CENTER);
        root.add(makeStatusBar(), BorderLayout.SOUTH);
        add(root);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Admin Dashboard — " + admin.getName().toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JLabel info = new JLabel("Admin ID: " + admin.getAdminID() + "  |  Full System Access");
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

    // ── Pending Admin Approval Tab ────────────────────────────────────────────
    private JPanel makePendingPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Proposal ID", "Title", "Destination", "Dept", "Teacher", "Start", "End", "Budget (Rs.)"};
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

        JButton approve = btn("✅ Approve & Create Trip", GREEN);
        approve.addActionListener(e -> doApprove(table));

        JButton reject = btn("❌ Reject", RED);
        reject.addActionListener(e -> doReject(table));

        btnPanel.add(refresh);
        btnPanel.add(approve);
        btnPanel.add(reject);

        p.add(new JLabel("  Proposals Awaiting Admin Approval (HOD-approved):"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshPendingTable() {
        if (pendingModel == null) return;
        pendingModel.setRowCount(0);
        for (TripProposal pr : ds.getPendingAdminProposals()) {
            pendingModel.addRow(new Object[]{
                    pr.getProposalID(), pr.getTripTitle(), pr.getDestination(),
                    pr.getDepartment(), pr.getSubmittedByName(),
                    pr.getStartDate(), pr.getEndDate(),
                    String.format("%.0f", pr.getBudgetEstimate())
            });
        }
    }

    private void doApprove(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a proposal first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        String propID = (String) pendingModel.getValueAt(row, 0);
        TripProposal found = null;
        for (TripProposal pr : ds.getAllProposals())
            if (pr.getProposalID().equals(propID)) { found = pr; break; }
        if (found == null) return;

        // Ask for max seats
        String seatsStr = JOptionPane.showInputDialog(this,
                "Enter maximum seats for this trip:", "Set Seat Capacity", JOptionPane.PLAIN_MESSAGE);
        if (seatsStr == null || seatsStr.trim().isEmpty()) return;

        int seats;
        try { seats = Integer.parseInt(seatsStr.trim()); }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create Trip from proposal
        Trip trip = new Trip(
                ds.nextTripID(), found.getTripTitle(), found.getDestination(),
                found.getStartDate(), found.getEndDate(),
                seats, found.getDepartment(), found.getBudgetEstimate(),
                found.getSubmittedByID());

        ds.addTrip(trip);
        found.setStatus("APPROVED");

        JOptionPane.showMessageDialog(this,
                "✅ Proposal Approved!\n\nTrip Created:\nID: " + trip.getTripID()
                + "\nTitle: " + trip.getTitle()
                + "\nSeats: " + seats
                + "\n\nTeacher and students can now see this trip.",
                "Trip Created", JOptionPane.INFORMATION_MESSAGE);

        refreshPendingTable();
        refreshAllProposalsTable();
        refreshTripsTable();
    }

    private void doReject(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a proposal first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        String propID = (String) pendingModel.getValueAt(row, 0);
        String reason = JOptionPane.showInputDialog(this, "Rejection reason:", "Reject Proposal", JOptionPane.PLAIN_MESSAGE);
        if (reason == null || reason.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Reason is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (TripProposal pr : ds.getAllProposals()) {
            if (pr.getProposalID().equals(propID)) {
                pr.setStatus("REJECTED");
                pr.setRejectionReason(reason.trim());
                break;
            }
        }
        refreshPendingTable();
        refreshAllProposalsTable();
        JOptionPane.showMessageDialog(this, "Proposal rejected.", "Rejected", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── All Proposals Tab ─────────────────────────────────────────────────────
    private JPanel makeAllProposalsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Proposal ID", "Title", "Dept", "Teacher", "Start", "End", "Budget (Rs.)", "Status"};
        allProposalsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(allProposalsModel));
        refreshAllProposalsTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);
        JButton refresh = btn("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshAllProposalsTable());
        btnPanel.add(refresh);

        p.add(new JLabel("  All Trip Proposals (System-Wide):"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshAllProposalsTable() {
        if (allProposalsModel == null) return;
        allProposalsModel.setRowCount(0);
        for (TripProposal pr : ds.getAllProposals()) {
            allProposalsModel.addRow(new Object[]{
                    pr.getProposalID(), pr.getTripTitle(), pr.getDepartment(),
                    pr.getSubmittedByName(), pr.getStartDate(), pr.getEndDate(),
                    String.format("%.0f", pr.getBudgetEstimate()), pr.getStatus()
            });
        }
    }

    // ── Manage Trips Tab ──────────────────────────────────────────────────────
    private JPanel makeTripsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Trip ID", "Title", "Destination", "Dept", "Start", "End", "Seats", "Registered", "Status"};
        tripsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(tripsModel));
        refreshTripsTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);

        JButton refresh = btn("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshTripsTable());

        JButton cancel = btn("Cancel Trip", RED);
        cancel.addActionListener(e -> doCancelTrip(table));

        JButton complete = btn("Mark Completed", YELLOW);
        complete.addActionListener(e -> doMarkCompleted(table));

        btnPanel.add(refresh);
        btnPanel.add(cancel);
        btnPanel.add(complete);

        p.add(new JLabel("  All System Trips:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshTripsTable() {
        if (tripsModel == null) return;
        tripsModel.setRowCount(0);
        for (Trip t : ds.getAllTrips()) {
            tripsModel.addRow(new Object[]{
                    t.getTripID(), t.getTitle(), t.getDestination(), t.getAcademicDept(),
                    t.getStartDate(), t.getEndDate(),
                    t.getMaxSeats(), t.getRegisteredSeats(), t.getStatus()
            });
        }
    }

    private void doCancelTrip(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a trip.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        String tripID = (String) tripsModel.getValueAt(row, 0);
        String status = (String) tripsModel.getValueAt(row, 8);
        if (status.equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this, "Already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel trip " + tripID + "?\nRefunds will be processed per policy.\n"
                + "All registered students will be notified.",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        Trip trip = ds.getTripByID(tripID);
        if (trip != null) {
            trip.cancel();
            // Cancel all registrations for this trip
            for (Registration r : ds.getRegistrationsByTrip(tripID)) {
                if (!r.getStatus().equals("CANCELLED")) r.cancel();
            }
        }

        refreshTripsTable();
        JOptionPane.showMessageDialog(this,
                "Trip cancelled. All participants notified. Refunds processing per policy.",
                "Trip Cancelled", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doMarkCompleted(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a trip.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String tripID = (String) tripsModel.getValueAt(row, 0);
        Trip trip = ds.getTripByID(tripID);
        if (trip != null) trip.setStatus("COMPLETED");
        refreshTripsTable();
        JOptionPane.showMessageDialog(this, "Trip marked as COMPLETED.", "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Users Tab ─────────────────────────────────────────────────────────────
    private JPanel makeUsersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"User ID", "Name", "Email", "Role"};
        usersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(usersModel));
        refreshUsersTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);
        JButton refresh = btn("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshUsersTable());
        btnPanel.add(refresh);

        p.add(new JLabel("  All Registered System Users:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshUsersTable() {
        if (usersModel == null) return;
        usersModel.setRowCount(0);
        for (User u : ds.getAllUsers()) {
            usersModel.addRow(new Object[]{ u.getUserID(), u.getName(), u.getEmail(), u.getRole() });
        }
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
