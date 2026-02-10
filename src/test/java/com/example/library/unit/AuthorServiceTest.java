package com.example.library.unit;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Author;
import com.example.library.repository.AuthorRepository;
import com.example.library.service.AuthorService;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorService authorService;

    // Comprueba que findAll devuelve la lista completa de autores
    @Test
    void findAll_returnsListOfAuthors() {
        Author author1 = new Author("Author One", "Spanish", 1900);
        Author author2 = new Author("Author Two", "Mexican", 1950);
        when(authorRepository.findAll()).thenReturn(List.of(author1, author2));

        List<Author> result = authorService.findAll();

        assertEquals(2, result.size());
        verify(authorRepository).findAll();
    }

    // Comprueba que findById con ID existente devuelve el autor correcto
    @Test
    void findById_existingId_returnsAuthor() {
        Author author = new Author("Test Author", "Colombian", 1927);
        author.setId(1L);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        Author result = authorService.findById(1L);

        assertNotNull(result);
        assertEquals("Test Author", result.getName());
    }

    // Comprueba que findById con ID inexistente lanza ResourceNotFoundException
    @Test
    void findById_nonExistingId_throwsException() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authorService.findById(99L));
    }

    // Comprueba que save guarda y devuelve el autor correctamente
    @Test
    void save_validAuthor_returnsSavedAuthor() {
        Author author = new Author("New Author", "Chilean", 1980);
        when(authorRepository.save(author)).thenReturn(author);

        Author result = authorService.save(author);

        assertEquals("New Author", result.getName());
        verify(authorRepository).save(author);
    }

    // Comprueba que deleteById con ID existente elimina correctamente
    @Test
    void deleteById_existingId_deletesSuccessfully() {
        when(authorRepository.existsById(1L)).thenReturn(true);

        authorService.deleteById(1L);

        verify(authorRepository).deleteById(1L);
    }

    // Comprueba que deleteById con ID inexistente lanza excepción y no elimina
    @Test
    void deleteById_nonExistingId_throwsException() {
        when(authorRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> authorService.deleteById(99L));
        verify(authorRepository, never()).deleteById(99L);
    }

    // Comprueba que findByNationality filtra autores por nacionalidad
    @Test
    void findByNationality_returnsFilteredList() {
        Author a1 = new Author("Author A", "Chilean", 1940);
        Author a2 = new Author("Author B", "Chilean", 1960);
        when(authorRepository.findByNationality("Chilean")).thenReturn(List.of(a1, a2));

        List<Author> result = authorService.findByNationality("Chilean");

        assertEquals(2, result.size());
        verify(authorRepository).findByNationality("Chilean");
    }
}
