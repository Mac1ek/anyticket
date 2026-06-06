package org.anyticket.services;

import org.anyticket.models.Event;
import org.anyticket.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @brief Komponent inicjalizujący przykładowe dane startowe aplikacji.
 *
 *        Implementuje {@link CommandLineRunner}, dzięki czemu jest wykonywany
 *        automatycznie tuż po uruchomieniu kontekstu Spring Boot. Jeśli baza
 *        danych
 *        zawiera już jakąś encję {@link Event}, inicjalizacja jest pomijana, co
 *        zapobiega duplikacji danych przy ponownym uruchomieniu.
 *
 * @see org.anyticket.repository.EventRepository
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /** Repozytorium JPA używane do sprawdzenia stanu bazy i zapisu wydarzeń. */
    private final EventRepository eventRepository;

    /**
     * @brief Tworzy instancję inicjalizatora z wymaganymi zależnościami.
     *
     * @param eventRepository repozytorium wydarzeń (wstrzykiwane przez Spring)
     */
    public DataInitializer(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /**
     * @brief Wypełnia bazę danych przykładowymi wydarzeniami przy pierwszym
     *        uruchomieniu.
     *
     *        Metoda jest wywoływana przez Spring Boot po inicjalizacji całego
     *        kontekstu.
     *        Dodaje trzy różne rodzaje wydarzeń: koncert rockowy, premiere filmową
     *        i wieczór jazzowy. Operacja jest pomijana, gdy tabela nie jest pusta.
     *
     * @param args argumenty wiersza poleceń przekazane do aplikacji (niewidoczne)
     * @throws Exception w razie błędu persystencji
     */
    @Override
    public void run(String... args) {
        if (eventRepository.count() > 0) {
            return;
        }

        Event concert = new Event();
        concert.setTitle("Koncert rockowy");
        concert.setType("Koncert");
        concert.setPlace("Warszawa, Stadion Narodowy");
        concert.setEventDate(LocalDateTime.of(2026, 7, 20, 19, 0));
        concert.setPrice(new BigDecimal("249.99"));
        concert.setAvailableTickets(100);
        concert.setDescription("Duży koncert rockowy na Stadionie Narodowym.");

        Event movie = new Event();
        movie.setTitle("Premiera filmu Sci-Fi");
        movie.setType("Film");
        movie.setPlace("Kino Centrum, Kraków");
        movie.setEventDate(LocalDateTime.of(2026, 8, 5, 20, 30));
        movie.setPrice(new BigDecimal("39.99"));
        movie.setAvailableTickets(80);
        movie.setDescription("Specjalny pokaz premierowy filmu science-fiction.");

        Event jazz = new Event();
        jazz.setTitle("Wieczór jazzowy");
        jazz.setType("Koncert");
        jazz.setPlace("Klub Muzyczny Blue Note, Poznań");
        jazz.setEventDate(LocalDateTime.of(2026, 9, 12, 18, 45));
        jazz.setPrice(new BigDecimal("89.00"));
        jazz.setAvailableTickets(50);
        jazz.setDescription("Kameralny koncert jazzowy z udziałem lokalnych artystów.");

        eventRepository.save(concert);
        eventRepository.save(movie);
        eventRepository.save(jazz);
    }
}