package application;

/**
 * The User class represents a user entity in the system.
 * It contains the user's details such as userName, password, and role.
 */
public class User {
	//private String name;
    private String userName;
    private String password;
    private String role;

    /**
     * Constructs a new User object with the specified username, password, and role.
     * 
     * @param userName The username of the user
     * @param password The password of the user
     * @param role The role of the user (e.g., admin, student, instructor)
     */
    public User(String userName, String password, String role) {
    	//this.name = name;
        this.userName = userName;
        this.password = password;
        this.role = role;
    }
    
    /**
     * Sets the role of the user.
     * 
     * @param role The new role to assign to the user
     */
    public void setRole(String role) {
    	this.role = role;
    }

    //public String getName() {return name;}
    /**
     * Gets the username of the user.
     * 
     * @return The username
     */
    public String getUserName() { return userName; }
    /**
     * Gets the password of the user.
     * 
     * @return The password
     */
    public String getPassword() { return password; }
    /**
     * Gets the role of the user.
     * 
     * @return The role
     */
    public String getRole() { return role; }
}
