package com.lab.equipment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.Result;
import com.lab.equipment.entity.Device;
import com.lab.equipment.service.DeviceService;
import com.lab.equipment.util.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<Page<Device>> listDevices(@RequestParam(defaultValue = "1") int current,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String name,
                                             @RequestParam(required = false) String model,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<Device> page = deviceService.listDevices(current, size, name, model, status, startDate, endDate);
        return Result.success(page);
    }

    @GetMapping("/all")
    public Result<List<Device>> getAllDevices() {
        List<Device> devices = deviceService.getAllDevices();
        return Result.success(devices);
    }

    @GetMapping("/{id}")
    public Result<Device> getDeviceById(@PathVariable Long id) {
        Device device = deviceService.getDeviceById(id);
        return Result.success(device);
    }

    @PostMapping
    public Result<?> addDevice(@RequestBody Device device) {
        deviceService.addDevice(device);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> updateDevice(@PathVariable Long id, @RequestBody Device device) {
        device.setId(id);
        deviceService.updateDevice(device);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return Result.success();
    }

    @GetMapping("/statistics")
    public Result<Map<String, Long>> getStatistics() {
        Map<String, Long> stats = deviceService.getDeviceStatistics();
        return Result.success(stats);
    }

    @PostMapping("/import")
    public Result<?> importDevices(@RequestParam("file") MultipartFile file) throws Exception {
        List<Device> devices = ExcelUtil.importDeviceExcel(file);
        devices.forEach(deviceService::addDevice);
        return Result.success();
    }

    @GetMapping("/export")
    public void exportDevices(HttpServletResponse response,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String model,
                              @RequestParam(required = false) String status) throws Exception {
        Page<Device> page = deviceService.listDevices(1, 10000, name, model, status, null, null);
        ExcelUtil.exportExcel(response, "设备列表", Device.class, page.getRecords());
    }

    @PutMapping("/{id}/maintenance-plan")
    public Result<?> updateMaintenancePlan(@PathVariable Long id, @RequestParam Integer cycle) {
        deviceService.updateMaintenancePlan(id, cycle);
        return Result.success();
    }
}
