package org.anyticket.repository;

import org.anyticket.models.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @brief Repozytorium JPA do operacji na encji {@link Reservation}.
 *
 *        Udostępnia standardowe operacje CRUD dziedziczone z
 *        {@link JpaRepository}.
 *        W aktualnej wersji aplikacji nie wymaga dodatkowych metod
 *        zapytujących.
 *
 * @see org.anyticket.services.ReservationService
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    void deleteByEventId(Long eventId);
}