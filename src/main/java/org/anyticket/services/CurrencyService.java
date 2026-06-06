package org.anyticket.services;

import org.anyticket.dto.NbpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * @brief Serwis pobierania kursów walut z API Narodowego Banku Polskiego.
 *
 *        Komunikuje się z publicznym REST API NBP (tabela A) w celu pobrania
 *        średniego kursu euro. W przypadku błędu połączenia lub nieprawidłowej
 *        odpowiedzi
 *        zwracana jest wartość domyślna.
 *
 * @see NbpResponse
 * @see org.anyticket.controllers.EventRestController
 */
@Service
public class CurrencyService {

    /** Klient REST skonfigurowany dla bazowego adresu API NBP. */
    private final RestClient restClient = RestClient.create("https://api.nbp.pl/api");

    /**
     * @brief Pobiera aktualny średni kurs euro z API NBP.
     *
     *        Wykonuje żądanie GET do tabeli kursów A i odczytuje pole {@code mid}
     *        z pierwszego dostępnego notowania. Jeśli pobranie się nie powiedzie,
     *        zwracana jest wartość awaryjna.
     *
     * @return aktualny kurs EUR/PLN lub wartość awaryjna {@code 4.30}
     *         w razie błędu komunikacji z API
     */
    public double getEuroRate() {
        try {
            NbpResponse response = restClient.get()
                    .uri("/exchangerates/rates/a/eur/?format=json")
                    .retrieve()
                    .body(NbpResponse.class);

            if (response != null && response.getRates() != null && !response.getRates().isEmpty()) {
                return response.getRates().getFirst().getMid();
            }
        } catch (Exception exception) {
            System.err.println("Błąd podczas pobierania kursu EUR z NBP: " + exception.getMessage());
        }

        return 4.30;
    }
}