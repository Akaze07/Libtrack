package libtrack.model;

/** A login account. Staff accounts may manage records; student accounts are read-only. */
public record User(String username, String password, String displayName, Role role) {

    public boolean isStaff() {
        return role == Role.STAFF;
    }
}
