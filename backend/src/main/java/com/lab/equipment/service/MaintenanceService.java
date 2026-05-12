package com.lab.equipment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.entity.Device;
import com.lab.equipment.entity.MaintenanceRecord;
import com.lab.equipment.mapper.DeviceMapper;
import com.lab.equipment.mapper.MaintenanceRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MaintenanceService {

    @Autowired
    private MaintenanceRecordMapper maintenanceRecordMapper;

    @Autowired
    private DeviceMapper deviceMapper;

    @Transactional
    public void addMaintenanceRecord(MaintenanceRecord record) {
        maintenanceRecordMapper.insert(record);

        // 更新设备的下次维护日期
        if (record.getNextMaintenanceDate() != null) {
            Device device = deviceMapper.selectById(record.getDeviceId());
            device.setNextMaintenanceDate(record.getNextMaintenanceDate());
            deviceMapper.updateById(device);
        }
    }

    public Page<MaintenanceRecord> listMaintenanceRecords(int current, int size, Long deviceId) {
        Page<MaintenanceRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<MaintenanceRecord> wrapper = new LambdaQueryWrapper<>();

        if (deviceId != null) {
            wrapper.eq(MaintenanceRecord::getDeviceId, deviceId);
        }

        wrapper.orderByDesc(MaintenanceRecord::getMaintenanceTime);
        return maintenanceRecordMapper.selectPage(page, wrapper);
    }

    public List<MaintenanceRecord> getDeviceMaintenanceHistory(Long deviceId) {
        return maintenanceRecordMapper.selectList(new LambdaQueryWrapper<MaintenanceRecord>()
                .eq(MaintenanceRecord::getDeviceId, deviceId)
                .orderByDesc(MaintenanceRecord::getMaintenanceTime));
    }

    public List<Device> getUpcomingMaintenance(int days) {
        LocalDate targetDate = LocalDate.now().plusDays(days);
        return deviceMapper.selectList(new LambdaQueryWrapper<Device>()
                .le(Device::getNextMaintenanceDate, targetDate)
                .ge(Device::getNextMaintenanceDate, LocalDate.now())
                .orderByAsc(Device::getNextMaintenanceDate));
    }
}
