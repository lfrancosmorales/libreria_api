package com.example.library.unit;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.service.LoanService;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LoanService loanService;

    private Book createTestBook() {
        Author author = new Author("Test Author", "Spanish", 1900);
        author.setId(1L);
        Book book = new Book("Test Book", "123-456", 2020, author);
        book.setId(1L);
        return book;
    }

    // Comprueba que findAll devuelve la lista completa de préstamos
    @Test
    void findAll_returnsListOfLoans() {
        Book book = createTestBook();
        Loan loan1 = new Loan("User One", "one@test.com", book, LocalDate.now(), null);
        Loan loan2 = new Loan("User Two", "two@test.com", book, LocalDate.now(), LocalDate.now().plusDays(14));
        when(loanRepository.findAll()).thenReturn(List.of(loan1, loan2));

        List<Loan> result = loanService.findAll();

        assertEquals(2, result.size());
        verify(loanRepository).findAll();
    }

    // Comprueba que findById con ID existente devuelve el préstamo correcto
    @Test
    void findById_existingId_returnsLoan() {
        Book book = createTestBook();
        Loan loan = new Loan("Test User", "test@test.com", book, LocalDate.now(), null);
        loan.setId(1L);
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        Loan result = loanService.findById(1L);

        assertNotNull(result);
        assertEquals("Test User", result.getBorrowerName());
    }

    // Comprueba que save con libro válido guarda el préstamo correctamente
    @Test
    void save_withValidBook_returnsSavedLoan() {
        Book book = createTestBook();
        Loan loan = new Loan("New User", "new@test.com", book, LocalDate.now(), null);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);

        Loan result = loanService.save(loan);

        assertEquals("New User", result.getBorrowerName());
        verify(bookRepository).findById(1L);
        verify(loanRepository).save(loan);
    }

    // Comprueba que deleteById con ID existente elimina correctamente
    @Test
    void deleteById_existingId_deletesSuccessfully() {
        when(loanRepository.existsById(1L)).thenReturn(true);

        loanService.deleteById(1L);

        verify(loanRepository).deleteById(1L);
    }

    // Comprueba que deleteById con ID inexistente lanza excepción y no elimina
    @Test
    void deleteById_nonExistingId_throwsException() {
        when(loanRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> loanService.deleteById(99L));
        verify(loanRepository, never()).deleteById(99L);
    }

    // Comprueba que findById con ID inexistente lanza ResourceNotFoundException
    @Test
    void findById_nonExistingId_throwsException() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.findById(99L));
    }

    // Comprueba que findActiveLoans devuelve solo préstamos sin fecha de devolución
    @Test
    void findActiveLoans_returnsOnlyActiveLoans() {
        Book book = createTestBook();
        Loan activeLoan = new Loan("Active User", "active@test.com", book, LocalDate.now(), null);
        when(loanRepository.findByReturnDateIsNull()).thenReturn(List.of(activeLoan));

        List<Loan> result = loanService.findActiveLoans();

        assertEquals(1, result.size());
        assertTrue(result.stream().allMatch(l -> l.getReturnDate() == null));
        verify(loanRepository).findByReturnDateIsNull();
    }

    // Comprueba que save con libro inexistente lanza excepción
    @Test
    void save_withInvalidBook_throwsException() {
        Book book = new Book();
        book.setId(99L);
        Loan loan = new Loan("Fail User", "fail@test.com", book, LocalDate.now(), null);
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.save(loan));
    }
}
