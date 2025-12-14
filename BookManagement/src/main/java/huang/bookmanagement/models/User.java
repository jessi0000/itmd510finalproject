package huang.bookmanagement.models;

public class User {
    private int uid;
    private String username;
    private String password;
    private Boolean admin;

    public User(){}

    // for future registration
    public User(String username, String password, Boolean admin){
        this.username = username;
        this.password = password;
        this.admin = admin != null && admin;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }
}
