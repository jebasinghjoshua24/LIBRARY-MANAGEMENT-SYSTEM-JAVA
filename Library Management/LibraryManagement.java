import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private double price;
    private int quantity;

    public Book(int id, String title, String author, String category, double price, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category;}
    public double getPrice() { return price;}
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " by " + author +
            " | Category: " + category +
            " | Price: $" + price +
            " | In stock: " + quantity;
    }
}

class BookNotFoundException extends Exception {
    public BookNotFoundException(String message) {
        super(message);
    }
}

class DuplicateBookException extends Exception {
    public DuplicateBookException(String message) {
        super(message);
    }
}

class BookNotAvailableException extends Exception {
    public BookNotAvailableException(String message) {
        super(message);
    }
}

class BorrowRecord {
    int bookId;
    String borrowerName;
    LocalDate borrowedDate;
    LocalDate returnedDate;

    public BorrowRecord(int bookId, String borrowerName, LocalDate borrowedDate) {
        this.bookId = bookId;
        this.borrowerName = borrowerName;
        this.borrowedDate = borrowedDate;
        this.returnedDate = null;
    }

    public boolean isReturned() {
        return returnedDate != null;
    }

    public long getDaysBorrowed() {
        if (returnedDate == null) return ChronoUnit.DAYS.between(borrowedDate, LocalDate.now());
        return ChronoUnit.DAYS.between(borrowedDate, returnedDate);
    }
}

class Library<T extends Book> {
    private Map<Integer, T> books = new HashMap<>();
    private List<BorrowRecord> borrowRecords = new ArrayList<>();
    private double totalRevenue = 0.0;
    private static final int LOAN_PERIOD_DAYS = 7;
    private static final double FINE_PER_LATE_DAY = 1.0;

    public void addBook(T book) throws DuplicateBookException {
        if (books.containsKey(book.getId())) {
            throw new DuplicateBookException("Book with ID " + book.getId() + " already exists.");
        }
        books.put(book.getId(), book);
    }

    public void removeBook(int id) throws BookNotFoundException {
        if (!books.containsKey(id)) {
            throw new BookNotFoundException("Book with ID " + id + " not found.");
        }
        books.remove(id);
    }

    public T getBook(int id) throws BookNotFoundException {
        if (!books.containsKey(id)) {
            throw new BookNotFoundException("Book with ID " + id + " not found.");
        }
        return books.get(id);
    }

    public Collection<T> getAllBooks() {
        return books.values();
    }

    public void borrowBook(int bookId, String borrowerName) throws BookNotFoundException, BookNotAvailableException {
        Book book = getBook(bookId);
        if (book.getQuantity() <= 0) {
            throw new BookNotAvailableException("Book with ID " + bookId + " is not available for borrowing.");
        }
        book.setQuantity(book.getQuantity() - 1);
        borrowRecords.add(new BorrowRecord(bookId, borrowerName, LocalDate.now()));
        System.out.println("Book borrowed successfully. Please return within " + LOAN_PERIOD_DAYS + " days.");
    }

    public double returnBook(int bookId, String borrowerName) throws BookNotFoundException {
        BorrowRecord rec = null;
        for (int i = borrowRecords.size()-1; i >= 0; --i) {
            BorrowRecord r = borrowRecords.get(i);
            if (r.bookId == bookId && r.borrowerName.equalsIgnoreCase(borrowerName) && !r.isReturned()) {
                rec = r;
                break;
            }
        }
        if (rec == null) {
            System.out.println("No matching borrow record found. Are you sure you borrowed this book?");
            return 0.0;
        }
        rec.returnedDate = LocalDate.now();
        Book book = getBook(bookId);
        book.setQuantity(book.getQuantity() + 1);
        long daysBorrowed = rec.getDaysBorrowed();
        if (daysBorrowed > LOAN_PERIOD_DAYS) {
            double fine = (daysBorrowed - LOAN_PERIOD_DAYS) * FINE_PER_LATE_DAY;
            System.out.println("Returned after " + daysBorrowed + " days. Fine: $" + fine);
            totalRevenue += fine;
            return fine;
        } else {
            System.out.println("Thank you for returning on time!");
            return 0.0;
        }
    }

    public void sellBook(int bookId, int quantity) throws BookNotFoundException, BookNotAvailableException {
        Book book = getBook(bookId);
        if (book.getQuantity() < quantity) {
            throw new BookNotAvailableException("Only " + book.getQuantity() + " copies available for sale.");
        }
        book.setQuantity(book.getQuantity() - quantity);
        double saleTotal = book.getPrice() * quantity;
        totalRevenue += saleTotal;
        System.out.println("Sold " + quantity + " copies for $" + saleTotal);
    }

    public Map<String, List<T>> getBooksByCategory() {
        Map<String, List<T>> byCat = new HashMap<>();
        for (T book : books.values()) {
            byCat.computeIfAbsent(book.getCategory(), k -> new ArrayList<>()).add(book);
        }
        return byCat;
    }

    public int getTotalBookCount() {
        int c = 0;
        for (T b : books.values()) c += b.getQuantity();
        return c;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecords;
    }
}

public class LibraryManagement {
    public static void main(String[] args) {
        Library<Book> library = new Library<>();
        Scanner scanner = new Scanner(System.in);

        OUTER:
        while (true) {
            System.out.println("\nLibrary Management System:");
            System.out.println("1. Add Book");
            System.out.println("2. Remove Book");
            System.out.println("3. View Book");
            System.out.println("4. View All Books");
            System.out.println("5. Borrow a Book");
            System.out.println("6. Return a Book");
            System.out.println("7. Sell a Book");
            System.out.println("8. Statistics & Revenue");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch(NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter Book ID: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter Book Title: ");
                        String title = scanner.nextLine();
                        System.out.print("Enter Book Author: ");
                        String author = scanner.nextLine();
                        System.out.print("Enter Book Category: ");
                        String category = scanner.nextLine();
                        System.out.print("Enter Book Price: ");
                        double price = Double.parseDouble(scanner.nextLine());
                        System.out.print("Enter Quantity: ");
                        int qty = Integer.parseInt(scanner.nextLine());
                        Book book = new Book(id, title, author, category, price, qty);
                        library.addBook(book);
                        System.out.println("Book added successfully.");
                    } catch (DuplicateBookException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Input error: please enter numbers for ID, price, and quantity.");
                    }
                    break;
                case 2:
                    try {
                        System.out.print("Enter Book ID to remove: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        library.removeBook(id);
                        System.out.println("Book removed successfully.");
                    } catch (BookNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Error: Book ID must be a number.");
                    }
                    break;
                case 3:
                    try {
                        System.out.print("Enter Book ID to view: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        Book book = library.getBook(id);
                        System.out.println("Book: " + book);
                    } catch (BookNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Error: Book ID must be a number.");
                    }
                    break;
                case 4:
                    Map<String, List<Book>> byCat = library.getBooksByCategory();
                    if (byCat.isEmpty()) {
                        System.out.println("No books in the library.");
                    } else {
                        System.out.println("Books by Category:");
                        for (Map.Entry<String,List<Book>> entry : byCat.entrySet()) {
                            System.out.println("Category: " + entry.getKey());
                            for (Book b : entry.getValue()) {
                                System.out.println("  " + b);
                            }
                        }
                        System.out.println("Total books in library: " + library.getTotalBookCount());
                    }
                    break;
                case 5:
                    try {
                        System.out.print("Enter Book ID to borrow: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter your name: ");
                        String borrower = scanner.nextLine();
                        library.borrowBook(id, borrower);
                    } catch (BookNotFoundException | BookNotAvailableException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Error: Book ID must be a number.");
                    }
                    break;
                case 6:
                    try {
                        System.out.print("Enter Book ID to return: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter your name: ");
                        String borrower = scanner.nextLine();
                        library.returnBook(id, borrower);
                    } catch (BookNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Error: Book ID must be a number.");
                    }
                    break;
                case 7:
                    try {
                        System.out.print("Enter Book ID to sell: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter quantity to sell: ");
                        int qty = Integer.parseInt(scanner.nextLine());
                        library.sellBook(id, qty);
                    } catch (BookNotFoundException | BookNotAvailableException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch(NumberFormatException e) {
                        System.out.println("Error: Numbers only for ID and quantity.");
                    }
                    break;
                case 8:
                    System.out.println("\nLibrary Statistics:");
                    System.out.println("- Total books (all quantities): " + library.getTotalBookCount());
                    System.out.println("- Total revenue from fines/sales: $" + library.getTotalRevenue());
                    Map<String, List<Book>> bcat = library.getBooksByCategory();
                    for (String cat : bcat.keySet()) {
                        int count = 0;
                        for (Book b : bcat.get(cat)) count += b.getQuantity();
                        System.out.println("  * " + cat + ": " + count + " books");
                    }

                    List<BorrowRecord> brs = library.getAllBorrowRecords();
                    int activeLoans = 0, lateLoans = 0;
                    for (BorrowRecord br : brs) {
                        if (!br.isReturned()) {
                            activeLoans++;
                            long days = br.getDaysBorrowed();
                            if (days > 7) lateLoans++;
                        }
                    }
                    System.out.println("- Currently loaned out: " + activeLoans +
                            (lateLoans > 0 ? (" | Of which overdue: " + lateLoans) : ""));
                    break;
                case 9:
                    System.out.println("Exiting Library Management System.");
                    scanner.close();
                    break OUTER;
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}