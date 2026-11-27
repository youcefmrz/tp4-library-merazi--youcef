package library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");
        book = new Book("978-0-00-000001-1", "Software Engineering", 2016, author);
        copy = new Copy("C-001", book);
        student = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void newCopyIsAvailableAndKnownByBook() {
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertTrue(book.getCopies().contains(copy));
        assertEquals(1, book.availableCopies());
    }

    @Test
    void borrowingLinksLoanToMemberAndCopyAndChangesStatus() {
        Loan loan = student.borrow(copy, DAY);
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));
        assertSame(loan, copy.getCurrentLoan());
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertFalse(copy.isAvailable());
    }

    @Test
    void studentCannotBorrowSixthCopyButTeacherCanBorrowTen() {
        for (int i = 0; i < 5; i++) {
            Book b = new Book("ISBN-S-" + i, "Student book " + i, 2020, author);
            student.borrow(new Copy("S-" + i, b), DAY);
        }
        Book extraBook = new Book("ISBN-S-X", "Extra", 2020, author);
        assertThrows(IllegalStateException.class,
                () -> student.borrow(new Copy("S-X", extraBook), DAY));

        Member teacher = new TeacherMember("T-01", "Teacher", "t@example.org", "CS");
        for (int i = 0; i < 10; i++) {
            Book b = new Book("ISBN-T-" + i, "Teacher book " + i, 2020, author);
            teacher.borrow(new Copy("T-" + i, b), DAY);
        }
        assertEquals(10, teacher.getLoans().size());
    }

    @Test
    void copyCannotBeBorrowedTwiceAtTheSameTime() {
        student.borrow(copy, DAY);
        Member other = new TeacherMember("T-02", "Teacher", "t2@example.org", "CS");
        assertThrows(IllegalStateException.class, () -> other.borrow(copy, DAY));
    }

    @Test
    void closingLoanMakesCopyAvailableAndKeepsLoanInHistory() {
        Loan loan = student.borrow(copy, DAY);
        loan.close(DAY.plusDays(3));
        assertTrue(copy.isAvailable());
        assertNull(copy.getCurrentLoan());
        assertTrue(copy.getLoans().contains(loan));
        assertTrue(student.getLoans().contains(loan));
    }

    @Test
    void loanIsLateStartingTheDayAfterDueDate() {
        Loan loan = student.borrow(copy, DAY);
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertFalse(loan.isLate(loan.getDueDate()));
        assertTrue(loan.isLate(loan.getDueDate().plusDays(1)));
    }

    @Test
    void collectionGettersAreUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> book.getAuthors().clear());
        assertThrows(UnsupportedOperationException.class, () -> author.getBooks().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getCopies().clear());
        assertThrows(UnsupportedOperationException.class, () -> student.getLoans().clear());
    }

    @Test
    void reservationsAreKeptInOrderAndFirstReservationIsOldest() {
        Member teacher = new TeacherMember("T-03", "Teacher", "t3@example.org", "CS");
        Reservation first = teacher.reserve(book, DAY.plusDays(1));
        Reservation second = student.reserve(book, DAY.plusDays(2));
        assertEquals(List.of(first, second), book.getReservations());
        assertSame(first, book.firstReservation());
    }

    @Test
    void onlyAvailableCopyCanBeMarkedLost() {
        student.borrow(copy, DAY);
        assertThrows(IllegalStateException.class, copy::markLost);
        Loan loan = student.getLoans().get(0);
        loan.close(DAY.plusDays(1));
        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertFalse(copy.isAvailable());
    }

    @Test
    void objectDiagramScenarioHasAllExpectedLinks() {
        Author secondAuthor = new Author("Second author");
        book.addAuthor(secondAuthor);
        Copy secondCopy = new Copy("C-002", book);
        Member teacher = new TeacherMember("T-04", "Teacher 2", "t4@example.org", "CS");

        Loan firstLoan = student.borrow(copy, DAY);
        Loan secondLoan = student.borrow(secondCopy, DAY);
        Reservation reservation = teacher.reserve(book, DAY.plusDays(1));

        assertEquals(2, book.getAuthors().size());
        assertEquals(2, book.getCopies().size());
        assertSame(student, firstLoan.getMember());
        assertSame(student, secondLoan.getMember());
        assertSame(copy, firstLoan.getCopy());
        assertSame(secondCopy, secondLoan.getCopy());
        assertSame(book, reservation.getBook());
        assertSame(teacher, reservation.getMember());
        assertEquals(0, book.availableCopies());
    }
}
