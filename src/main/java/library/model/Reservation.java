package library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Reservation {
    private final Member member;
    private final Book book;
    private final LocalDate date;

    Reservation(Member member, Book book, LocalDate date) {
        this.member = Objects.requireNonNull(member, "member");
        this.book = Objects.requireNonNull(book, "book");
        this.date = Objects.requireNonNull(date, "date");
        member.addReservation(this);
        book.addReservation(this);
    }

    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public LocalDate getDate() { return date; }
}
