package com.bookcatalog.controller;

import com.bookcatalog.dto.CatalogCreateDTO;
import com.bookcatalog.dto.CatalogUpdateDTO;
import com.bookcatalog.service.CatalogService;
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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogController.class)
@DisplayName("CatalogController API Tests")
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CatalogService catalogService;

    @Autowired
    private ObjectMapper objectMapper;

    private CatalogVO sampleCatalog;

    @BeforeEach
    void setUp() {
        sampleCatalog = new CatalogVO();
        sampleCatalog.setId(1L);
        sampleCatalog.setName("Computer Science");
        sampleCatalog.setDescription("CS related books");
        sampleCatalog.setCreateTime(LocalDateTime.now());
        sampleCatalog.setUpdateTime(LocalDateTime.now());
    }

    // ========== GET /api/catalogs ==========

    @Nested
    @DisplayName("GET /api/catalogs")
    class ListCatalogsTests {

        @Test
        @DisplayName("should return all catalogs")
        void listAll() throws Exception {
            when(catalogService.listAll()).thenReturn(List.of(sampleCatalog));

            mockMvc.perform(get("/api/catalogs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("success"))
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].name").value("Computer Science"))
                    .andExpect(jsonPath("$.data[0].description").value("CS related books"));
        }

        @Test
        @DisplayName("should return empty list when no catalogs exist")
        void listAll_Empty() throws Exception {
            when(catalogService.listAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/catalogs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== GET /api/catalogs/{id} ==========

    @Nested
    @DisplayName("GET /api/catalogs/{id}")
    class GetCatalogByIdTests {

        @Test
        @DisplayName("should return catalog when found")
        void getById_Found() throws Exception {
            when(catalogService.getById(1L)).thenReturn(sampleCatalog);

            mockMvc.perform(get("/api/catalogs/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("Computer Science"))
                    .andExpect(jsonPath("$.data.description").value("CS related books"));
        }

        @Test
        @DisplayName("should return 404 when catalog not found")
        void getById_NotFound() throws Exception {
            when(catalogService.getById(999L)).thenReturn(null);

            mockMvc.perform(get("/api/catalogs/999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== POST /api/catalogs ==========

    @Nested
    @DisplayName("POST /api/catalogs")
    class CreateCatalogTests {

        @Test
        @DisplayName("should create catalog and return 200")
        void create_Success() throws Exception {
            when(catalogService.create(any(CatalogCreateDTO.class))).thenReturn(sampleCatalog);

            String body = """
                    {
                        "name": "Computer Science",
                        "description": "CS related books"
                    }""";

            mockMvc.perform(post("/api/catalogs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("Computer Science"));
        }

        @Test
        @DisplayName("should return 400 when service throws IllegalArgumentException")
        void create_ValidationError() throws Exception {
            when(catalogService.create(any(CatalogCreateDTO.class)))
                    .thenThrow(new IllegalArgumentException("Catalog name is required"));

            String body = "{\"description\": \"No name provided\"}";

            mockMvc.perform(post("/api/catalogs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").value("Catalog name is required"))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    // ========== PUT /api/catalogs/{id} ==========

    @Nested
    @DisplayName("PUT /api/catalogs/{id}")
    class UpdateCatalogTests {

        @Test
        @DisplayName("should update catalog and return 200")
        void update_Success() throws Exception {
            sampleCatalog.setName("Updated Catalog");
            when(catalogService.update(eq(1L), any(CatalogUpdateDTO.class))).thenReturn(sampleCatalog);

            String body = "{\"name\": \"Updated Catalog\"}";

            mockMvc.perform(put("/api/catalogs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.name").value("Updated Catalog"));
        }

        @Test
        @DisplayName("should return 404 when catalog not found")
        void update_NotFound() throws Exception {
            when(catalogService.update(eq(999L), any(CatalogUpdateDTO.class))).thenReturn(null);

            String body = "{\"name\": \"Ghost\"}";

            mockMvc.perform(put("/api/catalogs/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"));
        }
    }

    // ========== DELETE /api/catalogs/{id} ==========

    @Nested
    @DisplayName("DELETE /api/catalogs/{id}")
    class DeleteCatalogTests {

        @Test
        @DisplayName("should delete catalog and return 200")
        void delete_Success() throws Exception {
            when(catalogService.delete(1L)).thenReturn(true);

            mockMvc.perform(delete("/api/catalogs/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("should return 404 when catalog not found")
        void delete_NotFound() throws Exception {
            when(catalogService.delete(999L)).thenReturn(false);

            mockMvc.perform(delete("/api/catalogs/999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("Catalog not found: 999"));
        }
    }
}
