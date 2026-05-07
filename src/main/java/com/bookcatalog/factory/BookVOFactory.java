package com.bookcatalog.factory;

import com.bookcatalog.entity.Book;
import com.bookcatalog.vo.BookVO;

public class BookVOFactory implements VOFactory<Book, BookVO> {

    @Override
    public BookVO createFromEntity(Book entity) {
        if (entity == null) {
            return null;
        }
        BookVO vo = new BookVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setAuthor(entity.getAuthor());
        vo.setIsbn(entity.getIsbn());
        vo.setPrice(entity.getPrice());
        vo.setCatalogId(entity.getCatalogId());
        vo.setDescription(entity.getDescription());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }
}
