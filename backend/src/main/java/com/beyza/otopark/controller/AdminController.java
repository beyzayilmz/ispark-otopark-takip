package com.beyza.otopark.controller;

import com.beyza.otopark.entity.ReservationStatus;
import com.beyza.otopark.repository.ParkingLotRepository;
import com.beyza.otopark.repository.ReservationRepository;
import com.beyza.otopark.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final ReservationRepository reservationRepository;

    public AdminController(UserRepository userRepository,
                           ParkingLotRepository parkingLotRepository,
                           ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.reservationRepository = reservationRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("parkingLotCount", parkingLotRepository.count());
        model.addAttribute("activeReservationCount",
                reservationRepository.countByStatus(ReservationStatus.ACTIVE));
        return "admin/dashboard";
    }
}