public abstract class User {
    protected String userID;
    protected String officialEmail;
    protected String password;
    protected String role;

    public User(String userID, String email, String password, String role) {
        this.userID = userID;
        this.officialEmail = email;
        this.password = password;
        this.role = role;
    }

    public boolean login(String email, String pass) {
        return this.officialEmail.equals(email) && this.password.equals(pass);
    }

    public void logout() {}

    public String getUserID()     { return userID; }
    public String getEmail()      { return officialEmail; }
    public String getRole()       { return role; }
    public String getPassword()   { return password; }
    public String getName()       { return officialEmail.split("@")[0]; }
}
