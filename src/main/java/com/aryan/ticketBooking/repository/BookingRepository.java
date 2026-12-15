package com.aryan.ticketBooking.repository;

import com.aryan.ticketBooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
