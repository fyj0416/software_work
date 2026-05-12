package com.lab.equipment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.BusinessException;
import com.lab.equipment.entity.BorrowRecord;
import com.lab.equipment.entity.Device;
import com.lab.equipment.mapper.BorrowRecordMapper;
import com.lab.equipment.mapper.DeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private DeviceMapper deviceMapper;

    @Transactional
    public void applyBorrow(BorrowRecord record) {
        Device device = deviceMapper.selectById(record.getDeviceId());
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        if (!"IDLE".equals(device.getStatus())) {
            throw new BusinessException("设备当前不可借用");
        }
        
        record.setStatus("PENDING");
        borrowRecordMapper.insert(record);
    }

    @Transactional
    public void approveBorrow(Long recordId, Long approveUserId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借用记录不存在");
        }
        
        Device device = deviceMapper.selectById(record.getDeviceId());
        if (!"IDLE".equals(device.getStatus())) {
            throw new BusinessException("设备已被借用");
        }
        
        record.setStatus("APPROVED");
        record.setApproveUserId(approveUserId);
        record.setApproveTime(LocalDateTime.now());
        record.setBorrowTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
        
        device.setStatus("IN_USE");
        device.setCurrentBorrowerId(record.getUserId());
        deviceMapper.updateById(device);
    }

    public void rejectBorrow(Long recordId, Long approveUserId, String reason) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        record.setStatus("REJECTED");
        record.setApproveUserId(approveUserId);
        record.setApproveTime(LocalDateTime.now());
        record.setRejectReason(reason);
        borrowRecordMapper.updateById(record);
    }

    @Transactional
    public void returnDevice(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借用记录不存在");
        }
        
        record.setStatus("RETURNED");
        record.setActualReturnTime(LocalDateTime.now());
        
        if (record.getActualReturnTime().isAfter(record.getExpectedReturnTime())) {
            record.setIsOverdue(1);
        }
        
        borrowRecordMapper.updateById(record);
        
        Device device = deviceMapper.selectById(record.getDeviceId());
        device.setStatus("IDLE");
        device.setCurrentBorrowerId(null);
        deviceMapper.updateById(device);
    }

    public Page<BorrowRecord> listBorrowRecords(int current, int size, Long userId, 
                                                 String status, Long deviceId) {
        Page<BorrowRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) {
            wrapper.eq(BorrowRecord::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(BorrowRecord::getStatus, status);
        }
        if (deviceId != null) {
            wrapper.eq(BorrowRecord::getDeviceId, deviceId);
        }
        
        wrapper.orderByDesc(BorrowRecord::getCreateTime);
        return borrowRecordMapper.selectPage(page, wrapper);
    }

    public List<BorrowRecord> getPendingRecords() {
        return borrowRecordMapper.selectList(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "PENDING")
                .orderByAsc(BorrowRecord::getCreateTime));
    }

    public Map<String, Object> getBorrowStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalBorrows = borrowRecordMapper.selectCount(null);
        long returnedCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "RETURNED"));
        long overdueCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getIsOverdue, 1));
        
        stats.put("totalBorrows", totalBorrows);
        stats.put("returnedCount", returnedCount);
        stats.put("overdueCount", overdueCount);
        stats.put("returnRate", totalBorrows > 0 ? (double) returnedCount / totalBorrows * 100 : 0);
        
        return stats;
    }
}
