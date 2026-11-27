package library.model;

public class StudentMember extends Member {
    private final String level;

    public StudentMember(String memberNumber, String name, String email, String level) {
        super(memberNumber, name, email);
        if (level == null || level.isBlank()) throw new IllegalArgumentException("Level cannot be blank");
        this.level = level;
    }

    public String getLevel() { return level; }
    @Override public int maxLoans() { return 5; }
}
