package org.anyticket.controllers;

import jakarta.servlet.http.HttpSession;
import org.anyticket.models.Event;
import org.anyticket.services.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @brief Kontroler widoków obsługujący przeglądanie i zarządzanie wydarzeniami.
 *
 * Udostępnia stronę z listą wydarzeń, szczegóły pojedynczego wydarzenia oraz
 * operacje administracyjne (tworzenie, usuwanie). Operacje administracyjne są
 * dostępne wyłącznie dla użytkownika z rolą {@code ADMIN} zapisaną w sesji.
 */
@Controller
public class EventController {

    /** Usługa udostępniająca operacje na wydarzeniach. */
    private final EventService eventService;

    /**
     * @brief Tworzy kontroler z wymaganą zależnością.
     *
     * @param eventService usługa wydarzeń
     */
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * @brief Przekierowuje ze strony głównej do listy wydarzeń.
     *
     * @return przekierowanie do {@code /events}
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/events";
    }

    /**
     * @brief Wyświetla listę wszystkich wydarzeń.
     *
     * @param model   model widoku
     * @param session bieżąca sesja HTTP (źródło informacji o roli i nazwie użytkownika)
     * @return nazwa widoku listy wydarzeń
     */
    @GetMapping("/events")
    public String listEvents(Model model, HttpSession session) {
        model.addAttribute("events", eventService.findAll());
        model.addAttribute("isAdmin", "ADMIN".equals(session.getAttribute("role")));
        model.addAttribute("username", session.getAttribute("username"));
        return "events/list";
    }

    /**
     * @brief Wyświetla szczegóły pojedynczego wydarzenia.
     *
     * @param id      identyfikator wydarzenia
     * @param model   model widoku
     * @param session bieżąca sesja HTTP
     * @return nazwa widoku ze szczegółami wydarzenia
     * @throws IllegalArgumentException jeśli wydarzenie o podanym identyfikatorze nie istnieje
     */
    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable("id") Long id, Model model, HttpSession session) {
        Event event = eventService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + id));

        model.addAttribute("event", event);
        model.addAttribute("isAdmin", "ADMIN".equals(session.getAttribute("role")));
        model.addAttribute("username", session.getAttribute("username"));
        return "events/details";
    }

    /**
     * @brief Wyświetla formularz tworzenia nowego wydarzenia (tylko administrator).
     *
     * @param model   model widoku z pustym obiektem {@link Event}
     * @param session bieżąca sesja HTTP (weryfikacja roli)
     * @return nazwa widoku formularza lub przekierowanie do logowania przy braku uprawnień
     */
    @GetMapping("/events/new")
    public String newEventForm(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        model.addAttribute("event", new Event());
        return "events/form";
    }

    /**
     * @brief Zapisuje nowe wydarzenie przesłane z formularza (tylko administrator).
     *
     * @param event   wydarzenie zbudowane z danych formularza
     * @param session bieżąca sesja HTTP (weryfikacja roli)
     * @return przekierowanie do listy wydarzeń lub do logowania przy braku uprawnień
     */
    @PostMapping("/events")
    public String saveEvent(Event event, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        eventService.save(event);
        return "redirect:/events";
    }

    /**
     * @brief Usuwa wskazane wydarzenie (tylko administrator).
     *
     * @param id      identyfikator wydarzenia do usunięcia
     * @param session bieżąca sesja HTTP (weryfikacja roli)
     * @return przekierowanie do listy wydarzeń lub do logowania przy braku uprawnień
     */
    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable("id") Long id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        eventService.deleteById(id);
        return "redirect:/events";
    }
}