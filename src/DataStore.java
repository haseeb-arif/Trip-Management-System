import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DataStore {

    // ── Singleton ──────────────────────────────────────────────────────────────
    private static DataStore instance;
    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ── Collections ───────────────────────────────────────────────────────────
    private final List<User>         users         = new ArrayList<>();
    private final List<Trip>         trips         = new ArrayList<>();
    private final List<TripProposal> proposals     = new ArrayList<>();
    private final List<Registration> registrations = new ArrayList<>();

    private int proposalCounter    = 1000;
    private int tripCounter        = 100;
    private int registrationCounter = 500;

    // ── Constructor — seed demo data ──────────────────────────────────────────
    private DataStore() {
        seedData();
    }

    private void seedData() {
        // Users
        users.add(new Admin("U001", "admin@nu.edu.pk",     "Admin@123",   "ADM-001"));
        users.add(new HOD  ("U002", "hod.cs@nu.edu.pk",   "Hod@1234",    "EMP-002", "Computer Science"));
        users.add(new Teacher("U003","teacher@nu.edu.pk",  "Teacher@123", "EMP-003", "Computer Science", "Assistant Professor"));
        users.add(new Student("U004","student@nu.edu.pk",  "Student@123", "STU-004", 3.2f, "Computer Science"));
        users.add(new Student("U005","ali@nu.edu.pk",      "Ali@12345",   "STU-005", 2.8f, "Computer Science"));

        // One sample approved trip
        Trip t = new Trip("TMS-100", "Nathia Gali Educational Trip",
                "Nathia Gali, KPK",
                LocalDate.of(2025, 8, 10), LocalDate.of(2025, 8, 13),
                30, "Computer Science", 85000f, "U003");
        trips.add(t);
    }

    // ── ID generators ─────────────────────────────────────────────────────────
    public String nextProposalID()    { return "PROP-" + (++proposalCounter); }
    public String nextTripID()        { return "TMS-"  + (++tripCounter); }
    public String nextRegistrationID(){ return "REG-"  + (++registrationCounter); }

    // ── User operations ───────────────────────────────────────────────────────
    public User authenticate(String email, String password) {
        for (User u : users)
            if (u.login(email, password)) return u;
        return null;
    }

    public boolean emailExists(String email) {
        for (User u : users)
            if (u.getEmail().equalsIgnoreCase(email)) return true;
        return false;
    }

    public void addUser(User u) { users.add(u); }

    public List<User> getAllUsers() { return Collections.unmodifiableList(users); }

    // ── Trip operations ───────────────────────────────────────────────────────
    public List<Trip> getAllTrips() { return Collections.unmodifiableList(trips); }

    public List<Trip> getApprovedTrips() {
        return trips.stream()
                .filter(t -> t.getStatus().equals("APPROVED"))
                .collect(Collectors.toList());
    }

    public Trip getTripByID(String id) {
        return trips.stream().filter(t -> t.getTripID().equals(id)).findFirst().orElse(null);
    }

    public void addTrip(Trip t) { trips.add(t); }

    // ── Proposal operations ───────────────────────────────────────────────────
    public List<TripProposal> getAllProposals() { return Collections.unmodifiableList(proposals); }

    public List<TripProposal> getProposalsByTeacher(String teacherID) {
        return proposals.stream()
                .filter(p -> p.getSubmittedByID().equals(teacherID))
                .collect(Collectors.toList());
    }

    public List<TripProposal> getPendingHODProposals(String department) {
        return proposals.stream()
                .filter(p -> p.getStatus().equals("PENDING_HOD")
                          && p.getDepartment().equals(department))
                .collect(Collectors.toList());
    }

    public List<TripProposal> getPendingAdminProposals() {
        return proposals.stream()
                .filter(p -> p.getStatus().equals("PENDING_ADMIN"))
                .collect(Collectors.toList());
    }

    public void addProposal(TripProposal p) { proposals.add(p); }

    // ── Registration operations ───────────────────────────────────────────────
    public List<Registration> getAllRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    public List<Registration> getRegistrationsByStudent(String studentID) {
        return registrations.stream()
                .filter(r -> r.getStudentID().equals(studentID))
                .collect(Collectors.toList());
    }

    public List<Registration> getRegistrationsByTrip(String tripID) {
        return registrations.stream()
                .filter(r -> r.getTripID().equals(tripID))
                .collect(Collectors.toList());
    }

    public boolean isStudentRegistered(String studentID, String tripID) {
        return registrations.stream()
                .anyMatch(r -> r.getStudentID().equals(studentID)
                            && r.getTripID().equals(tripID)
                            && !r.getStatus().equals("CANCELLED"));
    }

    public void addRegistration(Registration r) { registrations.add(r); }
}
