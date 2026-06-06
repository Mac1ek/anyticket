package org.anyticket.controllers;

import org.anyticket.dto.ReservationRequest;
import org.anyticket.models.Reservation;
import org.anyticket.services.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @brief Kontroler REST obsługujący tworzenie rezerwacji.
 *
 * Endpoint przyjmuje żądanie w formacie JSON ({@link ReservationRequest}),
 * waliduje wymagane pola i deleguje utworzenie rezerwacji do
 * {@link ReservationService}.
 */
@RestController
public class ReservationRestController {

    /** Usługa realizująca tworzenie rezerwacji. */
    private final ReservationService reservationService;

    /**
     * @brief Tworzy kontroler REST z wymaganą zależnością.
     *
     * @param reservationService usługa rezerwacji
     */
    public ReservationRestController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * @brief Tworzy nową rezerwację na podstawie przesłanego żądania.
     *
     * Metoda waliduje obecność wymaganych pól, a następnie próbuje utworzyć
     * rezerwację. Zwracany status zależy od wyniku operacji.
     *
     * @param request dane rezerwacji (JSON)
     * @return HTTP 201 z utworzoną rezerwacją; HTTP 400 przy błędnych danych
     *         lub braku biletów; HTTP 404, gdy wydarzenie nie istnieje
     */
    @PostMapping("/api/reservations")
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequest request) {
        if (request.getEventId() == null) {
            return ResponseEntity.badRequest().body("Pole eventId jest wymagane.");
        }

        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            return ResponseEntity.badRequest().body("Pole firstName jest wymagane.");
        }

        if (request.getLastName() == null || request.getLastName().isBlank()) {
            return ResponseEntity.badRequest().body("Pole lastName jest wymagane.");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Pole email jest wymagane.");
        }

        Reservation reservation = new Reservation();
        reservation.setFirstName(request.getFirstName());
        reservation.setLastName(request.getLastName());
        reservation.setEmail(request.getEmail());

        try {
            Reservation savedReservation = reservationService.createReservation(request.getEventId(), reservation);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedReservation);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }
}