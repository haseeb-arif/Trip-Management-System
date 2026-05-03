public class Teacher extends User {
    private String employeeID;
    private String department;
    private String designation;

    public Teacher(String userID, String email, String password,
                   String employeeID, String department, String designation) {
        super(userID, email, password, "TEACHER");
        this.employeeID  = employeeID;
        this.department  = department;
        this.designation = designation;
    }

    public String getEmployeeID()  { return employeeID; }
    public String getDepartment()  { return department; }
    public String getDesignation() { return designation; }
}
