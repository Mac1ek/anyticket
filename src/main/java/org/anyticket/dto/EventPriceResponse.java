package org.anyticket.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * @brief Odpowiedź REST z ceną wydarzenia w PLN i EUR.
 *
 * Zwracana przez endpoint przeliczający cenę biletu na euro według kursu NBP.
 */
@Getter
@AllArgsConstructor
public class EventPriceResponse {

    /** Identyfikator wydarzenia. */
    private Long eventId;

    /** Tytuł wydarzenia. */
    private String title;

    /** Cena biletu w złotych polskich. */
    private BigDecimal pricePln;

    /** Cena biletu przeliczona na euro. */
    private BigDecimal priceEur;

    /** Kurs EUR użyty do przeliczenia. */
    private BigDecimal eurRate;
}