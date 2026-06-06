package org.anyticket.controllers;

import org.anyticket.models.Reservation;
import org.anyticket.services.EventService;
import org.anyticket.services.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @brief Kontroler widoków obsługujący rezerwację biletów na wydarzenia.
 *
 * Udostępnia formularz rezerwacji oraz przetwarza jego wysłanie, delegując
 * właściwą logikę do {@link ReservationService}.
 */
@Controller
public class ReservationController {

    /** Usługa realizująca tworzenie rezerwacji. */
    private final ReservationService reservationService;

    /** Usługa wydarzeń wykorzystywana do pobierania danych wydarzenia w formularzu. */
    private final EventService eventService;

    /**
     * @brief Tworzy kontroler z wymaganymi zależnościami.
     *
     * @param reservationService usługa rezerwacji
     * @param eventService        usługa wydarzeń
     */
    public ReservationController(ReservationService reservationService, EventService eventService) {
        this.reservationService = reservationService;
        this.eventService = eventService;
    }

    /**
     * @brief Wyświetla formularz rezerwacji dla wskazanego wydarzenia.
     *
     * @param eventId identyfikator wydarzenia, którego dotyczy rezerwacja
     * @param model   model widoku z danymi wydarzenia i pustą rezerwacją
     * @return nazwa widoku formularza rezerwacji
     * @throws IllegalArgumentException jeśli wydarzenie o podanym identyfikatorze nie istnieje
     */
    @GetMapping("/events/{eventId}/reservations/new")
    public String reservationForm(@PathVariable("eventId") Long eventId, Model model) {
        model.addAttribute("event", eventService.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + eventId)));
        model.addAttribute("reservation", new Reservation());

        return "reservations/form";
    }

// ... existing code ...

// ... existing code ...

    /**
     * @brief Przetwarza wysłany formularz rezerwacji.
     *
     * Po udanym utworzeniu rezerwacji przekierowuje do szczegółów wydarzenia.
     * W przypadku braku dostępnych biletów ponownie wyświetla formularz wraz
     * z komunikatem o błędzie.
     *
     * @param eventId     identyfikator wydarzenia, którego dotyczy rezerwacja
     * @param reservation dane rezerwacji z formularza
     * @param model       model widoku (wykorzystywany do przekazania błędów)
     * @return przekierowanie do szczegółów wydarzenia lub ponowny widok formularza z błędem
     */
    @PostMapping("/events/{eventId}/reservations")
    public String saveReservation(@PathVariable("eventId") Long eventId,
                                  Reservation reservation,
                                  Model model) {
        try {
            reservationService.createReservation(eventId, reservation);
            return "redirect:/events/" + eventId;
        } catch (IllegalStateException exception) {
            model.addAttribute("event", eventService.findById(eventId)
                    .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + eventId)));
            model.addAttribute("reservation", reservation);
            model.addAttribute("error", exception.getMessage());
            return "reservations/form";
        }
    }

// ... existing code ...
}