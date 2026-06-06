package org.anyticket.controllers;

import jakarta.servlet.http.HttpSession;
import org.anyticket.dto.CartItem;
import org.anyticket.models.Event;
import org.anyticket.models.Reservation;
import org.anyticket.services.EventService;
import org.anyticket.services.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Kontroler widoków obsługujący koszyk zakupowy użytkownika.
 *
 * Koszyk przechowywany jest w sesji HTTP jako lista {@link CartItem}.
 * Kontroler umożliwia dodawanie i usuwanie pozycji oraz finalizację zakupu
 * (checkout), podczas której dla każdej pozycji tworzona jest rezerwacja.
 */
@Controller
public class CartController {

    /** Usługa wydarzeń wykorzystywana do pobierania danych dodawanego wydarzenia. */
    private final EventService eventService;

    /** Usługa rezerwacji wykorzystywana podczas finalizacji zakupu. */
    private final ReservationService reservationService;

    /**
     * @brief Tworzy kontroler z wymaganymi zależnościami.
     *
     * @param eventService       usługa wydarzeń
     * @param reservationService usługa rezerwacji
     */
    public CartController(EventService eventService, ReservationService reservationService) {
        this.eventService = eventService;
        this.reservationService = reservationService;
    }

    /**
     * @brief Wyświetla zawartość koszyka.
     *
     * @param session bieżąca sesja HTTP zawierająca koszyk
     * @param model   model widoku
     * @return nazwa widoku z listą pozycji koszyka
     */
    @GetMapping("/cart")
    public String showCart(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        model.addAttribute("cart", cart);
        return "cart/list";
    }

    /**
     * @brief Dodaje wybrane wydarzenie do koszyka.
     *
     * @param eventId identyfikator dodawanego wydarzenia
     * @param session bieżąca sesja HTTP
     * @return przekierowanie do widoku koszyka
     * @throws IllegalArgumentException jeśli wydarzenie o podanym identyfikatorze nie istnieje
     */
    @PostMapping("/cart/add/{eventId}")
    public String addToCart(@PathVariable("eventId") Long eventId, HttpSession session) {
        Event event = eventService.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + eventId));

        CartItem item = new CartItem(
                event.getId(),
                event.getTitle(),
                event.getPlace(),
                event.getEventDate(),
                event.getPrice()
        );

        List<CartItem> cart = getCart(session);
        cart.add(item);
        session.setAttribute("cart", cart);

        return "redirect:/cart";
    }

    /**
     * @brief Usuwa pozycję z koszyka na podstawie jej indeksu.
     *
     * @param index   indeks pozycji do usunięcia (ignorowany, gdy wykracza poza zakres)
     * @param session bieżąca sesja HTTP
     * @return przekierowanie do widoku koszyka
     */
    @PostMapping("/cart/remove/{index}")
    public String removeFromCart(@PathVariable("index") int index, HttpSession session) {
        List<CartItem> cart = getCart(session);

        if (index >= 0 && index < cart.size()) {
            cart.remove(index);
            session.setAttribute("cart", cart);
        }

        return "redirect:/cart";
    }

    /**
     * @brief Finalizuje zakup wszystkich pozycji znajdujących się w koszyku.
     *
     * Dla każdej pozycji tworzona jest osobna rezerwacja. W przypadku braku
     * dostępnych biletów proces jest przerywany, a użytkownik wraca do widoku
     * koszyka z komunikatem o błędzie. Po udanym zakupie koszyk jest czyszczony.
     *
     * @param firstName imię osoby rezerwującej
     * @param lastName  nazwisko osoby rezerwującej
     * @param email     adres e-mail osoby rezerwującej
     * @param session   bieżąca sesja HTTP zawierająca koszyk
     * @param model     model widoku (wykorzystywany do przekazania błędów)
     * @return przekierowanie do widoku potwierdzenia lub ponowny widok koszyka z błędem
     */
    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam("firstName") String firstName,
                           @RequestParam("lastName") String lastName,
                           @RequestParam("email") String email,
                           HttpSession session,
                           Model model) {
        List<CartItem> cart = getCart(session);

        if (cart.isEmpty()) {
            model.addAttribute("cart", cart);
            model.addAttribute("error", "Koszyk jest pusty.");
            return "cart/list";
        }

        try {
            for (CartItem item : cart) {
                Reservation reservation = new Reservation();
                reservation.setFirstName(firstName);
                reservation.setLastName(lastName);
                reservation.setEmail(email);

                reservationService.createReservation(item.getEventId(), reservation);
            }

            session.removeAttribute("cart");
            return "redirect:/cart/success";
        } catch (IllegalStateException exception) {
            model.addAttribute("cart", cart);
            model.addAttribute("error", exception.getMessage());
            return "cart/list";
        }
    }

    /**
     * @brief Wyświetla stronę potwierdzenia udanego zakupu.
     *
     * @return nazwa widoku potwierdzenia
     */
    @GetMapping("/cart/success")
    public String success() {
        return "cart/success";
    }

    /**
     * @brief Pobiera koszyk z sesji lub tworzy nowy, pusty koszyk.
     *
     * @param session bieżąca sesja HTTP
     * @return lista pozycji koszyka (nigdy {@code null})
     */
    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        Object cart = session.getAttribute("cart");

        if (cart instanceof List<?>) {
            return (List<CartItem>) cart;
        }

        return new ArrayList<>();
    }
}