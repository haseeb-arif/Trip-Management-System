import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;

public class StudentDashboard extends JFrame {

    private Student student;
    private DataStore ds;
    private DefaultTableModel tripsModel;
    private DefaultTableModel myRegModel;

    private static final Color BG      = new Color(30, 30, 46);
    private static final Color PANEL   = new Color(49, 50, 68);
    private static final Color ACCENT  = new Color(166, 227, 161);
    private static final Color TEXT    = new Color(205, 214, 244);
    private static final Color SUBTEXT = new Color(147, 153, 178);
    private static final Color RED     = new Color(243, 139, 168);

    public StudentDashboard(Student student) {
        this.student = student;
        this.ds      = DataStore.getInstance();

        setTitle("TMS — Student Dashboard | " + student.getName());
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(makeHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("🗺️ Available Trips",    makeTripsPanel());
        tabs.addTab("📋 My Registrations",   makeMyRegPanel());
        tabs.addTab("👤 My Profile",          makeProfilePanel());

        root.add(tabs, BorderLayout.CENTER);
        root.add(makeStatusBar(), BorderLayout.SOUTH);
        add(root);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Student Dashboard — " + student.getName().toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JLabel info = new JLabel("Department: " + student.getDepartment()
                + "  |  CGPA: " + student.getCgpa()
                + "  |  ID: " + student.getStudentID());
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(SUBTEXT);

        JButton logout = makeButton("Logout", RED);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(PANEL);
        right.add(logout);

        p.add(title, BorderLayout.WEST);
        p.add(info,  BorderLayout.SOUTH);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Available Trips Tab ───────────────────────────────────────────────────
    private JPanel makeTripsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Trip ID", "Title", "Destination", "Dept", "Start", "End", "Seats Left", "Fee/Seat (Rs.)"};
        tripsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(tripsModel));
        refreshTripsTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);

        JButton refresh = makeButton("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshTripsTable());

        JButton register = makeButton("Register for Selected Trip", new Color(137, 180, 250));
        register.addActionListener(e -> doRegisterForTrip(table));

        btnPanel.add(refresh);
        btnPanel.add(register);

        p.add(new JLabel("  Approved Upcoming Trips:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshTripsTable() {
        if (tripsModel == null) return;
        tripsModel.setRowCount(0);
        for (Trip t : ds.getApprovedTrips()) {
            float feePerSeat = t.getMaxSeats() > 0
                    ? t.getBudgetCeiling() / t.getMaxSeats() : t.getBudgetCeiling();
            tripsModel.addRow(new Object[]{
                    t.getTripID(), t.getTitle(), t.getDestination(),
                    t.getAcademicDept(), t.getStartDate(), t.getEndDate(),
                    t.getSeatsLeft(), String.format("%.0f", feePerSeat)
            });
        }
    }

    private void doRegisterForTrip(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a trip first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tripID = (String) tripsModel.getValueAt(row, 0);
        Trip trip = ds.getTripByID(tripID);
        if (trip == null) return;

        // Already registered?
        if (ds.isStudentRegistered(student.getUserID(), tripID)) {
            JOptionPane.showMessageDialog(this, "You are already registered for this trip.", "Already Registered", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Seats?
        if (!trip.hasSeatsAvailable()) {
            JOptionPane.showMessageDialog(this, "No seats available for this trip.", "Full", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Eligibility check
        if (!student.verifyEligibility()) {
            JOptionPane.showMessageDialog(this,
                    "Eligibility check failed:\n" + student.getEligibilityReason(),
                    "Not Eligible", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Medical & Dietary info step
        JTextField medField  = new JTextField(student.getMedicalInfo());
        JTextField dietField = new JTextField(student.getDietaryInfo());
        JCheckBox  consent   = new JCheckBox("I have read the trip details and I give my consent to participate.");

        Object[] msg = {
            "Step 1 — Medical Information:", medField,
            "Step 2 — Dietary Requirements:", dietField,
            "Step 3 — Digital Consent:", consent
        };

        int result = JOptionPane.showConfirmDialog(this, msg,
                "Trip Registration — " + trip.getTitle(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;
        if (!consent.isSelected()) {
            JOptionPane.showMessageDialog(this, "You must sign the digital consent to register.", "Consent Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        student.setMedicalInfo(medField.getText().trim().isEmpty() ? "None" : medField.getText().trim());
        student.setDietaryInfo(dietField.getText().trim().isEmpty() ? "No restrictions" : dietField.getText().trim());

        // Calculate per-seat fee = total budget / max seats
        float feePerSeat = trip.getMaxSeats() > 0
                ? trip.getBudgetCeiling() / trip.getMaxSeats()
                : trip.getBudgetCeiling();

        // Payment step
        String[] methods = {"Credit/Debit Card", "EasyPaisa", "JazzCash", "Bank Transfer"};
        String method = (String) JOptionPane.showInputDialog(this,
                "Step 4 — Select Payment Method\n\n"
                + "Total Trip Budget : Rs. " + String.format("%.0f", trip.getBudgetCeiling()) + "\n"
                + "Total Seats       : " + trip.getMaxSeats() + "\n"
                + "─────────────────────────────\n"
                + "Your Fee (per seat): Rs. " + String.format("%.0f", feePerSeat),
                "Fee Payment", JOptionPane.PLAIN_MESSAGE, null, methods, methods[0]);

        if (method == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm payment of Rs. " + String.format("%.0f", feePerSeat)
                + "\nvia " + method + "?\n\n"
                + "Trip: " + trip.getTitle(),
                "Confirm Payment", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        // Process registration with per-seat fee
        Registration reg = new Registration(
                ds.nextRegistrationID(), student.getUserID(), tripID, feePerSeat);
        reg.setConsentSigned(true);
        reg.processPayment();
        ds.addRegistration(reg);
        trip.incrementSeats();

        JOptionPane.showMessageDialog(this,
                "✅ Registration Confirmed!\n\n"
                + "Registration ID  : " + reg.getRegID() + "\n"
                + "Trip             : " + trip.getTitle() + "\n"
                + "Destination      : " + trip.getDestination() + "\n"
                + "QR Code          : " + reg.getQrCode() + "\n"
                + "Amount Paid      : Rs. " + String.format("%.0f", reg.getAmountPaid()) + "\n"
                + "Payment Method   : " + method + "\n\n"
                + "A receipt has been sent to your email.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);

        refreshTripsTable();
        refreshMyRegTable();
    }

    // ── My Registrations Tab ─────────────────────────────────────────────────
    private JPanel makeMyRegPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Reg ID", "Trip ID", "Date", "Amount Paid (Rs.)", "Consent", "Status", "QR Code"};
        myRegModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styleTable(new JTable(myRegModel));
        refreshMyRegTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(BG);

        JButton refresh = makeButton("Refresh", ACCENT);
        refresh.addActionListener(e -> refreshMyRegTable());

        JButton cancel = makeButton("Cancel Registration", RED);
        cancel.addActionListener(e -> doCancelRegistration(table));

        btnPanel.add(refresh);
        btnPanel.add(cancel);

        p.add(new JLabel("  My Trip Registrations:"), BorderLayout.NORTH);
        p.add(scroll,   BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshMyRegTable() {
        if (myRegModel == null) return;
        myRegModel.setRowCount(0);
        for (Registration r : ds.getRegistrationsByStudent(student.getUserID())) {
            myRegModel.addRow(new Object[]{
                    r.getRegID(), r.getTripID(), r.getRegistrationDate(),
                    String.format("%.0f", r.getAmountPaid()),
                    r.isConsentSigned() ? "Yes" : "No",
                    r.getStatus(), r.getQrCode()
            });
        }
    }

    private void doCancelRegistration(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a registration to cancel.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = (String) myRegModel.getValueAt(row, 5);
        if (status.equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this, "Already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String regID  = (String) myRegModel.getValueAt(row, 0);
        String tripID = (String) myRegModel.getValueAt(row, 1);
        Trip trip = ds.getTripByID(tripID);

        // Find the registration to get what the student actually paid
        Registration foundReg = null;
        for (Registration r : ds.getRegistrationsByStudent(student.getUserID()))
            if (r.getRegID().equals(regID)) { foundReg = r; break; }

        float amountPaid  = foundReg != null ? foundReg.getAmountPaid() : 0f;
        float refundRate  = trip != null ? trip.calculateRefund(LocalDate.now()) : 0f;
        float refundAmt   = amountPaid * refundRate;
        String refundMsg  = String.format(
                "Amount Paid   : Rs. %.0f\n"
                + "Refund Rate   : %.0f%%\n"
                + "Refund Amount : Rs. %.0f\n\n"
                + "Policy: >7 days = 100%%, 3–7 days = 50%%, <3 days = 0%%",
                amountPaid, refundRate * 100, refundAmt);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel registration " + regID + "?\n" + refundMsg,
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        for (Registration r : ds.getRegistrationsByStudent(student.getUserID())) {
            if (r.getRegID().equals(regID)) {
                r.cancel();
                break;
            }
        }
        refreshMyRegTable();
        JOptionPane.showMessageDialog(this, "Registration cancelled.\n" + refundMsg, "Cancelled", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Profile Tab ──────────────────────────────────────────────────────────
    private JPanel makeProfilePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 6, 6, 6);
        g.gridwidth = 2;

        addProfileRow(card, g, 0, "Name:",       student.getName());
        addProfileRow(card, g, 1, "Email:",      student.getEmail());
        addProfileRow(card, g, 2, "Student ID:", student.getStudentID());
        addProfileRow(card, g, 3, "Department:", student.getDepartment());
        addProfileRow(card, g, 4, "CGPA:",       String.valueOf(student.getCgpa()));
        addProfileRow(card, g, 5, "Status:",     student.getAcademicStatus());
        addProfileRow(card, g, 6, "Medical:",    student.getMedicalInfo());
        addProfileRow(card, g, 7, "Dietary:",    student.getDietaryInfo());
        addProfileRow(card, g, 8, "Eligibility:", student.verifyEligibility() ? "✅ Eligible" : "❌ " + student.getEligibilityReason());

        p.add(card);
        return p;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints g, int row, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(SUBTEXT);
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        panel.add(l, g);

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        v.setForeground(TEXT);
        g.gridx = 1;
        panel.add(v, g);
    }

    // ── Shared Helpers ────────────────────────────────────────────────────────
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

    private JButton makeButton(String text, Color bg) {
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
