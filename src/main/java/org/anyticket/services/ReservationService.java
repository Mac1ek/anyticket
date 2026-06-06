package org.anyticket.services;

import org.anyticket.models.Event;
import org.anyticket.models.Reservation;
import org.anyticket.repository.EventRepository;
import org.anyticket.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * @brief Serwis obsługujący logikę biznesową tworzenia rezerwacji.
 *
 *        Odpowiada za atomowe powiązanie rezerwacji z wydarzeniem, dekrementę
 *        liczby
 *        dostępnych biletów oraz asynchroniczne wyzwolenie generowania biletu.
 *        Cała
 *        operacja wykonywana jest w obrębie jednej transakcji bazodanowej z
 *        blokadą
 *        pesymistyczną, co zapobiega nadsprzedaży.
 *
 * @see EventRepository
 * @see TicketGenerationService
 */
@Service
public class ReservationService {

    /**
     * Repozytorium JPA do persystencji encji
     * {@link org.anyticket.models.Reservation}.
     */
    private final ReservationRepository reservationRepository;

    /** Serwis wydarzeń wykorzystywany do pomocniczych operacji odczytu. */
    private final EventService eventService;

    /**
     * Repozytorium wydarzeń używane bezpośrednio do pobierania rekordu z blokadą.
     */
    private final EventRepository eventRepository;

    /**
     * Serwis asynchronicznego generowania biletów wywoływany po zapisaniu
     * rezerwacji.
     */
    private final TicketGenerationService ticketGenerationService;

    /**
     * @brief Tworzy instancję serwisu z wymaganymi zależnościami.
     *
     * @param reservationRepository   repozytorium rezerwacji
     * @param eventService            serwis wydarzeń
     * @param eventRepository         repozytorium wydarzeń
     * @param ticketGenerationService serwis generowania biletów
     */
    public ReservationService(ReservationRepository reservationRepository,
            EventService eventService,
            EventRepository eventRepository,
            TicketGenerationService ticketGenerationService) {
        this.reservationRepository = reservationRepository;
        this.eventService = eventService;
        this.eventRepository = eventRepository;
        this.ticketGenerationService = ticketGenerationService;
    }

    /**
     * @brief Tworzy nową rezerwację dla wskazanego wydarzenia.
     *
     *        Metoda pobiera encję wydarzenia z pesymistyczną blokadą zapisu, aby
     *        wykluczyć równoległe modyfikacje tej samej pozycji. Następnie
     *        weryfikuje
     *        dostępność biletów, dekrementuje ich liczbę, zapisuje rezerwację i
     *        wątkowo
     *        inicjuje generowanie biletu.
     *
     * @param eventId     identyfikator wydarzenia, na które ma być złożona
     *                    rezerwacja
     * @param reservation obiekt rezerwacji z danymi klienta (bez daty i powiązania
     *                    z wydarzeniem)
     * @return zapisana encja rezerwacji z wypełnioną datą i powiązanym wydarzeniem
     * @throws IllegalArgumentException jeśli wydarzenie o podanym {@code eventId}
     *                                  nie istnieje
     * @throws IllegalStateException    jeśli brak dostępnych biletów na wydarzenie
     */
    @Transactional
    public Reservation createReservation(Long eventId, Reservation reservation) {
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + eventId));

        if (event.getAvailableTickets() == null || event.getAvailableTickets() <= 0) {
            throw new IllegalStateException("Brak dostępnych biletów na to wydarzenie.");
        }

        event.setAvailableTickets(event.getAvailableTickets() - 1);
        eventRepository.save(event);

        reservation.setEvent(event);
        reservation.setReservationDate(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);
        ticketGenerationService.generateTicket(savedReservation);

        return savedReservation;
    }
}