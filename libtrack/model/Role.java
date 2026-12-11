package libtrack.model;

/** The two kinds of people who sign in to LibTrack. */
public enum Role {
    STAFF("Library staff"),
    STUDENT("CIT student");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

