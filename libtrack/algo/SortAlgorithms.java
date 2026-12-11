package libtrack.algo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import libtrack.model.Book;
import libtrack.model.Transaction;

/**
 * Insertion sort, written out by hand and made generic so the same routine
 * sorts books and transactions.
 *
 * Pseudocode:
 *   INSERTION-SORT(A, compare)
 *     for j <- 1 to length(A) - 1
 *         key <- A[j]
 *         i   <- j - 1
 *         while i >= 0 and compare(A[i], key) > 0
 *             A[i + 1] <- A[i]
 *             i <- i - 1
 *         A[i + 1] <- key
 *
 * Time complexity:  O(n) best case (already sorted), O(n^2) average and worst case.
 * Space complexity: O(1) extra — the shifting happens in place inside the list.
 */
public final class SortAlgorithms {

    public static final String KEY_ID = "Book ID";
    public static final String KEY_TITLE = "Title";
    public static final String KEY_AUTHOR = "Author";
    public static final String KEY_CATEGORY = "Category";
    public static final String KEY_AVAILABILITY = "Availability";

    private SortAlgorithms() {
    }

    /** In-place insertion sort over any list, driven by the comparator passed in. */
    public static <T> void insertionSort(List<T> items, Comparator<T> comparator) {
        if (items == null || items.size() < 2) {
            return;
        }
        for (int j = 1; j < items.size(); j++) {
            T key = items.get(j);
            int i = j - 1;
            while (i >= 0 && comparator.compare(items.get(i), key) > 0) {
                items.set(i + 1, items.get(i));
                i--;
            }
            items.set(i + 1, key);
        }
    }

    /** Returns a sorted copy of the books, ordered by the chosen column. */
    public static ArrayList<Book> sortBooks(List<Book> books, String sortKey) {
        ArrayList<Book> copy = new ArrayList<>(books);
        insertionSort(copy, bookComparator(sortKey));
        return copy;
    }

    private static Comparator<Book> bookComparator(String sortKey) {
        if (KEY_ID.equals(sortKey)) {
            return (a, b) -> compareIgnoreCase(a.getBookId(), b.getBookId());
        }
        if (KEY_AUTHOR.equals(sortKey)) {
            return (a, b) -> tieBreak(compareIgnoreCase(a.getAuthor(), b.getAuthor()), a, b);
        }
        if (KEY_CATEGORY.equals(sortKey)) {
            return (a, b) -> tieBreak(compareIgnoreCase(a.getCategory(), b.getCategory()), a, b);
        }
        if (KEY_AVAILABILITY.equals(sortKey)) {
            return (a, b) -> tieBreak(compareIgnoreCase(a.getStatus(), b.getStatus()), a, b);
        }
        return (a, b) -> compareIgnoreCase(a.getTitle(), b.getTitle());
    }

    /** Equal keys keep a predictable order by falling back to the title. */
    private static int tieBreak(int result, Book a, Book b) {
        return result != 0 ? result : compareIgnoreCase(a.getTitle(), b.getTitle());
    }

    /** The case-insensitive string comparison every sort in LibTrack relies on. */
    public static int compareIgnoreCase(String left, String right) {
        String a = left == null ? "" : left;
        String b = right == null ? "" : right;
        return a.compareToIgnoreCase(b);
    }

    /** Newest borrowing activity first, by borrow date then transaction ID. */
    public static ArrayList<Transaction> sortTransactionsNewestFirst(List<Transaction> transactions) {
        ArrayList<Transaction> copy = new ArrayList<>(transactions);
        insertionSort(copy, (a, b) -> {
            int byDate = b.getBorrowDate().compareTo(a.getBorrowDate());
            return byDate != 0 ? byDate : compareIgnoreCase(b.getTransactionId(), a.getTransactionId());
        });
        return copy;
    }
}
