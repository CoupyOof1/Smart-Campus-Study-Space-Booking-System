public class StudentAccount extends Account {
    public StudentAccount(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() {
        return "Student";
    }
}
