package com.lab.equipment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.equipment.common.Result;
import com.lab.equipment.entity.Reservation;
import com.lab.equipment.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public Result<?> createReservation(@RequestBody Reservation reservation, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reservation.setUserId(userId);
        reservationService.createReservation(reservation);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancelReservation(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reservationService.cancelReservation(id, userId);
        return Result.success();
    }

    @GetMapping
    public Result<Page<Reservation>> listReservations(@RequestParam(defaultValue = "1") int current,
                                                       @RequestParam(defaultValue = "10") int size,
                                                       @RequestParam(required = false) Long userId,
                                                       @RequestParam(required = false) Long deviceId) {
        Page<Reservation> page = reservationService.listReservations(current, size, userId, deviceId);
        return Result.success(page);
    }

    @GetMapping("/my-reservations")
    public Result<List<Reservation>> getMyReservations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Reservation> reservations = reservationService.getMyReservations(userId);
        return Result.success(reservations);
    }
}
