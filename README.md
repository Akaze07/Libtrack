# LibTrack

**A Java-based library book lending and inventory management system for CIT students of the University of Negros Occidental–Recoletos.**

LibTrack is a Java Swing desktop application built for the course *Data Structures and Algorithms* (CIT10333P). Library staff use it to maintain book records and to record borrowing and returning, while students use it to search for books and check whether they are available.

## Features

- Sign-in with role-based access (library staff and CIT student)
- Dashboard with book totals and the eight latest transactions
- Add, edit, and delete books (staff only), with duplicate Book ID detection
- Case-insensitive search by keyword across all fields or by Book ID, title, author, or category
- Sorting by title, Book ID, author, category, or availability
- Borrowing and returning with automatic availability updates
- Availability check by Book ID, showing who currently holds a borrowed book
- Borrowing history, newest first, filterable by keyword and status

## Data Structures and Algorithms

| Need | Choice | Cost |
|---|---|---|
| Store books, borrowers, and transactions | `ArrayList` | O(1) amortized append |
| Find a book, borrower, or account by ID | `HashMap` index | O(1) average |
| Find books by partial keyword | Hand-written linear search with case-insensitive matching | O(n) |
| Order book listings | Hand-written generic insertion sort (stable) | O(n²) worst, O(n) best |

All writes go through the `LibraryDatabase` class so the lists and the HashMap indexes always agree. Search and sort are written by hand, not with library calls, so the algorithms can be studied and analyzed.

## Project Structure

```
libtrack
├── Main.java
├── model     Book, Borrower, Transaction, User, Role
├── store     LibraryDatabase
├── algo      SearchAlgorithms, SortAlgorithms
└── ui        LoginFrame, MainFrame, DashboardPanel, BooksPanel,
              LendingPanel, HistoryPanel, UITheme, Refreshable
```

## Requirements

- Java Development Kit (JDK) 17 or later
- Windows, macOS, or Linux
- A display of at least 960 × 600 pixels
- No external libraries (Java standard library only)

## How to Run

From the folder that contains the `libtrack` package folder:

```bash
# Linux / macOS
mkdir -p out
javac -d out $(find . -name "*.java")
java -cp out libtrack.Main
```

```bat
:: Windows (Command Prompt)
dir /s /b *.java > sources.txt
javac -d out @sources.txt
java -cp out libtrack.Main
```

You can also open the project in an IDE such as IntelliJ IDEA and run `libtrack.Main`.

## Demo Accounts

| Role | Username | Password |
|---|---|---|
| Library staff | `admin` | `admin123` |
| Library staff | `staff` | `staff123` |
| CIT student | `student` | `student123` |

These are sample accounts for demonstration only.

## Sample Data

The program starts with 12 books (B-1001 to B-1012), 3 borrowers, 3 transactions, and 3 accounts.

## Test and Benchmark Results

- 55 correctness tests: 54 passed, 1 failed (an unclear message when Check availability is used with a blank Book ID)
- 9 integration tests and 18 regression tests passed
- Three randomized checks found no disagreement with independent references
- At 1,000 records: HashMap lookup 0.052 µs, keyword search 0.154 ms, random-order sort 2.54 ms
- Measured growth matched the predicted complexity (fitted exponents: search 0.95, average-case sort 1.99, HashMap lookup 0.31)

## Limitations

- Records are kept in memory only and are lost when the program closes.
- Passwords are stored as plain text in the source code, so the demo accounts are not suitable for real use.
- Insertion sort becomes slow beyond a few thousand records.
- Tested on one platform (OpenJDK 21 on Linux) with sample data.

## Authors

- Aaron Dave C. Bismanos
- Remab P. Mag-usara
- Krystel Joy G. Silvano

College of Information Technology, University of Negros Occidental–Recoletos, Bacolod City, Philippines.

Submitted to Mr. Maxil S. Urocay, MSCS candidate.
