package libtrack.model;

/**
 * A single physical book held by the UNO-Recoletos Library.
 * Availability flips automatically whenever the book is lent out or returned.
 */
public class Book {

    private final String bookId;
    private String title;
    private String author;
    private String category;
    private boolean available;

    public Book(String bookId, String title, String author, String category, boolean available) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.available = available;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /** Human readable status used all over the interface: Available or Borrowed. */
    public String getStatus() {
        return available ? "Available" : "Borrowed";
    }

    @Override
    public String toString() {
        return bookId + " - " + title;
    }
}
