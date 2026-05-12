package com.lab.equipment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.Result;
import com.lab.equipment.entity.BorrowRecord;
import com.lab.equipment.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping("/apply")
    public Result<?> applyBorrow(@RequestBody BorrowRecord record, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        record.setUserId(userId);
        borrowService.applyBorrow(record);
        return Result.success();
    }

    @PostMapping("/{id}/approve")
    public Result<?> approveBorrow(@PathVariable Long id, HttpServletRequest request) {
        Long approveUserId = (Long) request.getAttribute("userId");
        borrowService.approveBorrow(id, approveUserId);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    public Result<?> rejectBorrow(@PathVariable Long id, @RequestBody Map<String, String> params,
                                   HttpServletRequest request) {
        Long approveUserId = (Long) request.getAttribute("userId");
        String reason = params.get("reason");
        borrowService.rejectBorrow(id, approveUserId, reason);
        return Result.success();
    }

    @PostMapping("/{id}/return")
    public Result<?> returnDevice(@PathVariable Long id) {
        borrowService.returnDevice(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<BorrowRecord>> listBorrowRecords(@RequestParam(defaultValue = "1") int current,
                                                         @RequestParam(defaultValue = "10") int size,
                                                         @RequestParam(required = false) Long userId,
                                                         @RequestParam(required = false) String status,
                                                         @RequestParam(required = false) Long deviceId) {
        Page<BorrowRecord> page = borrowService.listBorrowRecords(current, size, userId, status, deviceId);
        return Result.success(page);
    }

    @GetMapping("/pending")
    public Result<List<BorrowRecord>> getPendingRecords() {
        List<BorrowRecord> records = borrowService.getPendingRecords();
        return Result.success(records);
    }

    @GetMapping("/my-records")
    public Result<Page<BorrowRecord>> getMyRecords(@RequestParam(defaultValue = "1") int current,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<BorrowRecord> page = borrowService.listBorrowRecords(current, size, userId, null, null);
        return Result.success(page);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = borrowService.getBorrowStatistics();
        return Result.success(stats);
    }
}
