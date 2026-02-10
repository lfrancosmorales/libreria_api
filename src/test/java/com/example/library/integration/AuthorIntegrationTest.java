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

import com.example.library.model.Author;
import com.example.library.repository.AuthorRepository;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class AuthorIntegrationTest {

    @Autowired
    private AuthorRepository authorRepository;

    // Comprueba que hay 10 autores precargados del data.sql
    @Test
    void findAll_returnsPreloadedAuthors() {
        List<Author> authors = authorRepository.findAll();
        assertFalse(authors.isEmpty());
        assertEquals(10, authors.size());
    }

    // Comprueba que el filtro por nacionalidad devuelve los autores chilenos
    @Test
    void findByNationality_returnsMatchingAuthors() {
        List<Author> chileans = authorRepository.findByNationality("Chilean");
        assertEquals(2, chileans.size());
        assertTrue(chileans.stream().anyMatch(a -> a.getName().equals("Isabel Allende")));
        assertTrue(chileans.stream().anyMatch(a -> a.getName().equals("Pablo Neruda")));
    }

    // Comprueba que findById devuelve los datos correctos de Cervantes
    @Test
    void findById_existingAuthor_returnsCorrectData() {
        Author author = authorRepository.findById(7L).orElse(null);
        assertNotNull(author);
        assertEquals("Miguel de Cervantes", author.getName());
        assertEquals("Spanish", author.getNationality());
        assertEquals(1547, author.getBirthYear());
    }
}
