package org.anyticket.services;

import org.anyticket.dto.HotTicketSimulationResult;
import org.anyticket.models.Event;
import org.anyticket.models.Reservation;
import org.anyticket.repository.EventRepository;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @brief Usługa symulująca sprzedaż "gorącego biletu" w warunkach dużej współbieżności.
 *
 * Symulacja tworzy wydarzenie z pojedynczym dostępnym biletem, a następnie
 * uruchamia wiele równoległych prób jego zakupu. Pozwala to zweryfikować, czy
 * mechanizmy blokowania (optymistyczne/pesymistyczne) w warstwie rezerwacji
 * skutecznie zapobiegają nadsprzedaży (ang. overselling).
 *
 * @see ReservationService
 * @see HotTicketSimulationResult
 */
@Service
public class HotTicketService {

    /** Liczba równoległych prób zakupu wykonywanych w pojedynczej symulacji. */
    private static final int ATTEMPTS = 100;

    /** Repozytorium wydarzeń wykorzystywane do utworzenia i odczytu wydarzenia testowego. */
    private final EventRepository eventRepository;

    /** Usługa rezerwacji odpowiedzialna za właściwą logikę zakupu biletu. */
    private final ReservationService reservationService;

    /**
     * @brief Tworzy instancję usługi z wymaganymi zależnościami.
     *
     * @param eventRepository    repozytorium wydarzeń (wstrzykiwane przez Spring)
     * @param reservationService usługa obsługująca tworzenie rezerwacji
     */
    public HotTicketService(EventRepository eventRepository, ReservationService reservationService) {
        this.eventRepository = eventRepository;
        this.reservationService = reservationService;
    }

    /**
     * @brief Przeprowadza pełną symulację sprzedaży gorącego biletu.
     *
     * Metoda wykonuje kolejno następujące kroki:
     * <ol>
     *   <li>Tworzy i zapisuje wydarzenie testowe z dokładnie jednym dostępnym biletem.</li>
     *   <li>Uruchamia {@link #ATTEMPTS} zadań w puli wątków, z których każde próbuje
     *       zarezerwować bilet w imieniu odrębnego klienta.</li>
     *   <li>Synchronizuje start wszystkich wątków, aby maksymalnie zwiększyć rywalizację
     *       o ten sam zasób.</li>
     *   <li>Zlicza udane oraz odrzucone próby zakupu.</li>
     *   <li>Po zakończeniu odczytuje stan wydarzenia i zwraca podsumowanie symulacji.</li>
     * </ol>
     *
     * @return wynik symulacji zawierający liczbę prób, sukcesów, odrzuceń
     *         oraz pozostałą liczbę dostępnych biletów
     * @throws IllegalArgumentException jeśli po zakończeniu symulacji nie uda się
     *         odnaleźć utworzonego wydarzenia testowego
     */
    public HotTicketSimulationResult simulateHotTicketSale() {
        // Przygotowanie wydarzenia testowego z tylko jednym dostępnym biletem.
        Event event = new Event();
        event.setTitle("GORĄCY BILET - test współbieżności");
        event.setType("Koncert");
        event.setPlace("Test Arena");
        event.setEventDate(LocalDateTime.now().plusDays(7));
        event.setPrice(new BigDecimal("99.99"));
        event.setAvailableTickets(1);
        event.setDescription("Wydarzenie testowe z tylko jednym biletem.");

        Event savedEvent = eventRepository.save(event);

        // Liczniki atomowe gwarantujące poprawne zliczanie wyników z wielu wątków.
        AtomicInteger successfulReservations = new AtomicInteger();
        AtomicInteger rejectedReservations = new AtomicInteger();

        // Pula wątków oraz zatrzaski synchronizujące start i zakończenie wszystkich zadań.
        ExecutorService executorService = Executors.newFixedThreadPool(20);
        CountDownLatch startLatch = new CountDownLatch(1);          // wspólny sygnał startu
        CountDownLatch finishLatch = new CountDownLatch(ATTEMPTS);  // oczekiwanie na zakończenie wszystkich prób

        for (int i = 0; i < ATTEMPTS; i++) {
            int clientNumber = i + 1;

            executorService.submit(() -> {
                try {
                    // Oczekiwanie na wspólny sygnał, aby wszystkie wątki ruszyły jednocześnie.
                    startLatch.await();

                    Reservation reservation = new Reservation();
                    reservation.setFirstName("Klient");
                    reservation.setLastName("Numer" + clientNumber);
                    reservation.setEmail("klient" + clientNumber + "@example.com");

                    reservationService.createReservation(savedEvent.getId(), reservation);
                    successfulReservations.incrementAndGet();
                } catch (IllegalStateException exception) {
                    // Brak dostępnych biletów lub naruszenie reguł biznesowych rezerwacji.
                    rejectedReservations.incrementAndGet();
                    System.out.println("Odrzucono próbę zakupu klienta " + clientNumber + ": " + exception.getMessage());
                } catch (ObjectOptimisticLockingFailureException | CannotAcquireLockException exception) {
                    // Konflikt współbieżności wykryty przez mechanizm blokowania bazy danych.
                    rejectedReservations.incrementAndGet();
                    System.out.println("Odrzucono próbę zakupu klienta " + clientNumber + ": konflikt współbieżności.");
                } catch (Exception exception) {
                    // Pozostałe, nieprzewidziane błędy traktowane są jako odrzucona próba.
                    rejectedReservations.incrementAndGet();
                    System.out.println("Odrzucono próbę zakupu klienta " + clientNumber + ": " + exception.getMessage());
                } finally {
                    // Zgłoszenie zakończenia próby niezależnie od jej wyniku.
                    finishLatch.countDown();
                }
            });
        }

        // Zwolnienie wszystkich wątków jednocześnie — początek właściwej rywalizacji o bilet.
        startLatch.countDown();

        try {
            // Oczekiwanie na zakończenie wszystkich prób zakupu.
            finishLatch.await();
        } catch (InterruptedException exception) {
            // Przywrócenie flagi przerwania zgodnie z dobrymi praktykami obsługi wątków.
            Thread.currentThread().interrupt();
        }

        executorService.shutdown();

        // Ponowny odczyt wydarzenia w celu sprawdzenia rzeczywistego stanu po zakończeniu sprzedaży.
        Event eventAfterSale = eventRepository.findById(savedEvent.getId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia testowego."));

        return new HotTicketSimulationResult(
                eventAfterSale.getId(),
                ATTEMPTS,
                successfulReservations.get(),
                rejectedReservations.get(),
                eventAfterSale.getAvailableTickets()
        );
    }
}