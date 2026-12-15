package com.aryan.ticketBooking.repository;

import com.aryan.ticketBooking.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
