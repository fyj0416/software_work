package com.lab.equipment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("device")
public class Device {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String model;
    private String specification;
    private LocalDate purchaseDate;
    private String status;  // IDLE, IN_USE, SCRAPPED
    private Long currentBorrowerId;
    private Integer maintenanceCycle;
    private LocalDate nextMaintenanceDate;
    private String location;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
