package com.beyza.otopark.service;

import com.beyza.otopark.dto.ParkingLotResponse;
import com.beyza.otopark.entity.Favorite;
import com.beyza.otopark.entity.ParkingLot;
import com.beyza.otopark.entity.User;
import com.beyza.otopark.repository.FavoriteRepository;
import com.beyza.otopark.repository.ParkingLotRepository;
import com.beyza.otopark.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ParkingLotRepository parkingLotRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           UserRepository userRepository,
                           ParkingLotRepository parkingLotRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.parkingLotRepository = parkingLotRepository;
    }

    // READ: favori otoparkların tüm bilgileri (Favorilerim sayfası için)
    @Transactional(readOnly = true)
    public List<ParkingLotResponse> list(String email) {
        User user = getUser(email);
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(f -> ParkingLotResponse.from(f.getParkingLot()))
                .toList();
    }

    // READ: sadece id'ler (haritadaki kalplerin dolu/boş olması için, hafif istek)
    @Transactional(readOnly = true)
    public List<Long> ids(String email) {
        User user = getUser(email);
        return favoriteRepository.findByUserId(user.getId()).stream()
                .map(f -> f.getParkingLot().getId())
                .toList();
    }

    // CREATE: zaten favorideyse bir şey yapmaz (aynı isteği iki kez göndermek sorun olmaz)
    @Transactional
    public void add(String email, Long parkingLotId) {
        User user = getUser(email);
        if (favoriteRepository.existsByUserIdAndParkingLotId(user.getId(), parkingLotId)) {
            return;
        }
        ParkingLot lot = parkingLotRepository.findById(parkingLotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Otopark bulunamadı"));
        favoriteRepository.save(new Favorite(user, lot));
    }

    // DELETE
    @Transactional
    public void remove(String email, Long parkingLotId) {
        User user = getUser(email);
        favoriteRepository.deleteByUserIdAndParkingLotId(user.getId(), parkingLotId);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}