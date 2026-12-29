package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; Abstract base for every account in the system.
 * Holds the common identity fields and forces each concrete role to
 * declare its role name through the abstract {@link #getRole()} method.
 * This is the root of the inheritance + polymorphism demonstration:
 * the four concrete subclasses each override {@code getRole()}.
 */
public abstract class User {

    private final String userId;
    private final String name;
    private final String email;

    protected User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    /** Polymorphic role label, e.g. "Student", "Coordinator". */
    public abstract String getRole();

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return getRole() + ": " + name + " (" + userId + ")";
    }
}
