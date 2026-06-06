package org.anyticket.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @brief Encja reprezentująca wydarzenie biletowe.
 *
 *        Przechowuje wszystkie informacje niezbędne do opisania wydarzenia, w
 *        tym
 *        dane organizacyjne oraz liczbę dostępnych biletów. Pole
 *        {@link #version}
 *        jest używane przez mechanizm optymistycznego blokowania JPA, który
 *        chroni przed nadsprzedażą w środowiskach wielowątkowych.
 *
 * @see org.anyticket.repository.EventRepository
 * @see org.anyticket.services.EventService
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Event {

    /**
     * Unikalny identyfikator wydarzenia generowany automatycznie przez bazę danych.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numer wersji rekordu używany przez optymistyczne blokowanie JPA.
     * Inkrementowany automatycznie przy każdej aktualizacji encji.
     */
    @Version
    private long version;

    /** Tytuł (nazwa) wydarzenia. */
    private String title;

    /** Typ / kategoria wydarzenia (np. Koncert, Film, Spektakl). */
    private String type;

    /** Miejsce odbycia się wydarzenia. */
    private String place;

    /** Data i godzina rozpoczęcia wydarzenia. */
    private LocalDateTime eventDate;

    /** Cena biletu w złotych polskich (PLN). */
    private BigDecimal price;

    /**
     * Liczba biletów dostępnych do sprzedaży; dekrementowana przy każdej
     * rezerwacji.
     */
    private Integer availableTickets;

    /** Opis wydarzenia prezentowany użytkownikom na stronie szczegółów. */
    private String description;
}