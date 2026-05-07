package com.bookcatalog.service;

import com.bookcatalog.dto.CatalogCreateDTO;
import com.bookcatalog.dto.CatalogUpdateDTO;
import com.bookcatalog.vo.CatalogVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CatalogService Unit Tests")
class CatalogServiceTest {

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new CatalogService();
    }

    private CatalogCreateDTO buildCreateDTO(String name, String description) {
        CatalogCreateDTO dto = new CatalogCreateDTO();
        dto.setName(name);
        dto.setDescription(description);
        return dto;
    }

    private CatalogUpdateDTO buildUpdateDTO(String name, String description) {
        CatalogUpdateDTO dto = new CatalogUpdateDTO();
        dto.setName(name);
        dto.setDescription(description);
        return dto;
    }

    @Nested
    @DisplayName("listAll tests")
    class ListAllTests {

        @Test
        @DisplayName("should return empty list when no catalogs exist")
        void listAll_Empty() {
            List<CatalogVO> result = catalogService.listAll();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("should return all created catalogs")
        void listAll_WithData() {
            catalogService.create(buildCreateDTO("Catalog A", "Desc A"));
            catalogService.create(buildCreateDTO("Catalog B", "Desc B"));

            List<CatalogVO> result = catalogService.listAll();
            assertEquals(2, result.size());
        }
    }

    @Nested
    @DisplayName("getById tests")
    class GetByIdTests {

        @Test
        @DisplayName("should return catalog when found")
        void getById_Found() {
            CatalogVO created = catalogService.create(buildCreateDTO("Computer Science", "CS related books"));

            CatalogVO result = catalogService.getById(created.getId());
            assertNotNull(result);
            assertEquals("Computer Science", result.getName());
            assertEquals("CS related books", result.getDescription());
        }

        @Test
        @DisplayName("should return null when catalog not found")
        void getById_NotFound() {
            CatalogVO result = catalogService.getById(999L);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("create tests")
    class CreateTests {

        @Test
        @DisplayName("should create catalog with auto-generated ID and timestamps")
        void create_Success() {
            CatalogVO result = catalogService.create(buildCreateDTO("Computer Science", "CS books"));

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("Computer Science", result.getName());
            assertEquals("CS books", result.getDescription());
            assertNotNull(result.getCreateTime());
            assertNotNull(result.getUpdateTime());
        }

        @Test
        @DisplayName("should create catalog with null description")
        void create_NullDescription() {
            CatalogVO result = catalogService.create(buildCreateDTO("Literature", null));

            assertEquals(1L, result.getId());
            assertEquals("Literature", result.getName());
            assertNull(result.getDescription());
        }

        @Test
        @DisplayName("should auto-increment IDs")
        void create_AutoIdIncrement() {
            CatalogVO c1 = catalogService.create(buildCreateDTO("Cat 1", null));
            CatalogVO c2 = catalogService.create(buildCreateDTO("Cat 2", null));
            CatalogVO c3 = catalogService.create(buildCreateDTO("Cat 3", null));

            assertEquals(1L, c1.getId());
            assertEquals(2L, c2.getId());
            assertEquals(3L, c3.getId());
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when name is null")
        void create_NameNull() {
            CatalogCreateDTO dto = buildCreateDTO(null, "Description");
            assertThrows(IllegalArgumentException.class, () -> catalogService.create(dto));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when name is blank")
        void create_NameBlank() {
            CatalogCreateDTO dto = buildCreateDTO("   ", "Description");
            assertThrows(IllegalArgumentException.class, () -> catalogService.create(dto));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when name is empty")
        void create_NameEmpty() {
            CatalogCreateDTO dto = buildCreateDTO("", "Description");
            assertThrows(IllegalArgumentException.class, () -> catalogService.create(dto));
        }

        @Test
        @DisplayName("should persist catalog in service after create")
        void create_PersistedToList() {
            catalogService.create(buildCreateDTO("Catalog", null));
            assertEquals(1, catalogService.listAll().size());
        }
    }

    @Nested
    @DisplayName("update tests")
    class UpdateTests {

        @Test
        @DisplayName("should update all provided fields")
        void update_AllFields() {
            CatalogVO created = catalogService.create(buildCreateDTO("Old Name", "Old Desc"));

            CatalogUpdateDTO updateDTO = buildUpdateDTO("New Name", "New Desc");
            CatalogVO result = catalogService.update(created.getId(), updateDTO);

            assertNotNull(result);
            assertEquals("New Name", result.getName());
            assertEquals("New Desc", result.getDescription());
        }

        @Test
        @DisplayName("should only update non-null fields (partial update)")
        void update_PartialUpdate() {
            CatalogVO created = catalogService.create(buildCreateDTO("Old Name", "Old Desc"));

            CatalogUpdateDTO updateDTO = buildUpdateDTO("New Name", null);
            CatalogVO result = catalogService.update(created.getId(), updateDTO);

            assertEquals("New Name", result.getName());
            assertEquals("Old Desc", result.getDescription()); // preserved
        }

        @Test
        @DisplayName("should only update description, keep name unchanged")
        void update_OnlyDescription() {
            CatalogVO created = catalogService.create(buildCreateDTO("Name", "Old Desc"));

            CatalogUpdateDTO updateDTO = buildUpdateDTO(null, "New Desc");
            CatalogVO result = catalogService.update(created.getId(), updateDTO);

            assertEquals("Name", result.getName());            // preserved
            assertEquals("New Desc", result.getDescription());
        }

        @Test
        @DisplayName("should update updateTime on modification")
        void update_UpdateTimeChanged() {
            CatalogVO created = catalogService.create(buildCreateDTO("Name", "Desc"));

            CatalogUpdateDTO updateDTO = buildUpdateDTO("New Name", null);
            CatalogVO result = catalogService.update(created.getId(), updateDTO);

            assertNotNull(result.getUpdateTime());
            assertTrue(!result.getUpdateTime().isBefore(created.getUpdateTime()));
        }

        @Test
        @DisplayName("should return null when catalog not found")
        void update_NotFound() {
            CatalogUpdateDTO updateDTO = buildUpdateDTO("Name", null);
            CatalogVO result = catalogService.update(999L, updateDTO);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("delete tests")
    class DeleteTests {

        @Test
        @DisplayName("should return true when catalog deleted successfully")
        void delete_Success() {
            CatalogVO created = catalogService.create(buildCreateDTO("Name", "Desc"));
            boolean deleted = catalogService.delete(created.getId());
            assertTrue(deleted);
        }

        @Test
        @DisplayName("should return false when catalog not found")
        void delete_NotFound() {
            boolean deleted = catalogService.delete(999L);
            assertFalse(deleted);
        }

        @Test
        @DisplayName("should remove catalog from list after delete")
        void delete_RemovedFromList() {
            CatalogVO created = catalogService.create(buildCreateDTO("Name", "Desc"));
            catalogService.delete(created.getId());

            List<CatalogVO> list = catalogService.listAll();
            assertTrue(list.isEmpty());
        }

        @Test
        @DisplayName("should return null on getById after delete")
        void delete_GetByIdReturnsNull() {
            CatalogVO created = catalogService.create(buildCreateDTO("Name", "Desc"));
            catalogService.delete(created.getId());

            assertNull(catalogService.getById(created.getId()));
        }
    }

    @Nested
    @DisplayName("Integration flow tests")
    class FlowTests {

        @Test
        @DisplayName("full CRUD lifecycle")
        void fullCrudLifecycle() {
            // Create
            CatalogVO created = catalogService.create(buildCreateDTO("Catalog", "Description"));
            assertNotNull(created);
            assertEquals(1, catalogService.listAll().size());

            // Read
            CatalogVO read = catalogService.getById(created.getId());
            assertEquals("Catalog", read.getName());

            // Update
            CatalogUpdateDTO update = buildUpdateDTO("Updated Catalog", null);
            CatalogVO updated = catalogService.update(created.getId(), update);
            assertEquals("Updated Catalog", updated.getName());

            // Delete
            assertTrue(catalogService.delete(created.getId()));
            assertEquals(0, catalogService.listAll().size());
            assertNull(catalogService.getById(created.getId()));
        }
    }
}
