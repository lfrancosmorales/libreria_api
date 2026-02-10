package com.example.library.integration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.library.model.Loan;
import com.example.library.repository.LoanRepository;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class LoanIntegrationTest {

    @Autowired
    private LoanRepository loanRepository;

    // Comprueba que hay 10 préstamos precargados del data.sql
    @Test
    void findAll_returnsPreloadedLoans() {
        List<Loan> loans = loanRepository.findAll();
        assertFalse(loans.isEmpty());
        assertEquals(10, loans.size());
    }

    // Comprueba que Ana Lopez tiene 2 préstamos por email
    @Test
    void findByBorrowerEmail_returnsMatchingLoans() {
        // Ana Lopez has 2 loans
        List<Loan> loans = loanRepository.findByBorrowerEmail("ana@example.com");
        assertEquals(2, loans.size());
    }

    // Comprueba que hay 5 préstamos activos (sin fecha de devolución)
    @Test
    void findByReturnDateIsNull_returnsActiveLoans() {
        List<Loan> activeLoans = loanRepository.findByReturnDateIsNull();
        assertFalse(activeLoans.isEmpty());
        // Loans 3, 4, 6, 8, 10 have NULL return_date
        assertEquals(5, activeLoans.size());
        assertTrue(activeLoans.stream().allMatch(l -> l.getReturnDate() == null));
    }

    // Comprueba que se pueden buscar préstamos por ID de libro
    @Test
    void findByBookId_returnsLoansForBook() {
        // Book 1 has at least 1 loan
        List<Loan> loans = loanRepository.findByBookId(1L);
        assertFalse(loans.isEmpty());
        assertTrue(loans.stream().allMatch(l -> l.getBook().getId() == 1L));
    }

    // Comprueba que findById devuelve los datos correctos del préstamo 1
    @Test
    void findById_existingLoan_returnsCorrectData() {
        Loan loan = loanRepository.findById(1L).orElse(null);
        assertNotNull(loan);
        assertEquals("Ana Lopez", loan.getBorrowerName());
        assertEquals("ana@example.com", loan.getBorrowerEmail());
        assertNotNull(loan.getBook());
        assertNotNull(loan.getReturnDate());
    }
}
