package org.anyticket.services;

import org.anyticket.models.Reservation;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @brief Serwis asynchronicznego generowania biletów.
 *
 *        Symuluje czasochłonny proces (np. renderowanie PDF, wysyłkę e-mail)
 *        wykonywany w tle po zapisaniu rezerwacji, dzięki czemu żądanie HTTP
 *        zwracane jest do klienta bez czekania na zakończenie generowania
 *        biletu.
 *
 * @see org.anyticket.services.ReservationService
 */
@Service
public class TicketGenerationService {

    /**
     * @brief Generuje bilet dla podanej rezerwacji w osobnym wątku.
     *
     *        Metoda opatrzona adnotacją {@link Async} jest wywoływana
     *        asynchronicznie przez Spring, dzięki czemu nie blokuje wątku HTTP.
     *        Wewnątrz symulowane jest opóźnienie generowania (3 sekundy), po którym
     *        na konsolę wypisywane jest potwierdzenie.
     *
     * @param reservation rezerwacja, dla której należy wygenerować bilet;
     *                    musi posiadać wypełnione pola {@code id},
     *                    {@code firstName},
     *                    {@code lastName} oraz powiązane wydarzenie
     */
    @Async
    public void generateTicket(Reservation reservation) {
        try {
            System.out.println("Rozpoczęto generowanie biletu dla rezerwacji ID: " + reservation.getId());

            Thread.sleep(3000);

            System.out.println("Zakończono generowanie biletu dla rezerwacji ID: " + reservation.getId()
                    + ", klient: " + reservation.getFirstName()
                    + " " + reservation.getLastName()
                    + ", wydarzenie: " + reservation.getEvent().getTitle());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Przerwano generowanie biletu dla rezerwacji ID: " + reservation.getId());
        }
    }
}