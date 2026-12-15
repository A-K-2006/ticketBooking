package com.aryan.ticketBooking;

import com.aryan.ticketBooking.config.RabbitMQConfig;
import com.aryan.ticketBooking.entity.Booking;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void handleBookingConfirmation(Booking booking) {
        System.out.println("📧 Simulated notification: Booking #" + booking.getId()
                + " confirmed for seat " + booking.getSeat().getSeatNumber());
    }
}