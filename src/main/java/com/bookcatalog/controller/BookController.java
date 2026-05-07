package com.bookcatalog.controller;

import static com.bookcatalog.common.AppConstants.CODE_BAD_REQUEST;
import static com.bookcatalog.common.AppConstants.CODE_NOT_FOUND;
import static com.bookcatalog.common.AppConstants.MSG_CATALOG_NOT_FOUND;
import static com.bookcatalog.common.AppConstants.MSG_NOT_FOUND;

import com.bookcatalog.common.Result;
import com.bookcatalog.dto.BookCreateDTO;
import com.bookcatalog.dto.BookUpdateDTO;
import com.bookcatalog.service.BookService;
import com.bookcatalog.service.CatalogService;
import com.bookcatalog.vo.BookVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Book management REST controller.
 * Provides CRUD APIs for book catalog operations.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final CatalogService catalogService;

    public BookController(BookService bookService, CatalogService catalogService) {
        this.bookService = bookService;
        this.catalogService = catalogService;
    }

    /**
     * List all books, optionally filtered by catalog.
     * Validates the catalog exists when catalogId is provided.
     *
     * @param catalogId optional catalog ID filter
     * @return list of books
     */
    @GetMapping
    public Result<List<BookVO>> list(@RequestParam(required = false) Long catalogId) {
        if (catalogId != null) {
            if (catalogService.getById(catalogId) == null) {
                return Result.fail(CODE_BAD_REQUEST, MSG_CATALOG_NOT_FOUND + catalogId);
            }
            return Result.success(bookService.listByCatalogId(catalogId));
        }
        return Result.success(bookService.listAll());
    }

    /**
     * Get a book by its ID.
     *
     * @param id book ID
     * @return book details, or 404 if not found
     */
    @GetMapping("/{id}")
    public Result<BookVO> getById(@PathVariable Long id) {
        BookVO book = bookService.getById(id);
        if (book == null) {
            return Result.fail(CODE_NOT_FOUND, "Book" + MSG_NOT_FOUND + id);
        }
        return Result.success(book);
    }

    /**
     * Create a new book.
     * Validates the catalog exists when catalogId is provided.
     *
     * @param dto book creation parameters
     * @return created book, or 400 if title is missing or catalog not found
     */
    @PostMapping
    public Result<BookVO> create(@RequestBody BookCreateDTO dto) {
        try {
            if (dto.getCatalogId() != null && catalogService.getById(dto.getCatalogId()) == null) {
                return Result.fail(CODE_BAD_REQUEST, MSG_CATALOG_NOT_FOUND + dto.getCatalogId());
            }
            return Result.success(bookService.create(dto));
        } catch (IllegalArgumentException e) {
            return Result.fail(CODE_BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * Update an existing book. Only non-null fields will be updated.
     * Validates the catalog exists when catalogId is provided in the update.
     *
     * @param id  book ID
     * @param dto book update parameters (partial update supported)
     * @return updated book, or 404 if not found
     */
    @PutMapping("/{id}")
    public Result<BookVO> update(@PathVariable Long id, @RequestBody BookUpdateDTO dto) {
        if (dto.getCatalogId() != null && catalogService.getById(dto.getCatalogId()) == null) {
            return Result.fail(CODE_BAD_REQUEST, MSG_CATALOG_NOT_FOUND + dto.getCatalogId());
        }
        BookVO updated = bookService.update(id, dto);
        if (updated == null) {
            return Result.fail(CODE_NOT_FOUND, "Book" + MSG_NOT_FOUND + id);
        }
        return Result.success(updated);
    }

    /**
     * Delete a book by its ID.
     *
     * @param id book ID
     * @return success result, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean deleted = bookService.delete(id);
        if (!deleted) {
            return Result.fail(CODE_NOT_FOUND, "Book" + MSG_NOT_FOUND + id);
        }
        return Result.success();
    }
}
