package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private final List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber, "inventoryNumber");
        this.book = Objects.requireNonNull(book, "book");
        if (inventoryNumber.isBlank()) throw new IllegalArgumentException("Inventory number cannot be blank");
        book.addCopy(this);
    }

    public String getInventoryNumber() { return inventoryNumber; }
    public Book getBook() { return book; }
    public CopyStatus getStatus() { return status; }
    public boolean isAvailable() { return status == CopyStatus.AVAILABLE; }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }

    public Loan getCurrentLoan() {
        for (int i = loans.size() - 1; i >= 0; i--) {
            Loan loan = loans.get(i);
            if (loan.getReturnDate() == null) return loan;
        }
        return null;
    }

    void addLoan(Loan loan) {
        if (!loans.contains(loan)) loans.add(loan);
        status = CopyStatus.BORROWED;
    }

    void makeAvailable() {
        if (status == CopyStatus.BORROWED) status = CopyStatus.AVAILABLE;
    }

    public void markLost() {
        if (!isAvailable()) throw new IllegalStateException("Only an available copy can be marked lost");
        status = CopyStatus.LOST;
    }
}
