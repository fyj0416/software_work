package com.lab.equipment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.BusinessException;
import com.lab.equipment.entity.Reservation;
import com.lab.equipment.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    public void createReservation(Reservation reservation) {
        // 检查时间冲突
        List<Reservation> conflicts = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getDeviceId, reservation.getDeviceId())
                        .eq(Reservation::getStatus, "ACTIVE")
                        .and(w -> w.between(Reservation::getStartTime, reservation.getStartTime(), reservation.getEndTime())
                                .or().between(Reservation::getEndTime, reservation.getStartTime(), reservation.getEndTime())
                                .or(w2 -> w2.le(Reservation::getStartTime, reservation.getStartTime())
                                        .ge(Reservation::getEndTime, reservation.getEndTime())))
        );

        if (!conflicts.isEmpty()) {
            throw new BusinessException("该时间段设备已被预约");
        }

        reservation.setStatus("ACTIVE");
        reservationMapper.insert(reservation);
    }

    public void cancelReservation(Long id, Long userId) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException("无权取消此预约");
        }

        reservation.setStatus("CANCELLED");
        reservationMapper.updateById(reservation);
    }

    public Page<Reservation> listReservations(int current, int size, Long userId, Long deviceId) {
        Page<Reservation> page = new Page<>(current, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(Reservation::getUserId, userId);
        }
        if (deviceId != null) {
            wrapper.eq(Reservation::getDeviceId, deviceId);
        }

        wrapper.orderByDesc(Reservation::getCreateTime);
        return reservationMapper.selectPage(page, wrapper);
    }

    public List<Reservation> getMyReservations(Long userId) {
        return reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .orderByDesc(Reservation::getCreateTime));
    }
}
