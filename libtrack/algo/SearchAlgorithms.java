package libtrack.algo;

import java.util.ArrayList;
import java.util.List;

import libtrack.model.Book;
import libtrack.model.Transaction;

/**
 * Linear search, written out by hand rather than delegated to a library call.
 *
 * Pseudocode:
 *   LINEAR-SEARCH(records, query, field)
 *     matches <- empty list
 *     needle  <- lowercase(trim(query))
 *     for i <- 0 to length(records) - 1
 *         haystack <- lowercase(field value of records[i])
 *         if haystack contains needle
 *             append records[i] to matches
 *     return matches
 *
 * Time complexity:  O(n) worst case, O(n) average (every record is inspected once).
 * Space complexity: O(k) for the k records that matched.
 */
public final class SearchAlgorithms {

    public static final String FIELD_ALL = "All fields";
    public static final String FIELD_ID = "Book ID";
    public static final String FIELD_TITLE = "Title";
    public static final String FIELD_AUTHOR = "Author";
    public static final String FIELD_CATEGORY = "Category";

    private SearchAlgorithms() {
    }

    /** Case-insensitive substring match, so "harry potter" finds "Harry Potter". */
    public static boolean containsIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null) {
            return false;
        }
        return haystack.toLowerCase().contains(needle.toLowerCase());
    }

    /** Walks the book list one record at a time and collects every case-insensitive match. */
    public static ArrayList<Book> searchBooks(List<Book> books, String query, String field) {
        ArrayList<Book> matches = new ArrayList<>();
        if (books == null) {
            return matches;
        }
        String needle = query == null ? "" : query.trim();
        if (needle.isEmpty()) {
            matches.addAll(books);
            return matches;
        }

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (fieldMatches(book, needle, field)) {
                matches.add(book);
            }
        }
        return matches;
    }

    private static boolean fieldMatches(Book book, String needle, String field) {
        if (FIELD_ID.equals(field)) {
            return containsIgnoreCase(book.getBookId(), needle);
        }
        if (FIELD_TITLE.equals(field)) {
            return containsIgnoreCase(book.getTitle(), needle);
        }
        if (FIELD_AUTHOR.equals(field)) {
            return containsIgnoreCase(book.getAuthor(), needle);
        }
        if (FIELD_CATEGORY.equals(field)) {
            return containsIgnoreCase(book.getCategory(), needle);
        }
        return containsIgnoreCase(book.getBookId(), needle)
                || containsIgnoreCase(book.getTitle(), needle)
                || containsIgnoreCase(book.getAuthor(), needle)
                || containsIgnoreCase(book.getCategory(), needle);
    }

    /** Same linear pass over the borrowing history, used by the transaction log filter. */
    public static ArrayList<Transaction> searchTransactions(List<Transaction> transactions, String query) {
        ArrayList<Transaction> matches = new ArrayList<>();
        if (transactions == null) {
            return matches;
        }
        String needle = query == null ? "" : query.trim();
        if (needle.isEmpty()) {
            matches.addAll(transactions);
            return matches;
        }

        for (int i = 0; i < transactions.size(); i++) {
            Transaction transaction = transactions.get(i);
            if (containsIgnoreCase(transaction.getTransactionId(), needle)
                    || containsIgnoreCase(transaction.getBookId(), needle)
                    || containsIgnoreCase(transaction.getBookTitle(), needle)
                    || containsIgnoreCase(transaction.getStudentId(), needle)
                    || containsIgnoreCase(transaction.getStudentName(), needle)) {
                matches.add(transaction);
            }
        }
        return matches;
    }
}
