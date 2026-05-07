package com.bookcatalog.service;

import static com.bookcatalog.common.AppConstants.INITIAL_ID;
import static com.bookcatalog.common.AppConstants.VALIDATION_NAME_REQUIRED;

import com.bookcatalog.dto.CatalogCreateDTO;
import com.bookcatalog.dto.CatalogUpdateDTO;
import com.bookcatalog.entity.Catalog;
import com.bookcatalog.factory.CatalogVOFactory;
import com.bookcatalog.factory.FactoryProvider;
import com.bookcatalog.vo.CatalogVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final ConcurrentHashMap<Long, Catalog> catalogMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(INITIAL_ID);
    private final CatalogVOFactory catalogFactory = FactoryProvider.getCatalogFactory();

    public List<CatalogVO> listAll() {
        return catalogMap.values().stream()
                .map(catalogFactory::createFromEntity)
                .collect(Collectors.toList());
    }

    public CatalogVO getById(Long id) {
        Catalog entity = catalogMap.get(id);
        return catalogFactory.createFromEntity(entity);
    }

    public CatalogVO create(CatalogCreateDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException(VALIDATION_NAME_REQUIRED);
        }
        Catalog entity = new Catalog();
        entity.setId(idGenerator.getAndIncrement());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        catalogMap.put(entity.getId(), entity);
        return catalogFactory.createFromEntity(entity);
    }

    public CatalogVO update(Long id, CatalogUpdateDTO dto) {
        Catalog entity = catalogMap.get(id);
        if (entity == null) {
            return null;
        }
        if (dto.getName() != null) entity.setName(dto.getName());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        entity.setUpdateTime(LocalDateTime.now());
        return catalogFactory.createFromEntity(entity);
    }

    public boolean delete(Long id) {
        return catalogMap.remove(id) != null;
    }
}
