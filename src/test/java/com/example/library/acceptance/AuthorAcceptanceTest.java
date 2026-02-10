package com.example.library.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import com.example.library.model.Author;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("acceptance")
class AuthorAcceptanceTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // Comprueba que GET /api/authors devuelve 200 y al menos 10 autores
    @Test
    void getAllAuthors_returns200WithList() {
        ResponseEntity<Author[]> response = restTemplate.getForEntity("/api/authors", Author[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 10);
    }

    // Comprueba que GET /api/authors/1 devuelve 200 con Garcia Marquez
    @Test
    void getAuthorById_returns200() {
        ResponseEntity<Author> response = restTemplate.getForEntity("/api/authors/1", Author.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Gabriel Garcia Marquez", response.getBody().getName());
    }

    // Comprueba que POST /api/authors crea un autor y devuelve 201
    @Test
    void createAuthor_returns201() {
        Author author = new Author("Test Author", "Testland", 2000);

        ResponseEntity<Author> response = restTemplate.postForEntity("/api/authors", author, Author.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertEquals("Test Author", response.getBody().getName());
    }

    // Comprueba que GET /api/authors/9999 devuelve 404 si no existe
    @Test
    void getAuthorById_notFound_returns404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/authors/9999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Comprueba que PUT /api/authors/2 actualiza el autor y devuelve 200
    @Test
    void updateAuthor_returns200() {
        Author author = new Author("Updated Author", "Updated Country", 1999);

        ResponseEntity<Author> response = restTemplate.exchange(
                "/api/authors/2", HttpMethod.PUT, new HttpEntity<>(author), Author.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Updated Author", response.getBody().getName());
    }
}
