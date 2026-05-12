package com.lab.equipment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.entity.Device;
import com.lab.equipment.mapper.DeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceService {

    @Autowired
    private DeviceMapper deviceMapper;

    public Page<Device> listDevices(int current, int size, String name, String model, 
                                     String status, LocalDate startDate, LocalDate endDate) {
        Page<Device> page = new Page<>(current, size);
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Device::getName, name);
        }
        if (StringUtils.hasText(model)) {
            wrapper.like(Device::getModel, model);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Device::getStatus, status);
        }
        if (startDate != null) {
            wrapper.ge(Device::getPurchaseDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Device::getPurchaseDate, endDate);
        }
        
        wrapper.orderByDesc(Device::getCreateTime);
        return deviceMapper.selectPage(page, wrapper);
    }

    public void addDevice(Device device) {
        if (device.getMaintenanceCycle() != null && device.getMaintenanceCycle() > 0) {
            device.setNextMaintenanceDate(LocalDate.now().plusDays(device.getMaintenanceCycle()));
        }
        deviceMapper.insert(device);
    }

    public void updateDevice(Device device) {
        deviceMapper.updateById(device);
    }

    public void deleteDevice(Long id) {
        deviceMapper.deleteById(id);
    }

    public Device getDeviceById(Long id) {
        return deviceMapper.selectById(id);
    }

    public List<Device> getAllDevices() {
        return deviceMapper.selectList(null);
    }

    public Map<String, Long> getDeviceStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", deviceMapper.selectCount(null));
        stats.put("idle", deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getStatus, "IDLE")));
        stats.put("inUse", deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getStatus, "IN_USE")));
        stats.put("scrapped", deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getStatus, "SCRAPPED")));
        return stats;
    }

    public void updateMaintenancePlan(Long deviceId, Integer cycle) {
        Device device = deviceMapper.selectById(deviceId);
        device.setMaintenanceCycle(cycle);
        device.setNextMaintenanceDate(LocalDate.now().plusDays(cycle));
        deviceMapper.updateById(device);
    }
}
