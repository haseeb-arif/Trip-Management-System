public class Student extends User {
    private String studentID;
    private float  cgpa;
    private String department;
    private String academicStatus; // GOOD_STANDING, PROBATION, SUSPENDED
    private boolean feesCleared;
    private String medicalInfo;
    private String dietaryInfo;

    public Student(String userID, String email, String password,
                   String studentID, float cgpa, String department) {
        super(userID, email, password, "STUDENT");
        this.studentID     = studentID;
        this.cgpa          = cgpa;
        this.department    = department;
        this.academicStatus = "GOOD_STANDING";
        this.feesCleared   = true;
        this.medicalInfo   = "None";
        this.dietaryInfo   = "No restrictions";
    }

    public boolean verifyEligibility() {
        return cgpa >= 2.0f
            && !academicStatus.equals("SUSPENDED")
            && !academicStatus.equals("PROBATION")
            && feesCleared;
    }

    public String getEligibilityReason() {
        if (cgpa < 2.0f)                         return "CGPA below minimum (2.0 required, yours: " + cgpa + ")";
        if (academicStatus.equals("SUSPENDED"))  return "Account suspended — academic suspension active";
        if (academicStatus.equals("PROBATION"))  return "Account on disciplinary probation";
        if (!feesCleared)                        return "Outstanding university fees must be cleared";
        return "Eligible";
    }

    // Getters
    public String getStudentID()     { return studentID; }
    public float  getCgpa()          { return cgpa; }
    public String getDepartment()    { return department; }
    public String getAcademicStatus(){ return academicStatus; }
    public boolean isFeesCleared()   { return feesCleared; }
    public String getMedicalInfo()   { return medicalInfo; }
    public String getDietaryInfo()   { return dietaryInfo; }

    // Setters
    public void setCgpa(float c)             { cgpa = c; }
    public void setAcademicStatus(String s)  { academicStatus = s; }
    public void setFeesCleared(boolean f)    { feesCleared = f; }
    public void setMedicalInfo(String m)     { medicalInfo = m; }
    public void setDietaryInfo(String d)     { dietaryInfo = d; }
}
