package com.example.library.integration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class BookIntegrationTest {

    @Autowired
    private BookRepository bookRepository;

    // Comprueba que hay 10 libros precargados del data.sql
    @Test
    void findAll_returnsPreloadedBooks() {
        List<Book> books = bookRepository.findAll();
        assertFalse(books.isEmpty());
        assertEquals(10, books.size());
    }

    // Comprueba que Garcia Marquez tiene 2 libros en la BD
    @Test
    void findByAuthorId_returnsBooksByAuthor() {
        // Author 1 = Gabriel Garcia Marquez has 2 books
        List<Book> books = bookRepository.findByAuthorId(1L);
        assertEquals(2, books.size());
    }

    // Comprueba que un autor sin libros devuelve lista vacía
    @Test
    void findByAuthorId_noBooks_returnsEmptyList() {
        // Author 9 = Octavio Paz has no books in the fixtures
        List<Book> books = bookRepository.findByAuthorId(9L);
        assertEquals(0, books.size());
    }

    // Comprueba que findById devuelve datos correctos del Quijote con su autor
    @Test
    void findById_existingBook_returnsCorrectData() {
        Book book = bookRepository.findById(9L).orElse(null);
        assertNotNull(book);
        assertEquals("Don Quijote de la Mancha", book.getTitle());
        assertEquals("978-0060934347", book.getIsbn());
        assertEquals(1605, book.getPublishedYear());
        assertNotNull(book.getAuthor());
        assertEquals("Miguel de Cervantes", book.getAuthor().getName());
    }
}
