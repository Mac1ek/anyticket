package org.anyticket.services;

import org.anyticket.models.Event;
import org.anyticket.repository.EventRepository;
import org.anyticket.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @brief Serwis obsługujący logikę biznesową związaną z wydarzeniami.
 *
 *        Stanowi pośrednią warstwę między kontrolerami a
 *        {@link EventRepository}.
 *        Implementuje operacje CRUD oraz filtrowanie wyników według kryteriów
 *        podanych przez użytkownika.
 *
 * @see org.anyticket.repository.EventRepository
 * @see org.anyticket.controllers.EventController
 * @see org.anyticket.controllers.EventRestController
 */
@Service
public class EventService {

    /** Repozytorium JPA wykorzystywane do persystencji encji {@link Event}. */
    private final EventRepository eventRepository;

    /**
     * Repozytorium JPA wykorzystywane do usuwania rezerwacji powiązanych z
     * wydarzeniem.
     */
    private final ReservationRepository reservationRepository;

    /**
     * @brief Tworzy instancję serwisu z wymaganymi zależnościami.
     *
     * @param eventRepository       repozytorium wydarzeń (wstrzykiwane przez
     *                              Spring)
     * @param reservationRepository repozytorium rezerwacji (wstrzykiwane przez
     *                              Spring)
     */
    public EventService(EventRepository eventRepository, ReservationRepository reservationRepository) {
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * @brief Zwraca wszystkie wydarzenia zapisane w bazie danych.
     *
     * @return lista wszystkich wydarzeń; pusta lista, gdy baza jest pusta
     */
    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    /**
     * @brief Zwraca wydarzenia spełniające podane kryteria filtrowania.
     *
     *        Parametry filtrów są opcjonalne — wartość {@code null} oznacza brak
     *        ograniczenia dla danego kryterium.
     *
     * @param place    fragment nazwy miejsca (może być {@code null})
     * @param maxPrice maksymalna cena biletu (może być {@code null})
     * @param date     data wydarzenia (może być {@code null})
     * @return lista wydarzeń spełniających kryteria
     */
    public List<Event> findWithFilters(String place, BigDecimal maxPrice, LocalDate date) {
        return eventRepository.findWithFilters(place, maxPrice, date);
    }

    /**
     * @brief Wyszukuje wydarzenie po jego identyfikatorze.
     *
     * @param id identyfikator szukanego wydarzenia
     * @return {@link Optional} z wydarzeniem lub pusty, gdy rekord nie istnieje
     */
    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }

    /**
     * @brief Zapisuje nowe lub aktualizuje istniejące wydarzenie.
     *
     * @param event encja do zapisania
     * @return zapisana encja z wypełnionym identyfikatorem
     */
    public Event save(Event event) {
        return eventRepository.save(event);
    }

    /**
     * @brief Aktualizuje pola istniejącego wydarzenia.
     *
     *        Metoda pobiera encję z bazy danych i nadpisuje jej pola wartościami
     *        z obiektu {@code updatedEvent}. Jeśli rekord nie istnieje, zwraca
     *        pusty
     *        {@link Optional} bez zgłaszania wyjątku.
     *
     * @param id           identyfikator aktualizowanego wydarzenia
     * @param updatedEvent obiekt zawierający nowe wartości pól
     * @return {@link Optional} z zaktualizowaną encją lub pusty, gdy nie istnieje
     */
    public Optional<Event> update(Long id, Event updatedEvent) {
        return eventRepository.findById(id)
                .map(existingEvent -> {
                    existingEvent.setTitle(updatedEvent.getTitle());
                    existingEvent.setType(updatedEvent.getType());
                    existingEvent.setPlace(updatedEvent.getPlace());
                    existingEvent.setEventDate(updatedEvent.getEventDate());
                    existingEvent.setPrice(updatedEvent.getPrice());
                    existingEvent.setAvailableTickets(updatedEvent.getAvailableTickets());
                    existingEvent.setDescription(updatedEvent.getDescription());

                    return eventRepository.save(existingEvent);
                });
    }

    /**
     * @brief Usuwa wydarzenie o podanym identyfikatorze.
     *
     *        Operacja jest ignorowana, gdy rekord o danym {@code id} nie istnieje.
     *
     * @param id identyfikator wydarzenia do usunięcia
     */
    @Transactional
    public void deleteById(Long id) {
        reservationRepository.deleteByEventId(id);
        eventRepository.deleteById(id);
    }

    /**
     * @brief Sprawdza, czy wydarzenie o podanym identyfikatorze istnieje w bazie.
     *
     * @param id identyfikator do sprawdzenia
     * @return {@code true}, jeśli rekord istnieje; {@code false} w przeciwnym razie
     */
    public boolean existsById(Long id) {
        return eventRepository.existsById(id);
    }
}