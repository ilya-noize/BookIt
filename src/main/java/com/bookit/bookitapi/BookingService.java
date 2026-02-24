package com.bookit.bookitapi;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepo;
    private final EventRepository eventRepo;

    // TODO: методы:

    // 1. bookTickets - бронирование билетов с проверкой доступности
    //    @Transactional с подходящими параметрами.
    //    Проверить доступное количество билетов.
    //    Обновлять количество доступных билетов.
    //    Создать запись бронирования.
    @Transactional
    public Booking bookTicket(Long eventId, Ticket ticket) {
        Event event = eventRepo.findById(eventId).orElseThrow(
                () -> new NoSuchElementException("No such event ID:%s".formatted(eventId))
        );
        Integer availableTickets = event.getAvailableTickets();
        Integer ticketCount = ticket.ticketCount();
        if (availableTickets < ticketCount) {
            throw new IllegalArgumentException("Not enough tickets");
        }
        Booking booking = Booking.builder()
                .customerEmail(ticket.email())
                .eventId(eventId)
                .ticketCount(ticketCount)
                .status("booked")
                .build();
        availableTickets -= ticketCount;
        event.setAvailableTickets(availableTickets);

        return bookingRepo.save(booking);
    }

    // 2. cancelBooking - отмена бронирования
    //    Должна атомарно обновлять статус брони и возвращать билеты
    @Transactional
    public void cancelBookings(Long eventId, Long bookingId) {
        Event event = eventRepo.findById(eventId).orElseThrow(
                () -> new NoSuchElementException("No such event id:" + eventId)
        );
        Booking booking = bookingRepo.findById(bookingId).orElseThrow(
                () -> new NoSuchElementException("No such booking ID:" + bookingId)
        );
        event.setAvailableTickets(event.getAvailableTickets() + booking.getTicketCount());
        eventRepo.save(event);
        bookingRepo.delete(booking);
    }

    // 3. getEventWithLock - получение события с пессимистической блокировкой
    //    Используйте @Lock(LockModeType.PESSIMISTIC_WRITE)


    // 4. processBatchBookings - обработка нескольких бронирований в одной транзакции.
    //    Использовать Propagation.REQUIRED и подходящий уровень изоляции
}
