package com.beyza.otopark.controller;

import com.beyza.otopark.entity.ReservationStatus;
import com.beyza.otopark.entity.Role;
import com.beyza.otopark.repository.ParkingLotRepository;
import com.beyza.otopark.repository.ReservationRepository;
import com.beyza.otopark.repository.UserRepository;
import com.beyza.otopark.service.IsparkSyncService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final ReservationRepository reservationRepository;
    private final IsparkSyncService isparkSyncService;

    public AdminController(UserRepository userRepository,
                           ParkingLotRepository parkingLotRepository,
                           ReservationRepository reservationRepository, IsparkSyncService isparkSyncService) {
        this.userRepository = userRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.reservationRepository = reservationRepository;
        this.isparkSyncService = isparkSyncService;
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userRepository.countByRole(Role.USER));
        model.addAttribute("parkingLotCount", parkingLotRepository.count());
        model.addAttribute("activeReservationCount",
                reservationRepository.countByStatus(ReservationStatus.ACTIVE));
        model.addAttribute("lastSync", parkingLotRepository.findLastSyncTime());
        return "admin/dashboard";
    }

    @PostMapping("/sync")
    public String sync(RedirectAttributes redirect) {
        try {
            IsparkSyncService.SyncResult r = isparkSyncService.sync();
            redirect.addFlashAttribute("success", String.format(
                    "Senkronizasyon tamamlandı: %d otopark (%d yeni, %d güncellendi), %d ms",
                    r.total(), r.created(), r.updated(), r.durationMs()));
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "İSPARK'a ulaşılamadı: " + ex.getMessage());
        }
        return "redirect:/admin";
    }
}