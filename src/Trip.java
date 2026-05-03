import java.time.LocalDate;

public class Trip {
    private String tripID;
    private String title;
    private String destination;
    private String status; // APPROVED, ACTIVE, COMPLETED, CANCELLED
    private int maxSeats;
    private int registeredSeats;
    private LocalDate startDate;
    private LocalDate endDate;
    private String academicDept;
    private float budgetCeiling;
    private String teacherID;

    public Trip(String tripID, String title, String destination,
                LocalDate startDate, LocalDate endDate,
                int maxSeats, String academicDept, float budgetCeiling, String teacherID) {
        this.tripID          = tripID;
        this.title           = title;
        this.destination     = destination;
        this.startDate       = startDate;
        this.endDate         = endDate;
        this.maxSeats        = maxSeats;
        this.registeredSeats = 0;
        this.academicDept    = academicDept;
        this.budgetCeiling   = budgetCeiling;
        this.teacherID       = teacherID;
        this.status          = "APPROVED";
    }

    public boolean hasSeatsAvailable() { return registeredSeats < maxSeats; }
    public int getSeatsLeft()          { return maxSeats - registeredSeats; }
    public void incrementSeats()       { if (hasSeatsAvailable()) registeredSeats++; }
    public void cancel()               { this.status = "CANCELLED"; }

    public float calculateRefund(LocalDate cancelDate) {
        long daysUntilTrip = cancelDate.until(startDate).getDays();
        if (daysUntilTrip > 7) return 1.0f;
        if (daysUntilTrip >= 3) return 0.5f;
        return 0.0f;
    }

    // Getters
    public String getTripID()         { return tripID; }
    public String getTitle()          { return title; }
    public String getDestination()    { return destination; }
    public String getStatus()         { return status; }
    public int getMaxSeats()          { return maxSeats; }
    public int getRegisteredSeats()   { return registeredSeats; }
    public LocalDate getStartDate()   { return startDate; }
    public LocalDate getEndDate()     { return endDate; }
    public String getAcademicDept()   { return academicDept; }
    public float getBudgetCeiling()   { return budgetCeiling; }
    public String getTeacherID()      { return teacherID; }
    public void setStatus(String s)   { this.status = s; }
}
