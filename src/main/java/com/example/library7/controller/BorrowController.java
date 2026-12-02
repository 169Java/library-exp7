package com.example.library7.controller;

import com.example.library7.common.ApiResponse;
import com.example.library7.common.LoginUser;
import com.example.library7.entity.BorrowRecord;
import com.example.library7.service.AuthService;
import com.example.library7.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 借阅管理接口：借阅、归还、续借、逾期查询与借阅记录。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Validated
@RestController
@RequestMapping("/api/borrows")
@Tag(name = "04. 借阅管理", description = "读者借阅、归还、续借，管理员查看逾期与全部记录")
public class BorrowController {

    private final BorrowService borrowService;
    private final AuthService authService;

    public BorrowController(BorrowService borrowService, AuthService authService) {
        this.borrowService = borrowService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "借阅图书（读者）", description = "校验借阅上限、重复借阅、逾期记录与库存")
    public ApiResponse<BorrowRecord> borrow(@RequestParam @Positive(message = "图书 ID 必须为正数") Long bookId,
                                            HttpServletRequest request) {
        LoginUser user = authService.requireReader(request);
        return ApiResponse.ok(borrowService.borrow(user, bookId));
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "归还图书", description = "读者归还自己的记录，管理员也可代为归还")
    public ApiResponse<BorrowRecord> returnBook(@PathVariable Long id, HttpServletRequest request) {
        LoginUser user = authService.requireLogin(request);
        return ApiResponse.ok(borrowService.returnBook(user, id));
    }

    @PutMapping("/{id}/renew")
    @Operation(summary = "续借图书", description = "未逾期且未超过 2 次时可续借，每次延长 30 天")
    public ApiResponse<BorrowRecord> renew(@PathVariable Long id, HttpServletRequest request) {
        LoginUser user = authService.requireLogin(request);
        return ApiResponse.ok(borrowService.renew(user, id));
    }

    @GetMapping("/my")
    @Operation(summary = "我的借阅记录（读者）")
    public ApiResponse<List<BorrowRecord>> myRecords(HttpServletRequest request) {
        LoginUser user = authService.requireReader(request);
        return ApiResponse.ok(borrowService.myRecords(user.getId()));
    }

    @GetMapping("/overdue")
    @Operation(summary = "逾期未还记录（管理员）")
    public ApiResponse<List<BorrowRecord>> overdue(@RequestParam(required = false) String keyword,
                                                   HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(borrowService.overdueRecords(keyword));
    }

    @GetMapping
    @Operation(summary = "全部借阅记录（管理员）")
    public ApiResponse<List<BorrowRecord>> allRecords(
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(borrowService.allRecords(keyword));
    }
}
