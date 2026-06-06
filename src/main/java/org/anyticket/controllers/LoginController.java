package org.anyticket.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @brief Kontroler obsługujący logowanie i wylogowywanie użytkownika.
 *
 * Uwierzytelnianie zrealizowane jest w sposób uproszczony — dane administratora
 * są zaszyte na stałe, a stan zalogowania (nazwa użytkownika i rola)
 * przechowywany jest w sesji HTTP.
 */
@Controller
public class LoginController {

    /**
     * @brief Wyświetla formularz logowania.
     *
     * @return nazwa widoku formularza logowania
     */
    @GetMapping("/login")
    public String loginForm() {
        return "login/form";
    }

    /**
     * @brief Przetwarza próbę logowania.
     *
     * Po poprawnym uwierzytelnieniu zapisuje w sesji nazwę użytkownika oraz rolę
     * {@code ADMIN}. W przeciwnym razie ponownie wyświetla formularz z komunikatem o błędzie.
     *
     * @param login    podany login
     * @param password podane hasło
     * @param session  bieżąca sesja HTTP
     * @param model    model widoku (wykorzystywany do przekazania błędu)
     * @return przekierowanie do listy wydarzeń lub ponowny widok formularza logowania
     */
    @PostMapping("/login")
    public String login(@RequestParam("login") String login,
                        @RequestParam("password") String password,
                        HttpSession session,
                        Model model) {

        if ("admin".equals(login) && "admin123".equals(password)) {
            session.setAttribute("username", login);
            session.setAttribute("role", "ADMIN");
            return "redirect:/events";
        }

        model.addAttribute("error", "Nieprawidłowy login lub hasło");
        return "login/form";
    }

    /**
     * @brief Wylogowuje użytkownika, unieważniając jego sesję.
     *
     * @param session bieżąca sesja HTTP do unieważnienia
     * @return przekierowanie do listy wydarzeń
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/events";
    }
}