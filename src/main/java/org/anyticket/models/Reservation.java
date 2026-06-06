package org.anyticket.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @brief Encja reprezentująca rezerwację biletu na wydarzenie.
 *
 *        Łączy dane osoby rezerwującej z konkretnym {@link Event wydarzeniem}.
 *        Data rezerwacji ustawiana jest automatycznie przez
 *        {@link org.anyticket.services.ReservationService}
 *        w momencie tworzenia rekordu.
 *
 * @see org.anyticket.repository.ReservationRepository
 * @see org.anyticket.services.ReservationService
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Reservation {

    /**
     * Unikalny identyfikator rezerwacji generowany automatycznie przez bazę danych.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Imię osoby dokonującej rezerwacji. */
    private String firstName;

    /** Nazwisko osoby dokonującej rezerwacji. */
    private String lastName;

    /** Adres e-mail osoby dokonującej rezerwacji; używany do wysyłki biletu. */
    private String email;

    /**
     * Data i godzina złożenia rezerwacji (ustawiana przez serwis, nie przez
     * klienta).
     */
    private LocalDateTime reservationDate;

    /** Wydarzenie, którego dotyczy rezerwacja (relacja wiele-do-jednego). */
    @ManyToOne
    private Event event;
}