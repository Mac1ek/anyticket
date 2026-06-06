package org.anyticket.repository;

import jakarta.persistence.LockModeType;
import org.anyticket.models.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @brief Repozytorium JPA do operacji na encji {@link Event}.
 *
 *        Rozszerza {@link JpaRepository} o metody wspierające filtrowanie
 *        wyników
 *        oraz pobieranie rekordów z pesymistyczną blokadą zapisu, niezbędną
 *        przy
 *        obsłudze równoległych rezerwacji.
 *
 * @see org.anyticket.services.EventService
 * @see org.anyticket.services.ReservationService
 */
public interface EventRepository extends JpaRepository<Event, Long> {

  /**
   * @brief Wyszukuje wydarzenia spełniające podane kryteria filtrowania.
   *
   *        Wszystkie parametry są opcjonalne — wartość {@code null} oznacza brak
   *        ograniczenia
   *        dla danego kryterium. Filtrowanie miejsca odbywa się w sposób niew
   *        rażliwy na
   *        wielkość liter (LIKE z obustronnym {@code %}).
   *
   * @param place    fragment nazwy miejsca do wyszukania (może być {@code null})
   * @param maxPrice maksymalna cena biletu włącznie (może być {@code null})
   * @param date     dokładna data wydarzenia (może być {@code null})
   * @return lista wydarzeń spełniających wszystkie podane kryteria
   */
  @Query("""
      SELECT e FROM Event e
      WHERE (:place IS NULL OR LOWER(e.place) LIKE LOWER(CONCAT('%', :place, '%')))
        AND (:maxPrice IS NULL OR e.price <= :maxPrice)
        AND (:date IS NULL OR DATE(e.eventDate) = :date)
      """)
  List<Event> findWithFilters(@Param("place") String place,
      @Param("maxPrice") BigDecimal maxPrice,
      @Param("date") LocalDate date);

  /**
   * @brief Pobiera wydarzenie po identyfikatorze z pesymistyczną blokadą zapisu.
   *
   *        Blokada ({@link LockModeType#PESSIMISTIC_WRITE}) zapobiega
   *        równoległemu
   *        odczytowi i modyfikacji rekordu przez inne transakcje, co chroni przed
   *        nadsprzedażą biletów ({@code overselling}).
   *
   * @param id identyfikator wydarzenia
   * @return {@link Optional} z wydarzeniem lub pusty, gdy rekord nie istnieje
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM Event e WHERE e.id = :id")
  Optional<Event> findByIdForUpdate(@Param("id") Long id);
}