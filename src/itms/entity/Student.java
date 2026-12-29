package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; Student account. Extends {@link User} and overrides
 * {@link #getRole()} to return "Student" (polymorphism).
 */
public class Student extends User {

    private final String studentId;
    private final String programme;

    public Student(String userId, String name, String email,
                   String studentId, String programme) {
        super(userId, name, email);
        this.studentId = studentId;
        this.programme = programme;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public String getStudentId() {
        return studentId;
    }

    public String getProgramme() {
        return programme;
    }
}
