package org.anyticket.controllers;

import org.anyticket.dto.EventPriceResponse;
import org.anyticket.models.Event;
import org.anyticket.services.CurrencyService;
import org.anyticket.services.EventService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Kontroler REST udostępniający operacje CRUD na wydarzeniach.
 *
 * Endpointy działają pod ścieżką bazową {@code /api/events} i zwracają dane
 * w formacie JSON. Dodatkowo udostępnia przeliczenie ceny wydarzenia na euro
 * w oparciu o aktualny kurs NBP.
 *
 * @see EventService
 * @see CurrencyService
 */
@RestController
public class EventRestController {

    /** Usługa udostępniająca operacje na wydarzeniach. */
    private final EventService eventService;

    /** Usługa kursów walut wykorzystywana przy przeliczaniu cen na euro. */
    private final CurrencyService currencyService;

    /**
     * @brief Tworzy kontroler REST z wymaganymi zależnościami.
     *
     * @param eventService    usługa wydarzeń
     * @param currencyService usługa kursów walut
     */
    public EventRestController(EventService eventService, CurrencyService currencyService) {
        this.eventService = eventService;
        this.currencyService = currencyService;
    }

    /**
     * @brief Zwraca listę wydarzeń, opcjonalnie filtrowaną.
     *
     * Jeśli podano którykolwiek z parametrów filtrujących, wynik jest zawężany;
     * w przeciwnym razie zwracane są wszystkie wydarzenia.
     *
     * @param place    fragment nazwy miejsca (filtr opcjonalny)
     * @param maxPrice maksymalna cena biletu (filtr opcjonalny)
     * @param date     data wydarzenia (filtr opcjonalny, format ISO)
     * @return odpowiedź HTTP 200 z listą pasujących wydarzeń
     */
    @GetMapping("/api/events")
    public ResponseEntity<List<Event>> getEvents(
            @RequestParam(value = "place", required = false) String place,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        if (place != null || maxPrice != null || date != null) {
            return ResponseEntity.ok(eventService.findWithFilters(place, maxPrice, date));
        }

        return ResponseEntity.ok(eventService.findAll());
    }

    /**
     * @brief Zwraca pojedyncze wydarzenie po jego identyfikatorze.
     *
     * @param id identyfikator wydarzenia
     * @return odpowiedź HTTP 200 z wydarzeniem lub HTTP 404, gdy nie istnieje
     */
    @GetMapping("/api/events/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable("id") Long id) {
        return eventService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * @brief Zwraca cenę wydarzenia przeliczoną na euro według aktualnego kursu NBP.
     *
     * Cena w złotówkach jest dzielona przez kurs EUR z zaokrągleniem do dwóch
     * miejsc po przecinku ({@link RoundingMode#HALF_UP}).
     *
     * @param id identyfikator wydarzenia
     * @return odpowiedź HTTP 200 z ceną w PLN i EUR oraz użytym kursem,
     *         lub HTTP 404, gdy wydarzenie nie istnieje
     */
    @GetMapping("/api/events/{id}/price-eur")
    public ResponseEntity<EventPriceResponse> getEventPriceInEuro(@PathVariable("id") Long id) {
        return eventService.findById(id)
                .map(event -> {
                    BigDecimal eurRate = BigDecimal.valueOf(currencyService.getEuroRate());
                    BigDecimal priceEur = event.getPrice()
                            .divide(eurRate, 2, RoundingMode.HALF_UP);

                    EventPriceResponse response = new EventPriceResponse(
                            event.getId(),
                            event.getTitle(),
                            event.getPrice(),
                            priceEur,
                            eurRate
                    );

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * @brief Tworzy nowe wydarzenie na podstawie przesłanego ciała żądania.
     *
     * @param event dane nowego wydarzenia (JSON)
     * @return odpowiedź HTTP 201 z utworzonym wydarzeniem
     */
    @PostMapping("/api/events")
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        Event savedEvent = eventService.save(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEvent);
    }

    /**
     * @brief Aktualizuje istniejące wydarzenie.
     *
     * @param id    identyfikator aktualizowanego wydarzenia
     * @param event nowe dane wydarzenia (JSON)
     * @return odpowiedź HTTP 200 ze zaktualizowanym wydarzeniem lub HTTP 404, gdy nie istnieje
     */
    @PutMapping("/api/events/{id}")
    public ResponseEntity<Event> updateEvent(@PathVariable("id") Long id,
                                             @RequestBody Event event) {
        return eventService.update(id, event)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * @brief Usuwa wydarzenie o podanym identyfikatorze.
     *
     * @param id identyfikator wydarzenia do usunięcia
     * @return odpowiedź HTTP 204 po usunięciu lub HTTP 404, gdy wydarzenie nie istnieje
     */
    @DeleteMapping("/api/events/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable("id") Long id) {
        if (!eventService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        eventService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}