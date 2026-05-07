package com.bookcatalog.service;

import com.bookcatalog.dto.BookCreateDTO;
import com.bookcatalog.dto.BookUpdateDTO;
import com.bookcatalog.vo.BookVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BookService Unit Tests")
class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }

    private BookCreateDTO buildCreateDTO(String title, String author, String isbn,
                                          BigDecimal price, Long catalogId, String description) {
        BookCreateDTO dto = new BookCreateDTO();
        dto.setTitle(title);
        dto.setAuthor(author);
        dto.setIsbn(isbn);
        dto.setPrice(price);
        dto.setCatalogId(catalogId);
        dto.setDescription(description);
        return dto;
    }

    private BookUpdateDTO buildUpdateDTO(String title, String author, String isbn,
                                          BigDecimal price, Long catalogId, String description) {
        BookUpdateDTO dto = new BookUpdateDTO();
        dto.setTitle(title);
        dto.setAuthor(author);
        dto.setIsbn(isbn);
        dto.setPrice(price);
        dto.setCatalogId(catalogId);
        dto.setDescription(description);
        return dto;
    }

    @Nested
    @DisplayName("listAll tests")
    class ListAllTests {

        @Test
        @DisplayName("should return empty list when no books exist")
        void listAll_Empty() {
            List<BookVO> result = bookService.listAll();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("should return all created books")
        void listAll_WithData() {
            bookService.create(buildCreateDTO("Book A", "Author A", null, null, null, null));
            bookService.create(buildCreateDTO("Book B", "Author B", null, null, null, null));

            List<BookVO> result = bookService.listAll();
            assertEquals(2, result.size());
        }
    }

    @Nested
    @DisplayName("listByCatalogId tests")
    class ListByCatalogIdTests {

        @Test
        @DisplayName("should filter books by catalog ID")
        void listByCatalogId_Filter() {
            bookService.create(buildCreateDTO("Book A", "Author A", null, null, 1L, null));
            bookService.create(buildCreateDTO("Book B", "Author B", null, null, 2L, null));
            bookService.create(buildCreateDTO("Book C", "Author C", null, null, 1L, null));

            List<BookVO> result = bookService.listByCatalogId(1L);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("should return empty list when no books match catalog ID")
        void listByCatalogId_NoMatch() {
            bookService.create(buildCreateDTO("Book A", "Author A", null, null, 1L, null));

            List<BookVO> result = bookService.listByCatalogId(999L);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getById tests")
    class GetByIdTests {

        @Test
        @DisplayName("should return book when found")
        void getById_Found() {
            BookVO created = bookService.create(buildCreateDTO("Test Book", "Author", "ISBN-001",
                    new BigDecimal("29.99"), 1L, "A test book"));

            BookVO result = bookService.getById(created.getId());
            assertNotNull(result);
            assertEquals("Test Book", result.getTitle());
            assertEquals("Author", result.getAuthor());
            assertEquals("ISBN-001", result.getIsbn());
            assertEquals(new BigDecimal("29.99"), result.getPrice());
            assertEquals(1L, result.getCatalogId());
            assertEquals("A test book", result.getDescription());
        }

        @Test
        @DisplayName("should return null when book not found")
        void getById_NotFound() {
            BookVO result = bookService.getById(999L);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("create tests")
    class CreateTests {

        @Test
        @DisplayName("should create book with auto-generated ID and timestamps")
        void create_Success() {
            BookVO result = bookService.create(buildCreateDTO("Test Book", "Author", null, null, null, null));

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("Test Book", result.getTitle());
            assertEquals("Author", result.getAuthor());
            assertNotNull(result.getCreateTime());
            assertNotNull(result.getUpdateTime());
        }

        @Test
        @DisplayName("should auto-increment IDs")
        void create_AutoIdIncrement() {
            BookVO b1 = bookService.create(buildCreateDTO("Book 1", "A1", null, null, null, null));
            BookVO b2 = bookService.create(buildCreateDTO("Book 2", "A2", null, null, null, null));
            BookVO b3 = bookService.create(buildCreateDTO("Book 3", "A3", null, null, null, null));

            assertEquals(1L, b1.getId());
            assertEquals(2L, b2.getId());
            assertEquals(3L, b3.getId());
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when title is null")
        void create_TitleNull() {
            BookCreateDTO dto = buildCreateDTO(null, "Author", null, null, null, null);
            assertThrows(IllegalArgumentException.class, () -> bookService.create(dto));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when title is blank")
        void create_TitleBlank() {
            BookCreateDTO dto = buildCreateDTO("   ", "Author", null, null, null, null);
            assertThrows(IllegalArgumentException.class, () -> bookService.create(dto));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when title is empty")
        void create_TitleEmpty() {
            BookCreateDTO dto = buildCreateDTO("", "Author", null, null, null, null);
            assertThrows(IllegalArgumentException.class, () -> bookService.create(dto));
        }

        @Test
        @DisplayName("should persist book in service after create")
        void create_PersistedToList() {
            bookService.create(buildCreateDTO("Book", "A", null, null, null, null));
            assertEquals(1, bookService.listAll().size());
        }
    }

    @Nested
    @DisplayName("update tests")
    class UpdateTests {

        @Test
        @DisplayName("should update all provided fields")
        void update_AllFields() {
            BookVO created = bookService.create(buildCreateDTO("Old Title", "Old Author", "OLD-ISBN",
                    new BigDecimal("10.00"), 1L, "Old desc"));

            BookUpdateDTO updateDTO = buildUpdateDTO("New Title", "New Author", "NEW-ISBN",
                    new BigDecimal("20.00"), 2L, "New desc");
            BookVO result = bookService.update(created.getId(), updateDTO);

            assertNotNull(result);
            assertEquals("New Title", result.getTitle());
            assertEquals("New Author", result.getAuthor());
            assertEquals("NEW-ISBN", result.getIsbn());
            assertEquals(new BigDecimal("20.00"), result.getPrice());
            assertEquals(2L, result.getCatalogId());
            assertEquals("New desc", result.getDescription());
        }

        @Test
        @DisplayName("should only update non-null fields (partial update)")
        void update_PartialUpdate() {
            BookVO created = bookService.create(buildCreateDTO("Old Title", "Old Author", "OLD-ISBN",
                    new BigDecimal("10.00"), 1L, "Old desc"));

            BookUpdateDTO updateDTO = buildUpdateDTO("New Title", null, null, null, null, null);
            BookVO result = bookService.update(created.getId(), updateDTO);

            assertEquals("New Title", result.getTitle());
            assertEquals("Old Author", result.getAuthor());   // preserved
            assertEquals("OLD-ISBN", result.getIsbn());        // preserved
            assertEquals(new BigDecimal("10.00"), result.getPrice()); // preserved
            assertEquals(1L, result.getCatalogId());           // preserved
            assertEquals("Old desc", result.getDescription()); // preserved
        }

        @Test
        @DisplayName("should update updateTime on modification")
        void update_UpdateTimeChanged() {
            BookVO created = bookService.create(buildCreateDTO("Title", "Author", null, null, null, null));

            BookUpdateDTO updateDTO = buildUpdateDTO("New Title", null, null, null, null, null);
            BookVO result = bookService.update(created.getId(), updateDTO);

            assertNotNull(result.getUpdateTime());
            assertTrue(!result.getUpdateTime().isBefore(created.getUpdateTime()));
        }

        @Test
        @DisplayName("should return null when book not found")
        void update_NotFound() {
            BookUpdateDTO updateDTO = buildUpdateDTO("Title", null, null, null, null, null);
            BookVO result = bookService.update(999L, updateDTO);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("delete tests")
    class DeleteTests {

        @Test
        @DisplayName("should return true when book deleted successfully")
        void delete_Success() {
            BookVO created = bookService.create(buildCreateDTO("Title", "Author", null, null, null, null));
            boolean deleted = bookService.delete(created.getId());
            assertTrue(deleted);
        }

        @Test
        @DisplayName("should return false when book not found")
        void delete_NotFound() {
            boolean deleted = bookService.delete(999L);
            assertFalse(deleted);
        }

        @Test
        @DisplayName("should remove book from list after delete")
        void delete_RemovedFromList() {
            BookVO created = bookService.create(buildCreateDTO("Title", "Author", null, null, null, null));
            bookService.delete(created.getId());

            List<BookVO> list = bookService.listAll();
            assertTrue(list.isEmpty());
        }

        @Test
        @DisplayName("should return null on getById after delete")
        void delete_GetByIdReturnsNull() {
            BookVO created = bookService.create(buildCreateDTO("Title", "Author", null, null, null, null));
            bookService.delete(created.getId());

            assertNull(bookService.getById(created.getId()));
        }
    }

    @Nested
    @DisplayName("Integration flow tests")
    class FlowTests {

        @Test
        @DisplayName("full CRUD lifecycle")
        void fullCrudLifecycle() {
            // Create
            BookVO created = bookService.create(buildCreateDTO("Book", "Author", "ISBN",
                    new BigDecimal("19.99"), 1L, "Description"));
            assertNotNull(created);
            assertEquals(1, bookService.listAll().size());

            // Read
            BookVO read = bookService.getById(created.getId());
            assertEquals("Book", read.getTitle());

            // Update
            BookUpdateDTO update = buildUpdateDTO("Updated Book", null, null, null, null, null);
            BookVO updated = bookService.update(created.getId(), update);
            assertEquals("Updated Book", updated.getTitle());

            // Delete
            assertTrue(bookService.delete(created.getId()));
            assertEquals(0, bookService.listAll().size());
            assertNull(bookService.getById(created.getId()));
        }
    }
}
