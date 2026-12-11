package libtrack.store;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import libtrack.model.Book;
import libtrack.model.Borrower;
import libtrack.model.Role;
import libtrack.model.Transaction;
import libtrack.model.User;

/**
 * Central in-memory database for LibTrack.
 *
 * Linear structures used here:
 *   ArrayList  - grows on demand, holds every book, borrower and transaction record.
 *   HashMap    - index that returns a book or borrower straight from its ID in
 *                average constant time instead of walking the whole list.
 *
 * Every write goes through this class so the two structures never fall out of sync.
 */
public class LibraryDatabase {

    private final ArrayList<Book> books = new ArrayList<>();
    private final HashMap<String, Book> bookIndex = new HashMap<>();

    private final ArrayList<Borrower> borrowers = new ArrayList<>();
    private final HashMap<String, Borrower> borrowerIndex = new HashMap<>();

    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final HashMap<String, User> accounts = new HashMap<>();

    private int transactionCounter = 0;

    public LibraryDatabase() {
        seedAccounts();
        seedBooks();
        seedSampleActivity();
    }

    /* ----------------------------------------------------------- accounts */

    private void seedAccounts() {
        addAccount(new User("admin", "admin123", "Library Administrator", Role.STAFF));
        addAccount(new User("staff", "staff123", "Library Staff", Role.STAFF));
        addAccount(new User("student", "student123", "CIT Student", Role.STUDENT));
    }

    private void addAccount(User user) {
        accounts.put(user.username().toLowerCase(), user);
    }

    /** Returns the matching account, or null when the credentials do not check out. */
    public User authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User user = accounts.get(username.trim().toLowerCase());
        if (user != null && user.password().equals(password)) {
            return user;
        }
        return null;
    }

    /* -------------------------------------------------------------- books */

    private void seedBooks() {
        addBook(new Book("B-1001", "Introduction to Algorithms", "Thomas H. Cormen", "Algorithms", true));
        addBook(new Book("B-1002", "Data Structures and Algorithms in Java", "Michael T. Goodrich", "Data Structures", true));
        addBook(new Book("B-1003", "Algorithms, 4th Edition", "Robert Sedgewick", "Algorithms", true));
        addBook(new Book("B-1004", "Clean Code", "Robert C. Martin", "Software Engineering", true));
        addBook(new Book("B-1005", "Database System Concepts", "Abraham Silberschatz", "Database", true));
        addBook(new Book("B-1006", "Head First Java", "Kathy Sierra", "Programming", true));
        addBook(new Book("B-1007", "Computer Networking: A Top-Down Approach", "James F. Kurose", "Networking", true));
        addBook(new Book("B-1008", "Operating System Concepts", "Abraham Silberschatz", "Operating Systems", true));
        addBook(new Book("B-1009", "Systems Analysis and Design", "Alan Dennis", "Information Systems", true));
        addBook(new Book("B-1010", "Software Engineering", "Ian Sommerville", "Software Engineering", true));
        addBook(new Book("B-1011", "Artificial Intelligence: A Modern Approach", "Stuart Russell", "Artificial Intelligence", true));
        addBook(new Book("B-1012", "Discrete Mathematics and Its Applications", "Kenneth H. Rosen", "Mathematics", true));
    }

    private void seedSampleActivity() {
        registerBorrower(new Borrower("2023-0451", "Aaron Dave C. Bismanos"));
        registerBorrower(new Borrower("2023-0812", "Remab P. Mag-usara"));
        registerBorrower(new Borrower("2023-0996", "Krystel Joy G. Silvano"));

        Transaction closed = borrowBook("B-1004", "2023-0451", "Aaron Dave C. Bismanos",
                LocalDate.now().minusDays(12));
        if (closed != null) {
            closed.setReturnDate(LocalDate.now().minusDays(4));
            Book book = findBook("B-1004");
            if (book != null) {
                book.setAvailable(true);
            }
        }
        borrowBook("B-1002", "2023-0812", "Remab P. Mag-usara", LocalDate.now().minusDays(3));
        borrowBook("B-1011", "2023-0996", "Krystel Joy G. Silvano", LocalDate.now().minusDays(1));
    }

    /** Adds a book. Throws IllegalArgumentException when the Book ID is already taken. */
    public void addBook(Book book) {
        if (bookIndex.containsKey(key(book.getBookId()))) {
            throw new IllegalArgumentException("Book ID " + book.getBookId() + " is already in use.");
        }
        books.add(book);
        bookIndex.put(key(book.getBookId()), book);
    }

    /** O(1) average lookup by Book ID, straight out of the HashMap index. */
    public Book findBook(String bookId) {
        if (bookId == null) {
            return null;
        }
        return bookIndex.get(key(bookId));
    }

    public void updateBook(String bookId, String title, String author, String category) {
        Book book = findBook(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID " + bookId + ".");
        }
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
    }

    /** Removes a book from both the list and the index. Borrowed copies cannot be deleted. */
    public void deleteBook(String bookId) {
        Book book = findBook(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID " + bookId + ".");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("This copy is currently borrowed. Record the return first.");
        }
        books.remove(book);
        bookIndex.remove(key(bookId));
    }

    /** A defensive copy, so panels can sort their own view without touching the master list. */
    public ArrayList<Book> getBooks() {
        return new ArrayList<>(books);
    }

    public int getTotalBooks() {
        return books.size();
    }

    public int getAvailableCount() {
        int count = 0;
        for (Book book : books) {
            if (book.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public int getBorrowedCount() {
        return books.size() - getAvailableCount();
    }

    /* ---------------------------------------------------------- borrowers */

    public void registerBorrower(Borrower borrower) {
        if (!borrowerIndex.containsKey(key(borrower.studentId()))) {
            borrowers.add(borrower);
            borrowerIndex.put(key(borrower.studentId()), borrower);
        }
    }

    public Borrower findBorrower(String studentId) {
        if (studentId == null) {
            return null;
        }
        return borrowerIndex.get(key(studentId));
    }

    public ArrayList<Borrower> getBorrowers() {
        return new ArrayList<>(borrowers);
    }

    /* ------------------------------------------------------- transactions */

    /** Lends a book out today and flips its status to Borrowed. */
    public Transaction borrowBook(String bookId, String studentId, String studentName) {
        return borrowBook(bookId, studentId, studentName, LocalDate.now());
    }

    public Transaction borrowBook(String bookId, String studentId, String studentName, LocalDate borrowDate) {
        Book book = findBook(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID " + bookId + ".");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is already borrowed.");
        }
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Enter the borrower's student ID.");
        }
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Enter the borrower's name.");
        }

        registerBorrower(new Borrower(studentId.trim(), studentName.trim()));
        book.setAvailable(false);

        Transaction transaction = new Transaction(nextTransactionId(), book.getBookId(), book.getTitle(),
                studentId.trim(), studentName.trim(), borrowDate);
        transactions.add(transaction);
        return transaction;
    }

    /** Closes the open transaction for this book and flips its status back to Available. */
    public Transaction returnBook(String bookId) {
        Book book = findBook(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID " + bookId + ".");
        }
        Transaction open = findOpenTransaction(bookId);
        if (open == null) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is not on loan right now.");
        }
        open.setReturnDate(LocalDate.now());
        book.setAvailable(true);
        return open;
    }

    /** Linear pass from the newest record backwards to find the loan still open for a book. */
    public Transaction findOpenTransaction(String bookId) {
        if (bookId == null) {
            return null;
        }
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction transaction = transactions.get(i);
            if (transaction.isOpen() && transaction.getBookId().equalsIgnoreCase(bookId.trim())) {
                return transaction;
            }
        }
        return null;
    }

    public ArrayList<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    /** Open loans only, newest first — what the lending desk needs on screen. */
    public ArrayList<Transaction> getOpenTransactions() {
        ArrayList<Transaction> open = new ArrayList<>();
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction transaction = transactions.get(i);
            if (transaction.isOpen()) {
                open.add(transaction);
            }
        }
        return open;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        ArrayList<Transaction> recent = new ArrayList<>();
        for (int i = transactions.size() - 1; i >= 0 && recent.size() < limit; i--) {
            recent.add(transactions.get(i));
        }
        return recent;
    }

    private String nextTransactionId() {
        transactionCounter++;
        return String.format("T-%04d", transactionCounter);
    }

    private String key(String id) {
        return id == null ? "" : id.trim().toLowerCase();
    }
}
