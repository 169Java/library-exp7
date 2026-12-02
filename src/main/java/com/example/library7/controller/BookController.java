package com.example.library7.controller;

import com.example.library7.common.ApiResponse;
import com.example.library7.common.LibraryConstants;
import com.example.library7.common.PageResult;
import com.example.library7.dto.BookQueryRequest;
import com.example.library7.dto.BookSaveRequest;
import com.example.library7.entity.Book;
import com.example.library7.service.AuthService;
import com.example.library7.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 图书管理接口：公开检索、管理员多条件分页、上架、下架、编辑与逻辑删除。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Validated
@RestController
@RequestMapping("/api/books")
@Tag(name = "02. 图书管理", description = "图书检索（公开）与上架、下架、编辑（管理员）")
public class BookController {

    private final BookService bookService;
    private final AuthService authService;

    public BookController(BookService bookService, AuthService authService) {
        this.bookService = bookService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "读者端多条件分页检索", description = "仅返回上架图书，支持书名、作者、ISBN、分类组合查询")
    public ApiResponse<PageResult<Book>> list(@Valid BookQueryRequest query) {
        return ApiResponse.ok(bookService.page(query, true));
    }

    @GetMapping("/manage")
    @Operation(summary = "管理端多条件分页检索", description = "包含下架图书，可按 status=1/0 筛选")
    public ApiResponse<PageResult<Book>> manage(@Valid BookQueryRequest query,
                                                HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(bookService.page(query, false));
    }

    @GetMapping("/stats")
    @Operation(summary = "馆藏统计")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.ok(bookService.stats());
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询图书详情")
    public ApiResponse<Book> detail(@PathVariable Long id) {
        return ApiResponse.ok(bookService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增图书并上架（管理员）")
    public ApiResponse<Book> create(@Valid @RequestBody BookSaveRequest body,
                                    HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(bookService.create(body));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑图书（管理员）")
    public ApiResponse<Book> update(@PathVariable Long id,
                                    @Valid @RequestBody BookSaveRequest body,
                                    HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(bookService.update(id, body));
    }

    @PutMapping("/{id}/shelf")
    @Operation(summary = "上架图书（管理员）")
    public ApiResponse<Book> shelf(@PathVariable Long id, HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(bookService.updateStatus(id, LibraryConstants.BOOK_ON_SHELF));
    }

    @PutMapping("/{id}/unshelf")
    @Operation(summary = "下架图书（管理员）", description = "下架后读者端不可见、不可借，已借出的书仍可归还")
    public ApiResponse<Book> unshelf(@PathVariable Long id, HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(bookService.updateStatus(id, LibraryConstants.BOOK_OFF_SHELF));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "逻辑删除图书（管理员）", description = "存在未归还记录时禁止删除")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        authService.requireAdmin(request);
        bookService.delete(id);
        return ApiResponse.ok();
    }
}
