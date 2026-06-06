package org.anyticket.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @brief Dane żądania utworzenia rezerwacji przez API REST.
 *
 * Obiekt przesyłany w ciele żądania POST. Wszystkie pola są wymagane i podlegają
 * walidacji w kontrolerze.
 *
 * @see org.anyticket.controllers.ReservationRestController
 */
@Getter
@Setter
public class ReservationRequest {

    /** Identyfikator wydarzenia, którego dotyczy rezerwacja. */
    private Long eventId;

    /** Imię osoby rezerwującej. */
    private String firstName;

    /** Nazwisko osoby rezerwującej. */
    private String lastName;

    /** Adres e-mail osoby rezerwującej. */
    private String email;
}