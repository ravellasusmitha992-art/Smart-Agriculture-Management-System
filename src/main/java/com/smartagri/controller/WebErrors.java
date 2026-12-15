package com.smartagri.controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
@ControllerAdvice
public class WebErrors {
    @org.springframework.web.bind.annotation.ModelAttribute("canWrite")
    public boolean canWrite(org.springframework.security.core.Authentication auth) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badInput(IllegalArgumentException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "invalid-input";
    }
    @ExceptionHandler(java.util.NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missing(Model model) {
        model.addAttribute("message", "The requested record no longer exists.");
        return "invalid-input";
    }
}
