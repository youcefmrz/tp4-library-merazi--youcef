package library.model;

public class TeacherMember extends Member {
    private final String department;

    public TeacherMember(String memberNumber, String name, String email, String department) {
        super(memberNumber, name, email);
        if (department == null || department.isBlank())
            throw new IllegalArgumentException("Department cannot be blank");
        this.department = department;
    }

    public String getDepartment() { return department; }
    @Override public int maxLoans() { return 10; }
}
