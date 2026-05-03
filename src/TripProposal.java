import java.time.LocalDate;

public class TripProposal {
    private String proposalID;
    private String tripTitle;
    private String destination;
    private String status; // PENDING_HOD, PENDING_ADMIN, APPROVED, REJECTED
    private LocalDate startDate;
    private LocalDate endDate;
    private float budgetEstimate;
    private String submittedByID; // Teacher userID
    private String submittedByName;
    private String department;
    private String rejectionReason;
    private String objectives;

    public TripProposal(String proposalID, String tripTitle, String destination,
                        LocalDate startDate, LocalDate endDate, float budgetEstimate,
                        String submittedByID, String submittedByName, String department, String objectives) {
        this.proposalID     = proposalID;
        this.tripTitle      = tripTitle;
        this.destination    = destination;
        this.startDate      = startDate;
        this.endDate        = endDate;
        this.budgetEstimate = budgetEstimate;
        this.submittedByID  = submittedByID;
        this.submittedByName = submittedByName;
        this.department     = department;
        this.objectives     = objectives;
        this.status         = "PENDING_HOD";
    }

    public void submitForApproval() { this.status = "PENDING_HOD"; }

    // Getters
    public String getProposalID()     { return proposalID; }
    public String getTripTitle()      { return tripTitle; }
    public String getDestination()    { return destination; }
    public String getStatus()         { return status; }
    public LocalDate getStartDate()   { return startDate; }
    public LocalDate getEndDate()     { return endDate; }
    public float getBudgetEstimate()  { return budgetEstimate; }
    public String getSubmittedByID()  { return submittedByID; }
    public String getSubmittedByName(){ return submittedByName; }
    public String getDepartment()     { return department; }
    public String getRejectionReason(){ return rejectionReason; }
    public String getObjectives()     { return objectives; }

    // Setters
    public void setStatus(String status)           { this.status = status; }
    public void setRejectionReason(String reason)  { this.rejectionReason = reason; }
}
