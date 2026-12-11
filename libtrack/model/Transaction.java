package libtrack.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * One borrowing activity. A transaction is created when a book is lent out and
 * closed when the same copy comes back, which is what gives LibTrack its history.
 */
public class Transaction {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final String transactionId;
    private final String bookId;
    private final String bookTitle;
    private final String studentId;
    private final String studentName;
    private final LocalDate borrowDate;
    private LocalDate returnDate;

    public Transaction(String transactionId, String bookId, String bookTitle,
                       String studentId, String studentName, LocalDate borrowDate) {
        this.transactionId = transactionId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.studentId = studentId;
        this.studentName = studentName;
        this.borrowDate = borrowDate;
        this.returnDate = null;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public String getStatus() {
        return isOpen() ? "Borrowed" : "Returned";
    }

    public String getBorrowDateText() {
        return borrowDate.format(FORMAT);
    }

    public String getReturnDateText() {
        return returnDate == null ? "—" : returnDate.format(FORMAT);
    }
}
