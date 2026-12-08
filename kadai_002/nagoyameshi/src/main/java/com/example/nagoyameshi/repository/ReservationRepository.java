package com.example.nagoyameshi.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.nagoyameshi.entity.Reservation;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.User;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
    Page<Reservation> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    List<Reservation> findByRestaurant(Restaurant restaurant);
}
