package org.anyticket.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @brief Model odpowiedzi z API kursów walut Narodowego Banku Polskiego.
 *
 * Odwzorowuje fragment struktury JSON zwracanej przez serwis NBP, niezbędny
 * do odczytania średniego kursu danej waluty.
 *
 * @see org.anyticket.services.CurrencyService
 */
@Getter
@Setter
public class NbpResponse {

    /** Pełna nazwa waluty (np. "euro"). */
    private String currency;

    /** Kod waluty zgodny z ISO 4217 (np. "EUR"). */
    private String code;

    /** Lista notowań kursowych zwróconych przez API. */
    private List<Rate> rates;

    /**
     * @brief Pojedyncze notowanie kursu waluty.
     */
    @Getter
    @Setter
    public static class Rate {

        /** Średni kurs waluty (tabela A NBP). */
        private double mid;
    }
}