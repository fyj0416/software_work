package com.lab.equipment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.Result;
import com.lab.equipment.entity.Device;
import com.lab.equipment.entity.MaintenanceRecord;
import com.lab.equipment.service.MaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    @Autowired
    private MaintenanceService maintenanceService;

    @PostMapping
    public Result<?> addMaintenanceRecord(@RequestBody MaintenanceRecord record) {
        maintenanceService.addMaintenanceRecord(record);
        return Result.success();
    }

    @GetMapping
    public Result<Page<MaintenanceRecord>> listMaintenanceRecords(@RequestParam(defaultValue = "1") int current,
                                                                   @RequestParam(defaultValue = "10") int size,
                                                                   @RequestParam(required = false) Long deviceId) {
        Page<MaintenanceRecord> page = maintenanceService.listMaintenanceRecords(current, size, deviceId);
        return Result.success(page);
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<MaintenanceRecord>> getDeviceMaintenanceHistory(@PathVariable Long deviceId) {
        List<MaintenanceRecord> records = maintenanceService.getDeviceMaintenanceHistory(deviceId);
        return Result.success(records);
    }

    @GetMapping("/upcoming")
    public Result<List<Device>> getUpcomingMaintenance(@RequestParam(defaultValue = "7") int days) {
        List<Device> devices = maintenanceService.getUpcomingMaintenance(days);
        return Result.success(devices);
    }
}
