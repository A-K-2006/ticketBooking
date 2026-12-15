package com.aryan.ticketBooking.service;

import com.aryan.ticketBooking.config.RabbitMQConfig;
import com.aryan.ticketBooking.entity.*;
import com.aryan.ticketBooking.repository.BookingRepository;
import com.aryan.ticketBooking.repository.SeatRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;


@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private SeatService seatService;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired private RabbitTemplate rabbitTemplate;


    public List<Booking> GetAll(){return bookingRepository.findAll();}

    public Boolean SaveEntry(Booking booking){
        try{
            bookingRepository.save(booking);
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Booking GetBooking(Long id){
        return bookingRepository.findById(id).orElse(null);
    }

    public void DeleteBooking(Long id){bookingRepository.deleteById(id);}


    @Transactional
    public Booking bookSeat(Long seatId, User user) {//this is optimistic locking version
        Seat seat = seatService.GetSeat(seatId);

        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new RuntimeException("Seat already booked");
        }

        seat.setStatus(SeatStatus.BOOKED);
        seatService.SaveEntry(seat); // this is where the version is checked for optimistic locking
        seatService.invalidateSeatsCache(seat.getEvent().getId());
        Booking booking = new Booking();
        booking.setSeat(seat);
        booking.setUser(user);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookingTime(LocalTime.now());
        return SaveEntry(booking) ? booking : null;
    }

    @Transactional
    public Booking bookSeatPessimistic(Long seatId, User user) {//this is pessimistic locking version

        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new RuntimeException("Seat already booked");
        }

        seat.setStatus(SeatStatus.BOOKED);
        seatRepository.save(seat);
        seatService.invalidateSeatsCache(seat.getEvent().getId());//for redis cache invalidation after booking

        Booking booking = new Booking();
        booking.setSeat(seat);
        booking.setUser(user);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookingTime(LocalTime.now());
        Booking savedBooking = bookingRepository.save(booking);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                savedBooking
        );
        System.out.println("Published booking confirmation message for booking " + savedBooking.getId());

        return savedBooking;

    }
}



