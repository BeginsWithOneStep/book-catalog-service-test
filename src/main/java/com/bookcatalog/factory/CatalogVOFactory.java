package com.bookcatalog.factory;

import com.bookcatalog.entity.Catalog;
import com.bookcatalog.vo.CatalogVO;

public class CatalogVOFactory implements VOFactory<Catalog, CatalogVO> {

    @Override
    public CatalogVO createFromEntity(Catalog entity) {
        if (entity == null) {
            return null;
        }
        CatalogVO vo = new CatalogVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setDescription(entity.getDescription());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }
}
