package org.anyticket.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @brief Podsumowanie wyników symulacji sprzedaży gorącego biletu.
 *
 * Zawiera statystyki pozwalające ocenić poprawność mechanizmu blokowania:
 * przy jednym dostępnym bilecie oczekiwany jest dokładnie jeden udany zakup.
 *
 * @see org.anyticket.services.HotTicketService
 */
@Getter
@AllArgsConstructor
public class HotTicketSimulationResult {

    /** Identyfikator wydarzenia testowego użytego w symulacji. */
    private Long eventId;

    /** Łączna liczba prób zakupu. */
    private int attempts;

    /** Liczba prób zakończonych powodzeniem. */
    private int successfulReservations;

    /** Liczba prób odrzuconych (brak biletów lub konflikt współbieżności). */
    private int rejectedReservations;

    /** Liczba biletów pozostałych po zakończeniu symulacji. */
    private int remainingTickets;
}