package com.example.library.acceptance;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import com.example.library.model.Book;
import com.example.library.model.Loan;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("acceptance")
class LoanAcceptanceTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // Comprueba que GET /api/loans devuelve 200 y al menos 10 prestamos
    @Test
    void getAllLoans_returns200WithList() {
        ResponseEntity<Loan[]> response = restTemplate.getForEntity("/api/loans", Loan[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 10);
    }

    // Comprueba que GET /api/loans/1 devuelve 200 con Ana Lopez
    @Test
    void getLoanById_returns200() {
        ResponseEntity<Loan> response = restTemplate.getForEntity("/api/loans/1", Loan.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Ana Lopez", response.getBody().getBorrowerName());
    }

    // Comprueba que POST /api/loans crea un prestamo y devuelve 201
    @Test
    void createLoan_returns201() {
        Book book = new Book();
        book.setId(1L);
        Loan loan = new Loan("Test Borrower", "test@test.com", book, LocalDate.now(), null);

        ResponseEntity<Loan> response = restTemplate.postForEntity("/api/loans", loan, Loan.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertEquals("Test Borrower", response.getBody().getBorrowerName());
    }

    // Comprueba que GET /api/loans/9999 devuelve 404 si no existe
    @Test
    void getLoanById_notFound_returns404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/loans/9999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
