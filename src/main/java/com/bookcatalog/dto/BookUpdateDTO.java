package com.bookcatalog.dto;

import java.math.BigDecimal;

public class BookUpdateDTO {
    private String title;
    private String author;
    private String isbn;
    private BigDecimal price;
    private Long catalogId;
    private String description;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
