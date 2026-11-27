package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Member {
    private final String memberNumber;
    private final String name;
    private final String email;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    protected Member(String memberNumber, String name, String email) {
        this.memberNumber = Objects.requireNonNull(memberNumber, "memberNumber");
        this.name = Objects.requireNonNull(name, "name");
        this.email = Objects.requireNonNull(email, "email");
        if (memberNumber.isBlank() || name.isBlank() || email.isBlank())
            throw new IllegalArgumentException("Member details cannot be blank");
    }

    public abstract int maxLoans();
    public String getMemberNumber() { return memberNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }

    public Loan borrow(Copy copy, LocalDate startDate) {
        Objects.requireNonNull(copy, "copy");
        Objects.requireNonNull(startDate, "startDate");
        long activeLoans = loans.stream().filter(loan -> loan.getReturnDate() == null).count();
        if (activeLoans >= maxLoans()) throw new IllegalStateException("Member has reached the loan limit");
        if (!copy.isAvailable()) throw new IllegalStateException("Copy is not available");
        return new Loan(this, copy, startDate);
    }

    public Reservation reserve(Book book, LocalDate date) {
        return new Reservation(this, Objects.requireNonNull(book, "book"),
                Objects.requireNonNull(date, "date"));
    }

    void addLoan(Loan loan) { if (!loans.contains(loan)) loans.add(loan); }
    void addReservation(Reservation reservation) {
        if (!reservations.contains(reservation)) reservations.add(reservation);
    }
}
