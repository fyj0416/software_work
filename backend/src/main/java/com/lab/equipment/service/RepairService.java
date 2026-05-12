package com.lab.equipment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.entity.RepairRecord;
import com.lab.equipment.mapper.RepairRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepairService {

    @Autowired
    private RepairRecordMapper repairRecordMapper;

    public void addRepairRecord(RepairRecord record) {
        repairRecordMapper.insert(record);
    }

    public Page<RepairRecord> listRepairRecords(int current, int size, Long deviceId) {
        Page<RepairRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<RepairRecord> wrapper = new LambdaQueryWrapper<>();

        if (deviceId != null) {
            wrapper.eq(RepairRecord::getDeviceId, deviceId);
        }

        wrapper.orderByDesc(RepairRecord::getRepairTime);
        return repairRecordMapper.selectPage(page, wrapper);
    }

    public List<RepairRecord> getDeviceRepairHistory(Long deviceId) {
        return repairRecordMapper.selectList(new LambdaQueryWrapper<RepairRecord>()
                .eq(RepairRecord::getDeviceId, deviceId)
                .orderByDesc(RepairRecord::getRepairTime));
    }
}
