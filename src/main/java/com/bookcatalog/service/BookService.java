package com.bookcatalog.service;

import static com.bookcatalog.common.AppConstants.INITIAL_ID;
import static com.bookcatalog.common.AppConstants.VALIDATION_TITLE_REQUIRED;

import com.bookcatalog.dto.BookCreateDTO;
import com.bookcatalog.dto.BookUpdateDTO;
import com.bookcatalog.entity.Book;
import com.bookcatalog.factory.BookVOFactory;
import com.bookcatalog.factory.FactoryProvider;
import com.bookcatalog.vo.BookVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final ConcurrentHashMap<Long, Book> bookMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(INITIAL_ID);
    private final BookVOFactory bookFactory = FactoryProvider.getBookFactory();

    public List<BookVO> listAll() {
        return bookMap.values().stream()
                .map(bookFactory::createFromEntity)
                .collect(Collectors.toList());
    }

    public List<BookVO> listByCatalogId(Long catalogId) {
        return bookMap.values().stream()
                .filter(book -> catalogId.equals(book.getCatalogId()))
                .map(bookFactory::createFromEntity)
                .collect(Collectors.toList());
    }

    public BookVO getById(Long id) {
        Book entity = bookMap.get(id);
        return bookFactory.createFromEntity(entity);
    }

    public BookVO create(BookCreateDTO dto) {
        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException(VALIDATION_TITLE_REQUIRED);
        }
        Book entity = new Book();
        entity.setId(idGenerator.getAndIncrement());
        entity.setTitle(dto.getTitle());
        entity.setAuthor(dto.getAuthor());
        entity.setIsbn(dto.getIsbn());
        entity.setPrice(dto.getPrice());
        entity.setCatalogId(dto.getCatalogId());
        entity.setDescription(dto.getDescription());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        bookMap.put(entity.getId(), entity);
        return bookFactory.createFromEntity(entity);
    }

    public BookVO update(Long id, BookUpdateDTO dto) {
        Book entity = bookMap.get(id);
        if (entity == null) {
            return null;
        }
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getAuthor() != null) entity.setAuthor(dto.getAuthor());
        if (dto.getIsbn() != null) entity.setIsbn(dto.getIsbn());
        if (dto.getPrice() != null) entity.setPrice(dto.getPrice());
        if (dto.getCatalogId() != null) entity.setCatalogId(dto.getCatalogId());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        entity.setUpdateTime(LocalDateTime.now());
        return bookFactory.createFromEntity(entity);
    }

    public boolean delete(Long id) {
        return bookMap.remove(id) != null;
    }
}
