package com.bookcatalog.factory;

import com.bookcatalog.entity.Book;
import com.bookcatalog.entity.Catalog;
import com.bookcatalog.vo.BookVO;
import com.bookcatalog.vo.CatalogVO;

public class FactoryProvider {

    private static final BookVOFactory bookFactory = new BookVOFactory();
    private static final CatalogVOFactory catalogFactory = new CatalogVOFactory();

    private FactoryProvider() {}

    public static BookVOFactory getBookFactory() {
        return bookFactory;
    }

    public static CatalogVOFactory getCatalogFactory() {
        return catalogFactory;
    }
}
