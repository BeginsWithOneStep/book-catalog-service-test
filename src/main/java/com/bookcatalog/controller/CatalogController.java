package com.bookcatalog.controller;

import static com.bookcatalog.common.AppConstants.CODE_BAD_REQUEST;
import static com.bookcatalog.common.AppConstants.CODE_NOT_FOUND;
import static com.bookcatalog.common.AppConstants.MSG_NOT_FOUND;

import com.bookcatalog.common.Result;
import com.bookcatalog.dto.CatalogCreateDTO;
import com.bookcatalog.dto.CatalogUpdateDTO;
import com.bookcatalog.service.CatalogService;
import com.bookcatalog.vo.CatalogVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Catalog management REST controller.
 * Provides CRUD APIs for book catalog classification.
 */
@RestController
@RequestMapping("/api/catalogs")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * List all catalogs.
     *
     * @return list of catalogs
     */
    @GetMapping
    public Result<List<CatalogVO>> list() {
        return Result.success(catalogService.listAll());
    }

    /**
     * Get a catalog by its ID.
     *
     * @param id catalog ID
     * @return catalog details, or 404 if not found
     */
    @GetMapping("/{id}")
    public Result<CatalogVO> getById(@PathVariable Long id) {
        CatalogVO catalog = catalogService.getById(id);
        if (catalog == null) {
            return Result.fail(CODE_NOT_FOUND, "Catalog" + MSG_NOT_FOUND + id);
        }
        return Result.success(catalog);
    }

    /**
     * Create a new catalog.
     *
     * @param dto catalog creation parameters
     * @return created catalog, or 400 if name is missing
     */
    @PostMapping
    public Result<CatalogVO> create(@RequestBody CatalogCreateDTO dto) {
        try {
            return Result.success(catalogService.create(dto));
        } catch (IllegalArgumentException e) {
            return Result.fail(CODE_BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * Update an existing catalog. Only non-null fields will be updated.
     *
     * @param id  catalog ID
     * @param dto catalog update parameters (partial update supported)
     * @return updated catalog, or 404 if not found
     */
    @PutMapping("/{id}")
    public Result<CatalogVO> update(@PathVariable Long id, @RequestBody CatalogUpdateDTO dto) {
        CatalogVO updated = catalogService.update(id, dto);
        if (updated == null) {
            return Result.fail(CODE_NOT_FOUND, "Catalog" + MSG_NOT_FOUND + id);
        }
        return Result.success(updated);
    }

    /**
     * Delete a catalog by its ID.
     *
     * @param id catalog ID
     * @return success result, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean deleted = catalogService.delete(id);
        if (!deleted) {
            return Result.fail(CODE_NOT_FOUND, "Catalog" + MSG_NOT_FOUND + id);
        }
        return Result.success();
    }
}
