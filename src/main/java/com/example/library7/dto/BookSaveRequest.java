package com.example.library7.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 图书新增/编辑请求：所有写操作参数在此集中校验，Controller 只负责接收与转交。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public class BookSaveRequest {

    @NotBlank(message = "书名不能为空")
    @Size(max = 100, message = "书名不能超过 100 个字符")
    private String title;

    @NotBlank(message = "作者不能为空")
    @Size(max = 100, message = "作者不能超过 100 个字符")
    private String author;

    @NotBlank(message = "ISBN 不能为空")
    @Size(max = 32, message = "ISBN 不能超过 32 个字符")
    private String isbn;

    @Size(max = 100, message = "出版社不能超过 100 个字符")
    private String publisher;

    @Size(max = 50, message = "分类不能超过 50 个字符")
    private String category;

    @DecimalMin(value = "0.00", message = "价格不能为负数")
    private BigDecimal price;

    @NotNull(message = "馆藏总数不能为空")
    @Min(value = 0, message = "馆藏总数不能为负数")
    @Max(value = 9999, message = "馆藏总数不能超过 9999")
    private Integer totalCopies;

    @Size(max = 500, message = "简介不能超过 500 个字符")
    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
