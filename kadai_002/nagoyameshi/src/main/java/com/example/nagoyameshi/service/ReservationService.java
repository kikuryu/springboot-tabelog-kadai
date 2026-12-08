package com.example.nagoyameshi.service;

import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.nagoyameshi.entity.Reservation;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.form.ReservationInputForm;
import com.example.nagoyameshi.repository.ReservationRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public boolean isFutureDateTime(LocalDate date, LocalTime time) {
        return date.isAfter(LocalDate.now()) || (date.isEqual(LocalDate.now()) && time.isAfter(LocalTime.now()));
    }

    public boolean isWithinBusinessHours(LocalTime time, Restaurant restaurant) {
        LocalTime open = restaurant.getOpeningTime().toLocalTime();
        LocalTime close = restaurant.getClosingTime().toLocalTime();
        return !time.isBefore(open) && !time.isAfter(close);
    }

    public boolean isWithinCapacity(Integer numberOfPeople, Integer capacity) {
        return numberOfPeople <= capacity;
    }

    @Transactional
    public void create(ReservationInputForm form, Restaurant restaurant, User user) {
        Reservation reservation = new Reservation();
        reservation.setRestaurant(restaurant);
        reservation.setUser(user);
        reservation.setReservationDate(java.sql.Date.valueOf(form.getReservationDate()));
        reservation.setReservationTime(java.sql.Time.valueOf(form.getReservationTime()));
        reservation.setNumberOfPeople(form.getNumberOfPeople());

        reservationRepository.save(reservation);
    }
}
