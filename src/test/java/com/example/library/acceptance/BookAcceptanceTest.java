package com.example.library.acceptance;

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

import com.example.library.model.Author;
import com.example.library.model.Book;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("acceptance")
class BookAcceptanceTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // Comprueba que GET /api/books devuelve 200 y al menos 10 libros
    @Test
    void getAllBooks_returns200WithList() {
        ResponseEntity<Book[]> response = restTemplate.getForEntity("/api/books", Book[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 10);
    }

    // Comprueba que GET /api/books/1 devuelve 200 con Cien anos de soledad
    @Test
    void getBookById_returns200() {
        ResponseEntity<Book> response = restTemplate.getForEntity("/api/books/1", Book.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Cien anos de soledad", response.getBody().getTitle());
    }

    // Comprueba que POST /api/books crea un libro y devuelve 201
    @Test
    void createBook_returns201() {
        Author author = new Author();
        author.setId(1L);
        Book book = new Book("New Test Book", "999-TEST-001", 2025, author);

        ResponseEntity<Book> response = restTemplate.postForEntity("/api/books", book, Book.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertEquals("New Test Book", response.getBody().getTitle());
    }

    // Comprueba que GET /api/books/9999 devuelve 404 si no existe
    @Test
    void getBookById_notFound_returns404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/books/9999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Comprueba que el libro incluye la info del autor en la respuesta JSON
    @Test
    void getBookById_containsAuthorInfo() {
        ResponseEntity<Book> response = restTemplate.getForEntity("/api/books/1", Book.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getAuthor());
        assertEquals("Gabriel Garcia Marquez", response.getBody().getAuthor().getName());
    }
}
