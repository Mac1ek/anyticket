package org.anyticket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @brief Punkt wejścia aplikacji AnyTicket.
 *
 *        Klasa uruchamiająca kontekst Spring Boota. Włącza również obsługę
 *        zadań
 *        cyklicznych ({@link EnableScheduling}) oraz asynchronicznych
 *        ({@link EnableAsync}), wykorzystywanych m.in. przy generowaniu
 *        biletów.
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class App {

    /**
     * @brief Metoda startowa aplikacji.
     *
     * @param args argumenty wiersza poleceń przekazywane do kontekstu Spring Boota
     */
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}