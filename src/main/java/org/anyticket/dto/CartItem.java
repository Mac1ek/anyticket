package org.anyticket.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @brief Pojedyncza pozycja koszyka zakupowego.
 *
 * Reprezentuje wydarzenie dodane do koszyka. Implementuje {@link Serializable},
 * ponieważ koszyk przechowywany jest w sesji HTTP.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem implements Serializable {

    /** Identyfikator wydarzenia, którego dotyczy pozycja. */
    private Long eventId;

    /** Tytuł wydarzenia. */
    private String title;

    /** Miejsce wydarzenia. */
    private String place;

    /** Data i godzina wydarzenia. */
    private LocalDateTime eventDate;

    /** Cena biletu (w PLN). */
    private BigDecimal price;
}