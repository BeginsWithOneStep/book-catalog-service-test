package com.bookcatalog.controller;

import com.bookcatalog.dto.BookCreateDTO;
import com.bookcatalog.dto.BookUpdateDTO;
import com.bookcatalog.service.BookService;
import com.bookcatalog.service.CatalogService;
import com.bookcatalog.vo.BookVO;
import com.bookcatalog.vo.CatalogVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@DisplayName("BookController API Tests")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private CatalogService catalogService;

    @Autowired
    private ObjectMapper objectMapper;

    private BookVO sampleBook;
    private CatalogVO sampleCatalog;

    @BeforeEach
    void setUp() {
        sampleBook = new BookVO();
        sampleBook.setId(1L);
        sampleBook.setTitle("Test Book");
        sampleBook.setAuthor("Test Author");
        sampleBook.setIsbn("978-0000000000");
        sampleBook.setPrice(new BigDecimal("29.99"));
        sampleBook.setCatalogId(1L);
        sampleBook.setDescription("A test description");
        sampleBook.setCreateTime(LocalDateTime.now());
        sampleBook.setUpdateTime(LocalDateTime.now());

        sampleCatalog = new CatalogVO();
        sampleCatalog.setId(1L);
        sampleCatalog.setName("Computer Science");
        sampleCatalog.setDescription("CS books");
    }

    // ========== GET /api/books ==========

    @Nested
    @DisplayName("GET /api/books")
    class ListBooksTests {

        @Test
        @DisplayName("should return all books when no catalogId param")
        void listAll() throws Exception {
            when(bookService.listAll()).thenReturn(List.of(sampleBook));

            mockMvc.perform(get("/api/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("success"))
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].title").value("Test Book"));
        }

        @Test
        @DisplayName("should return empty list when no books exist")
        void listAll_Empty() throws Exception {
            when(bookService.listAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("should filter by catalogId when catalog exists")
        void listByCatalogId_ValidCatalog() throws Exception {
            when(catalogService.getById(1L)).thenReturn(sampleCatalog);
            when(bookService.listByCatalogId(1L)).thenReturn(List.of(sampleBook));

            mockMvc.perform(get("/api/books").param("catalogId", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].id").value(1));

            verify(bookService).listByCatalogId(1L);
        }

        @Test
        @DisplayName("should return 400 when catalogId does not exist")
        void listByCatalogId_CatalogNotFound() throws Exception {
            when(catalogService.getById(999L)).thenReturn(null);

            mockMvc.perform(get("/api/books").param("catalogId", "999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== GET /api/books/{id} ==========

    @Nested
    @DisplayName("GET /api/books/{id}")
    class GetBookByIdTests {

        @Test
        @DisplayName("should return book when found")
        void getById_Found() throws Exception {
            when(bookService.getById(1L)).thenReturn(sampleBook);

            mockMvc.perform(get("/api/books/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("Test Book"))
                    .andExpect(jsonPath("$.data.author").value("Test Author"));
        }

        @Test
        @DisplayName("should return 404 when book not found")
        void getById_NotFound() throws Exception {
            when(bookService.getById(999L)).thenReturn(null);

            mockMvc.perform(get("/api/books/999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Book not found: 999"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== POST /api/books ==========

    @Nested
    @DisplayName("POST /api/books")
    class CreateBookTests {

        @Test
        @DisplayName("should create book and return 200")
        void create_Success() throws Exception {
            when(catalogService.getById(1L)).thenReturn(sampleCatalog);
            when(bookService.create(any(BookCreateDTO.class))).thenReturn(sampleBook);

            String body = """
                    {
                        "title": "Test Book",
                        "author": "Test Author",
                        "isbn": "978-0000000000",
                        "price": 29.99,
                        "catalogId": 1,
                        "description": "A test description"
                    }""";

            mockMvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("Test Book"));
        }

        @Test
        @DisplayName("should create book without catalogId")
        void create_NoCatalogId() throws Exception {
            when(bookService.create(any(BookCreateDTO.class))).thenAnswer(inv -> {
                BookVO vo = new BookVO();
                vo.setId(1L);
                vo.setTitle("No Catalog Book");
                vo.setCatalogId(null);
                return vo;
            });

            String body = "{\"title\": \"No Catalog Book\"}";

            mockMvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.title").value("No Catalog Book"))
                    .andExpect(jsonPath("$.data.catalogId").isEmpty());
        }

        @Test
        @DisplayName("should return 400 when catalogId does not exist")
        void create_CatalogNotFound() throws Exception {
            when(catalogService.getById(999L)).thenReturn(null);

            String body = """
                    {
                        "title": "Test Book",
                        "catalogId": 999
                    }""";

            mockMvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("should return 400 when service throws IllegalArgumentException")
        void create_ValidationError() throws Exception {
            when(catalogService.getById(1L)).thenReturn(sampleCatalog);
            when(bookService.create(any(BookCreateDTO.class)))
                    .thenThrow(new IllegalArgumentException("Book title is required"));

            String body = "{\"catalogId\": 1}";

            mockMvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").value("Book title is required"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== PUT /api/books/{id} ==========

    @Nested
    @DisplayName("PUT /api/books/{id}")
    class UpdateBookTests {

        @Test
        @DisplayName("should update book title without catalogId")
        void update_TitleOnly() throws Exception {
            sampleBook.setTitle("Updated Title");
            when(bookService.update(eq(1L), any(BookUpdateDTO.class))).thenReturn(sampleBook);

            String body = "{\"title\": \"Updated Title\"}";

            mockMvc.perform(put("/api/books/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.title").value("Updated Title"));
        }

        @Test
        @DisplayName("should update book with valid catalogId")
        void update_WithValidCatalogId() throws Exception {
            when(catalogService.getById(2L)).thenReturn(sampleCatalog);
            sampleBook.setCatalogId(2L);
            when(bookService.update(eq(1L), any(BookUpdateDTO.class))).thenReturn(sampleBook);

            String body = "{\"catalogId\": 2}";

            mockMvc.perform(put("/api/books/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.catalogId").value(2));
        }

        @Test
        @DisplayName("should return 400 when updating to non-existent catalogId")
        void update_CatalogNotFound() throws Exception {
            when(catalogService.getById(999L)).thenReturn(null);

            String body = "{\"catalogId\": 999}";

            mockMvc.perform(put("/api/books/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("should return 404 when book not found")
        void update_NotFound() throws Exception {
            when(bookService.update(eq(999L), any(BookUpdateDTO.class))).thenReturn(null);

            String body = "{\"title\": \"Ghost\"}";

            mockMvc.perform(put("/api/books/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Book not found: 999"));
        }
    }

    // ========== DELETE /api/books/{id} ==========

    @Nested
    @DisplayName("DELETE /api/books/{id}")
    class DeleteBookTests {

        @Test
        @DisplayName("should delete book and return 200")
        void delete_Success() throws Exception {
            when(bookService.delete(1L)).thenReturn(true);

            mockMvc.perform(delete("/api/books/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("should return 404 when book not found")
        void delete_NotFound() throws Exception {
            when(bookService.delete(999L)).thenReturn(false);

            mockMvc.perform(delete("/api/books/999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Book not found: 999"));
        }
    }
}
