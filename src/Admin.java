public class Admin extends User {
    private String adminID;

    public Admin(String userID, String email, String password, String adminID) {
        super(userID, email, password, "ADMIN");
        this.adminID = adminID;
    }

    public String getAdminID() { return adminID; }
}
