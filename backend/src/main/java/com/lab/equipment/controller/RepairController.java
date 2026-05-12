package com.lab.equipment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.Result;
import com.lab.equipment.entity.RepairRecord;
import com.lab.equipment.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repair")
public class RepairController {

    @Autowired
    private RepairService repairService;

    @PostMapping
    public Result<?> addRepairRecord(@RequestBody RepairRecord record) {
        repairService.addRepairRecord(record);
        return Result.success();
    }

    @GetMapping
    public Result<Page<RepairRecord>> listRepairRecords(@RequestParam(defaultValue = "1") int current,
                                                         @RequestParam(defaultValue = "10") int size,
                                                         @RequestParam(required = false) Long deviceId) {
        Page<RepairRecord> page = repairService.listRepairRecords(current, size, deviceId);
        return Result.success(page);
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<RepairRecord>> getDeviceRepairHistory(@PathVariable Long deviceId) {
        List<RepairRecord> records = repairService.getDeviceRepairHistory(deviceId);
        return Result.success(records);
    }
}
