package libtrack.model;

/**
 * A CIT student who borrows books. Immutable, so it is declared as a Java record.
 * The student ID is the key used by the HashMap index in LibraryDatabase.
 */
public record Borrower(String studentId, String name) {

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
