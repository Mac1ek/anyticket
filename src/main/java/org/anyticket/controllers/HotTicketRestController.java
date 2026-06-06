package org.anyticket.controllers;

import org.anyticket.dto.HotTicketSimulationResult;
import org.anyticket.services.HotTicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @brief Kontroler REST uruchamiający symulację sprzedaży "gorącego biletu".
 *
 * Udostępnia endpoint pozwalający wywołać test współbieżności, w którym wielu
 * klientów jednocześnie próbuje kupić ten sam, pojedynczy bilet.
 *
 * @see HotTicketService
 */
@RestController
public class HotTicketRestController {

    /** Usługa realizująca logikę symulacji współbieżnej sprzedaży. */
    private final HotTicketService hotTicketService;

    /**
     * @brief Tworzy kontroler z wymaganą zależnością.
     *
     * @param hotTicketService usługa symulacji gorącego biletu
     */
    public HotTicketRestController(HotTicketService hotTicketService) {
        this.hotTicketService = hotTicketService;
    }

    /**
     * @brief Uruchamia symulację współbieżnej sprzedaży gorącego biletu.
     *
     * @return odpowiedź HTTP 200 z podsumowaniem wyników symulacji
     */
    @PostMapping("/api/hot-tickets/simulate")
    public ResponseEntity<HotTicketSimulationResult> simulateHotTicketSale() {
        return ResponseEntity.ok(hotTicketService.simulateHotTicketSale());
    }
}