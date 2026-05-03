public class HOD extends User {
    private String employeeID;
    private String department;

    public HOD(String userID, String email, String password,
               String employeeID, String department) {
        super(userID, email, password, "HOD");
        this.employeeID = employeeID;
        this.department = department;
    }

    public String getEmployeeID() { return employeeID; }
    public String getDepartment() { return department; }
}
