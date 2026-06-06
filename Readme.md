# AnyTicket – System Rezerwacji Biletów

Aplikacja webowa zbudowana w Spring Boot umożliwiająca przeglądanie wydarzeń (koncertów, filmów itp.), rezerwację i zakup biletów przez koszyk sesyjny, zarządzanie wydarzeniami przez administratora oraz ekspozycję pełnego REST API z integracją zewnętrznego serwisu kursów walut NBP.

---

## Stos technologiczny

| Warstwa           | Technologia                          |
|-------------------|--------------------------------------|
| Backend framework | Spring Boot 4.0.5                    |
| Język             | Java 26                              |
| ORM               | Spring Data JPA + Hibernate          |
| Baza danych       | MySQL 9.7                            |
| Szablony HTML     | Thymeleaf                            |
| Budowanie         | Apache Maven                         |
| Boilerplate       | Lombok 1.18.44                       |
| Zewnętrzne API    | NBP (Narodowy Bank Polski)           |

---

## Uruchomienie aplikacji

### Wymagania   
- Java 26+
- Maven 3.8+
- MySQL – uruchomiona instancja dostępna na `localhost:3306`

### Konfiguracja bazy danych

W pliku `src/main/resources/application.properties` podaj dane dostępowe do MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/anyticket?createDatabaseIfNotExist=true&serverTimezone=Europe/Warsaw
spring.datasource.username=root
spring.datasource.password=TWOJE_HASŁO
spring.jpa.hibernate.ddl-auto=update
```

Baza danych `anyticket` zostanie automatycznie utworzona przy pierwszym uruchomieniu.

### Uruchomienie

```bash
mvn spring-boot:run
```

Aplikacja nasłuchuje na porcie `8080`. Przy starcie automatycznie tworzonych jest 3 przykładowych wydarzeń (jeśli baza jest pusta).

### Dane logowania (administrator)

| Login    | Hasło    |
|----------|----------|
| `admin`  | `admin123` |

---

## Funkcjonalności

### POZIOM 4 – Wyświetlanie i dodawanie wydarzeń

- Lista wszystkich dostępnych wydarzeń wyświetlana na stronie HTML (`/events`) z użyciem Thymeleaf.
- Formularz dodawania nowego wydarzenia (`/events/new`) – pola: tytuł, typ, miejsce, data, cena, liczba biletów, opis.
- Dane są trwale zapisywane w bazie danych MySQL.

### POZIOM 3 – Szczegóły wydarzeń i rezerwacja

- Strona szczegółów wydarzenia (`/events/{id}`) z pełnym opisem.
- Formularz rezerwacji (`/events/{id}/reservations/new`) z polami: imię, nazwisko, e-mail.
- Po zatwierdzeniu rezerwacja zapisywana jest bezpośrednio w bazie danych i powiązana z wybranym wydarzeniem.

### POZIOM 2 – Pełny CRUD + sesja + podstawowe REST API

- Pełne zarządzanie wydarzeniami z poziomu przeglądarki: wyświetlanie, dodawanie, usuwanie.
- Liczba dostępnych biletów jest odzwierciedlona na liście i w szczegółach wydarzenia.
- **Logowanie przez HttpSession** (bez Spring Security):
  - Dostęp do formularza dodawania i usuwania wydarzeń tylko dla roli ADMIN.
  - Zalogowany administrator widzi dodatkowe przyciski akcji w interfejsie.
  - Wylogowanie unieważnia sesję (`session.invalidate()`).
- **Podstawowy REST endpoint**: `GET /api/events` zwraca listę wydarzeń w formacie JSON.

### POZIOM 1 – Koszyk sesyjny + asynchroniczność + REST API

- **Koszyk zakupowy (HttpSession)**:
  - Wybrane wydarzenia trafiają do koszyka zapisanego w sesji użytkownika (`List<CartItem>`).
  - Koszyk dostępny pod adresem `/cart` – możliwość usunięcia pozycji.
  - Kliknięcie „Kupuję i płacę" przenosi dane z sesji do bazy danych jako sfinalizowane rezerwacje.
  - Po zakupie liczba dostępnych biletów każdego wydarzenia jest odpowiednio zmniejszana.
- **Asynchroniczne generowanie biletu** (`@Async`):
  - Po sfinalizowaniu rezerwacji aplikacja uruchamia w tle zadanie symulujące generowanie biletu (Thread.sleep 3 s).
  - Po zakończeniu w konsoli serwera pojawia się komunikat potwierdzający.
  - Odpowiedź HTTP jest zwracana natychmiast, bez czekania na zakończenie zadania.
- **REST API** (pełen zestaw operacji):
  - `GET /api/events` – lista wydarzeń (opcjonalne filtry: `place`, `maxPrice`, `date`)
  - `GET /api/events/{id}` – jedno wydarzenie
  - `GET /api/events/{id}/price-eur` – cena biletu przeliczona na EUR (kurs z NBP)
  - `POST /api/events` – tworzenie wydarzenia (HTTP 201)
  - `PUT /api/events/{id}` – aktualizacja wydarzenia (HTTP 200 / 404)
  - `DELETE /api/events/{id}` – usunięcie wydarzenia (HTTP 204)
  - `POST /api/reservations` – rezerwacja przez JSON (HTTP 201 / 400 / 404)

### POZIOM 0 – Zabezpieczenie współbieżności + integracja z zewnętrznym API

- **Symulacja „Gorących biletów"** (`POST /api/hot-tickets/simulate`):
  - Tworzony jest testowy event z **1 dostępnym biletem**.
  - 100 wątków jednocześnie próbuje go zarezerwować (pula 20 wątków, CountDownLatch).
  - Aplikacja poprawnie sprzedaje dokładnie 1 bilet i bezpiecznie odrzuca pozostałe 99 prób.
  - Wynik symulacji (liczba prób, sukcesów, odrzuceń, pozostałych biletów) zwracany jest jako JSON.
- **Mechanizmy zabezpieczające przed race condition**:
  - **Blokowanie pesymistyczne** (`PESSIMISTIC_WRITE`) przy pobieraniu wydarzenia do rezerwacji – `findByIdForUpdate()`.
  - **Blokowanie optymistyczne** (`@Version` na encji Event) jako dodatkowa warstwa ochrony.
  - Transakcja oznaczona `@Transactional`.
  - Atomowe liczniki wyników (`AtomicInteger`) dla thread-safe statystyk.
- **Integracja z zewnętrznym API NBP**:
  - Serwis `CurrencyService` pobiera aktualny kurs EUR/PLN z `https://api.nbp.pl/api/exchangerates/rates/a/eur/?format=json`.
  - Używa nowoczesnego Spring `RestClient` (fluent API).
  - W przypadku błędu połączenia stosowany jest kurs awaryjny (fallback) 4,30 PLN/EUR.
  - Endpoint `GET /api/events/{id}/price-eur` zwraca cenę w PLN, cenę w EUR oraz aktualny kurs.

---

## Architektura

```
anyticket/
├── controllers/
│   ├── EventController.java          # MVC – strony HTML wydarzeń
│   ├── CartController.java           # MVC – koszyk sesyjny
│   ├── ReservationController.java    # MVC – formularz rezerwacji
│   ├── LoginController.java          # MVC – logowanie/wylogowanie
│   ├── EventRestController.java      # REST API – zdarzenia
│   ├── ReservationRestController.java# REST API – rezerwacje
│   └── HotTicketRestController.java  # REST API – symulacja współbieżności
├── models/
│   ├── Event.java                    # Encja: wydarzenie (@Version)
│   └── Reservation.java              # Encja: rezerwacja (@ManyToOne Event)
├── dto/
│   ├── CartItem.java                 # Serializable – element koszyka
│   ├── EventPriceResponse.java       # Odpowiedź REST z ceną PLN/EUR
│   ├── HotTicketSimulationResult.java# Wynik symulacji współbieżności
│   ├── NbpResponse.java              # DTO mapujące odpowiedź NBP API
│   └── ReservationRequest.java       # Żądanie REST rezerwacji
├── repository/
│   ├── EventRepository.java          # JPA + PESSIMISTIC_WRITE + filtry
│   └── ReservationRepository.java    # JPA + deleteByEventId
├── services/
│   ├── EventService.java             # Logika CRUD wydarzeń
│   ├── ReservationService.java       # Transakcyjna rezerwacja
│   ├── CurrencyService.java          # Integracja z NBP API
│   ├── TicketGenerationService.java  # @Async – generowanie biletu
│   ├── HotTicketService.java         # Symulacja masowej sprzedaży
│   └── DataInitializer.java          # Dane startowe (CommandLineRunner)
└── App.java                          # @EnableAsync, @EnableScheduling
```

---

## REST API – Dokumentacja endpointów

### Wydarzenia

| Metoda   | Endpoint                        | Opis                                             | Kody HTTP          |
|----------|---------------------------------|--------------------------------------------------|--------------------|
| `GET`    | `/api/events`                   | Lista wydarzeń (filtry: `place`, `maxPrice`, `date`) | 200               |
| `GET`    | `/api/events/{id}`              | Pojedyncze wydarzenie                            | 200, 404           |
| `GET`    | `/api/events/{id}/price-eur`    | Cena biletu w EUR (kurs NBP)                     | 200, 404           |
| `POST`   | `/api/events`                   | Utwórz nowe wydarzenie                           | 201, 400           |
| `PUT`    | `/api/events/{id}`              | Zaktualizuj wydarzenie                           | 200, 404           |
| `DELETE` | `/api/events/{id}`              | Usuń wydarzenie                                  | 204, 404           |

### Rezerwacje

| Metoda | Endpoint             | Opis                           | Kody HTTP       |
|--------|----------------------|--------------------------------|-----------------|
| `POST` | `/api/reservations`  | Utwórz rezerwację przez JSON   | 201, 400, 404   |

**Przykładowe ciało żądania `POST /api/reservations`:**
```json
{
  "eventId": 1,
  "firstName": "Jan",
  "lastName": "Kowalski",
  "email": "jan.kowalski@example.com"
}
```

**Przykładowe ciało żądania `POST /api/events`:**
```json
{
  "title": "Koncert rockowy",
  "type": "Koncert",
  "place": "Kraków",
  "eventDate": "2026-09-01T20:00:00",
  "price": 149.99,
  "availableTickets": 200,
  "description": "Wielki koncert na żywo."
}
```

### Symulacja współbieżności

| Metoda | Endpoint                      | Opis                                                        | Kody HTTP |
|--------|-------------------------------|-------------------------------------------------------------|-----------|
| `POST` | `/api/hot-tickets/simulate`   | Uruchamia 100 równoległych prób zakupu 1 dostępnego biletu  | 200       |

**Przykładowa odpowiedź:**
```json
{
  "eventId": 42,
  "attempts": 100,
  "successfulReservations": 1,
  "rejectedReservations": 99,
  "remainingTickets": 0
}
```

---

## Strony HTML (Thymeleaf)

| URL                                 | Opis                                              | Dostęp         |
|-------------------------------------|---------------------------------------------------|----------------|
| `/events`                           | Lista wszystkich wydarzeń                         | Publiczny       |
| `/events/{id}`                      | Szczegóły wydarzenia                              | Publiczny       |
| `/events/new`                       | Formularz dodawania wydarzenia                    | Tylko ADMIN     |
| `/events/{id}/reservations/new`     | Formularz rezerwacji                              | Publiczny       |
| `/cart`                             | Koszyk zakupowy                                   | Publiczny       |
| `/cart/success`                     | Potwierdzenie zakupu                              | Publiczny       |
| `/login`                            | Formularz logowania                               | Publiczny       |

---

## Model danych

### Event

| Pole               | Typ            | Opis                                               |
|--------------------|----------------|----------------------------------------------------|
| `id`               | Long           | Klucz główny (auto-generowany)                     |
| `version`          | long           | Wersja do blokowania optymistycznego (`@Version`)  |
| `title`            | String         | Tytuł wydarzenia                                   |
| `type`             | String         | Typ (Koncert, Film itp.)                           |
| `place`            | String         | Miejsce                                            |
| `eventDate`        | LocalDateTime  | Data i godzina                                     |
| `price`            | BigDecimal     | Cena biletu (PLN)                                  |
| `availableTickets` | Integer        | Liczba dostępnych biletów                          |
| `description`      | String         | Opis                                               |

### Reservation

| Pole              | Typ           | Opis                                  |
|-------------------|---------------|---------------------------------------|
| `id`              | Long          | Klucz główny                          |
| `firstName`       | String        | Imię                                  |
| `lastName`        | String        | Nazwisko                              |
| `email`           | String        | Adres e-mail                          |
| `reservationDate` | LocalDateTime | Data złożenia rezerwacji (auto-set)   |
| `event`           | Event         | Powiązane wydarzenie (`@ManyToOne`)   |

---

## Mechanizmy wielowątkowości i bezpieczeństwo danych

Aplikacja implementuje dwa uzupełniające się mechanizmy ochrony przed overselling:

1. **Blokowanie pesymistyczne (`PESSIMISTIC_WRITE`)** – metoda `findByIdForUpdate()` w repozytorium zakłada blokadę na poziomie wiersza w bazie danych, uniemożliwiając równoległym transakcjom odczyt lub modyfikację tego samego rekordu.

2. **Blokowanie optymistyczne (`@Version`)** – pole `version` w encji `Event` jest inkrementowane przy każdym zapisie. Jeśli dwa wątki pobiorą ten sam rekord i jeden z nich zdąży go zapisać wcześniej, drugi otrzyma `ObjectOptimisticLockingFailureException`, która jest obsługiwana i rejestrowana jako odrzucona próba.

3. **`@Transactional`** – cały proces rezerwacji (odczyt, walidacja, dekrementacja, zapis) odbywa się w jednej atomowej transakcji bazodanowej.

4. **`@Async`** – generowanie biletu po zakupie wykonywane jest w osobnym wątku, bez blokowania odpowiedzi HTTP.
