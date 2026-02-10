package com.example.library.unit;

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
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.service.BookService;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    private Author createTestAuthor() {
        Author author = new Author("Test Author", "Spanish", 1900);
        author.setId(1L);
        return author;
    }

    // Comprueba que findAll devuelve la lista completa de libros
    @Test
    void findAll_returnsListOfBooks() {
        Author author = createTestAuthor();
        Book book1 = new Book("Book One", "111-111", 2000, author);
        Book book2 = new Book("Book Two", "222-222", 2010, author);
        when(bookRepository.findAll()).thenReturn(List.of(book1, book2));

        List<Book> result = bookService.findAll();

        assertEquals(2, result.size());
        verify(bookRepository).findAll();
    }

    // Comprueba que findById con ID existente devuelve el libro correcto
    @Test
    void findById_existingId_returnsBook() {
        Author author = createTestAuthor();
        Book book = new Book("Test Book", "123-456", 2020, author);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.findById(1L);

        assertNotNull(result);
        assertEquals("Test Book", result.getTitle());
    }

    // Comprueba que findById con ID inexistente lanza ResourceNotFoundException
    @Test
    void findById_nonExistingId_throwsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.findById(99L));
    }

    // Comprueba que save con autor válido guarda el libro correctamente
    @Test
    void save_withValidAuthor_returnsSavedBook() {
        Author author = createTestAuthor();
        Book book = new Book("New Book", "999-999", 2025, author);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book result = bookService.save(book);

        assertEquals("New Book", result.getTitle());
        verify(authorRepository).findById(1L);
        verify(bookRepository).save(book);
    }

    // Comprueba que save con autor inexistente lanza excepción
    @Test
    void save_withInvalidAuthor_throwsException() {
        Author author = new Author();
        author.setId(99L);
        Book book = new Book("Bad Book", "000-000", 2025, author);
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.save(book));
    }

    // Comprueba que deleteById con ID existente elimina correctamente
    @Test
    void deleteById_existingId_deletesSuccessfully() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteById(1L);

        verify(bookRepository).deleteById(1L);
    }

    // Comprueba que deleteById con ID inexistente lanza excepción y no elimina
    @Test
    void deleteById_nonExistingId_throwsException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteById(99L));
        verify(bookRepository, never()).deleteById(99L);
    }

    // Comprueba que findByAuthorId devuelve los libros de un autor específico
    @Test
    void findByAuthorId_returnsBooksByAuthor() {
        Author author = createTestAuthor();
        Book book = new Book("Author Book", "555-555", 2015, author);
        when(bookRepository.findByAuthorId(1L)).thenReturn(List.of(book));

        List<Book> result = bookService.findByAuthorId(1L);

        assertEquals(1, result.size());
        assertEquals("Author Book", result.get(0).getTitle());
        verify(bookRepository).findByAuthorId(1L);
    }

    // Comprueba que findByAuthorId devuelve lista vacía si el autor no tiene libros
    @Test
    void findByAuthorId_noBooks_returnsEmptyList() {
        when(bookRepository.findByAuthorId(99L)).thenReturn(List.of());

        List<Book> result = bookService.findByAuthorId(99L);

        assertTrue(result.isEmpty());
    }
}
